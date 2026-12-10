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

package org.eclipse.tractusx.bpdm.pool.v6.metadata

import org.assertj.core.api.Assertions
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata.IdentifierBusinessPartnerTypeV6
import org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata.IdentifierTypeDetailV6Dto
import org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata.IdentifierTypeV6Dto
import org.eclipse.tractusx.bpdm.pool.v6.UnscheduledPoolTestBaseV6
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.web.reactive.function.client.WebClientResponseException
import kotlin.random.Random

class IdentifierTypeCreateV6IT: UnscheduledPoolTestBaseV6() {

    /**
     * WHEN operator creates valid identifier type
     * THEN created identifier type returned
     */
    @ParameterizedTest(name = "{displayName} - {arguments}")
    @EnumSource(IdentifierBusinessPartnerTypeV6::class)
    fun `create new identifier type`(type: IdentifierBusinessPartnerTypeV6){
        val request = createIdentifierTypeRequest(testName, type)
        val response = poolClient.metadata.createIdentifierType(request)

        Assertions.assertThat(response).isEqualTo(request)
    }

    /**
     * WHEN operator creates valid identifier type
     * THEN operator can find new identifier type in available metadata
     */
    @WireNotRecorded("The test reads metadata that earlier tests leave behind, which differs in a replay")
    @ParameterizedTest(name = "{displayName} - {arguments}")
    @EnumSource(IdentifierBusinessPartnerTypeV6::class)
    fun `create new identifier type and find it`(type: IdentifierBusinessPartnerTypeV6){
        val request = createIdentifierTypeRequest(testName, type)
        poolClient.metadata.createIdentifierType(request)

        var currentPage = 0
        var found = false
        do{
            val response = poolClient.metadata.getIdentifierTypes(PaginationRequest(currentPage, 100), type, null)

            val foundIdType = response.content.find { it.technicalKey == request.technicalKey }
            if(foundIdType != null){
                Assertions.assertThat(foundIdType)
                    .usingRecursiveComparison()
                    .ignoringCollectionOrder()
                    .isEqualTo(request)
                found = true
            }

            currentPage++
        }while (response.content.isNotEmpty())

        Assertions.assertThat(found).isTrue
    }

    /**
     * WHEN operator tries to create identifier type with existing technical key
     * THEN 409 CONFLICT returned
     */
    @ParameterizedTest(name = "{displayName} - {arguments}")
    @EnumSource(IdentifierBusinessPartnerTypeV6::class)
    fun `try create new identifier type with duplicate technical key`(type: IdentifierBusinessPartnerTypeV6){
        val request = createIdentifierTypeRequest(testName, type)
        poolClient.metadata.createIdentifierType(request)

        Assertions.assertThatThrownBy { poolClient.metadata.createIdentifierType(request) }
            .isInstanceOf(WebClientResponseException.Conflict::class.java)
    }

    private fun createIdentifierTypeRequest(seed: String, type: IdentifierBusinessPartnerTypeV6): IdentifierTypeV6Dto {
       val random = Random(seed.hashCode())

        return IdentifierTypeV6Dto(
            technicalKey = seed,
            businessPartnerType = type,
            name = "$seed ${IdentifierTypeV6Dto::name.name}",
            abbreviation = "$seed ${IdentifierTypeV6Dto::abbreviation.name}",
            transliteratedName = "$seed ${IdentifierTypeV6Dto::transliteratedName.name}",
            transliteratedAbbreviation = "$seed ${IdentifierTypeV6Dto::transliteratedAbbreviation.name}",
            details = (1..random.nextInt(3, 10))
                .map { listOf("DE", "US", "FR", "CN", "PL").random(random) }
                .toSet()
                .map { IdentifierTypeDetailV6Dto(it, random.nextBoolean()) }
        )
    }
}