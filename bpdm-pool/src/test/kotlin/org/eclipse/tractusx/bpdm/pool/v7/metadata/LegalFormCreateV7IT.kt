/*******************************************************************************
 * Copyright (c) 2021 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 ******************************************************************************/

package org.eclipse.tractusx.bpdm.pool.v7.metadata

import org.assertj.core.api.Assertions
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata.LegalFormV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata.LegalFormV7Request
import org.eclipse.tractusx.bpdm.pool.v7.UnscheduledPoolTestBaseV7
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClientResponseException

class LegalFormCreateV7IT : UnscheduledPoolTestBaseV7() {

    /**
     * WHEN operator creates valid legal form
     * THEN created legal form is returned
     */
    @Test
    fun `create new legal form v7`() {
        //WHEN
        val request = createLegalFormRequest(testName)
        val response = poolClient.metadata.createLegalForm(request)

        //THEN
        Assertions.assertThat(response).isEqualTo(createExpectedLegalForm(request))
    }

    /**
     * WHEN operator creates valid legal form
     * THEN operator can find new legal form in available metadata
     */
    @WireNotRecorded("The test reads metadata that earlier tests leave behind, which differs in a replay")
    @Test
    fun `create new legal form and find it v7`() {
        //WHEN
        val request = createLegalFormRequest(testName)
        poolClient.metadata.createLegalForm(request)

        val expectedResponse = createExpectedLegalForm(request)

        //THEN
        var currentPage = 0
        var found = false
        do {
            val response = poolClient.metadata.getLegalForms(PaginationRequest(currentPage, 100))

            val foundLegalForm = response.content.find { it.technicalKey == request.technicalKey }
            if (foundLegalForm != null) {
                Assertions.assertThat(foundLegalForm).isEqualTo(expectedResponse)
                found = true
            }

            currentPage++
        } while (response.content.isNotEmpty())

        Assertions.assertThat(found).isTrue
    }

    /**
     * WHEN operator tries to create legal form with existing technical key
     * THEN 409 CONFLICT returned
     */
    @Test
    fun `try create new legal form with duplicate technical key v7`() {
        //WHEN
        val request = createLegalFormRequest(testName)
        poolClient.metadata.createLegalForm(request)

        //THEN
        Assertions.assertThatThrownBy { poolClient.metadata.createLegalForm(request) }
            .isInstanceOf(WebClientResponseException.Conflict::class.java)
    }

    /**
     * WHEN operator tries to create legal form for unknown administrative area
     * THEN 400 BAD REQUEST returned
     */
    @Test
    fun `try create new legal form with unknown admin area v7`() {
        //WHEN
        val request = createLegalFormRequest(testName).copy(administrativeAreaLevel1 = "UNKNOWN")

        //THEN
        Assertions.assertThatThrownBy { poolClient.metadata.createLegalForm(request) }
            .isInstanceOf(WebClientResponseException.BadRequest::class.java)
    }

    /**
     * WHEN operator tries to create legal form with both an existing technical key and an unknown administrative area
     * THEN 409 CONFLICT returned, the taken key outranking the unknown area
     */
    @Test
    fun `try create new legal form with duplicate technical key and unknown admin area v7`() {
        //GIVEN
        val request = createLegalFormRequest(testName)
        poolClient.metadata.createLegalForm(request)

        //WHEN
        val conflictingRequest = request.copy(administrativeAreaLevel1 = "UNKNOWN")

        //THEN
        Assertions.assertThatThrownBy { poolClient.metadata.createLegalForm(conflictingRequest) }
            .isInstanceOf(WebClientResponseException.Conflict::class.java)
    }

    private fun createLegalFormRequest(seed: String): LegalFormV7Request {
        return LegalFormV7Request(
            technicalKey = seed,
            name = "$seed ${LegalFormV7Request::name.name}",
            transliteratedName = "$seed ${LegalFormV7Request::transliteratedName.name}",
            abbreviations = "$seed ${LegalFormV7Request::abbreviations.name}",
            transliteratedAbbreviations = "$seed ${LegalFormV7Request::transliteratedAbbreviations.name}",
            country = "DE",
            language = "de",
            administrativeAreaLevel1 = "DE-BW",
            isActive = true
        )
    }

    private fun createExpectedLegalForm(request: LegalFormV7Request): LegalFormV7Dto {
        return LegalFormV7Dto(
            technicalKey = request.technicalKey,
            name = request.name,
            transliteratedName = request.transliteratedName,
            abbreviations = request.abbreviations,
            country = request.country,
            language = request.language,
            administrativeAreaLevel1 = request.administrativeAreaLevel1,
            transliteratedAbbreviations = request.transliteratedAbbreviations,
            isActive = request.isActive
        )
    }
}
