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
import org.junit.jupiter.api.Test

class IdentifierTypeGetV6IT: UnscheduledPoolTestBaseV6() {

    /**
     * GIVEN identifier types
     * WHEN participant searches for page of legal identifier types
     * THEN participant gets page of legal identifier types
     */
    @WireNotRecorded("The test reads metadata that earlier tests leave behind, which differs in a replay")
    @Test
    fun `find legal identifier types`(){
        //WHEN
        val fetchResponse = poolClient.metadata.getIdentifierTypes(PaginationRequest(), IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY, null)

        //THEN
        fetchResponse.content.forEach { Assertions.assertThat(it.businessPartnerType).isEqualTo(IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY) }
    }

    /**
     * GIVEN identifier types
     * WHEN participant searches for page of address identifier types
     * THEN participant gets page of address identifier types
     */
    @WireNotRecorded("The test reads metadata that earlier tests leave behind, which differs in a replay")
    @Test
    fun `find address identifier types`(){
        //WHEN
        val fetchResponse = poolClient.metadata.getIdentifierTypes(PaginationRequest(), IdentifierBusinessPartnerTypeV6.ADDRESS, null)

        //THEN
        fetchResponse.content.forEach { Assertions.assertThat(it.businessPartnerType).isEqualTo(IdentifierBusinessPartnerTypeV6.ADDRESS) }
    }

    /**
     * GIVEN identifier type mandatory for country X
     * WHEN participant searches for identifier types for country
     * THEN participant gets identifier type
     */
    @Test
    fun `find mandatory identifier types for country`(){
        //GIVEN
        val countryX = "DE"
        val identifierType = IdentifierTypeV6Dto(
            testName, IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY, testName, testName, testName, testName,
            listOf(IdentifierTypeDetailV6Dto(countryX, true))
        )
        poolClient.metadata.createIdentifierType(identifierType)

        //WHEN
        val fetchResponse = poolClient.metadata.getIdentifierTypes(PaginationRequest(), IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY, countryX)

        //THEN
        Assertions.assertThat(fetchResponse.content).contains(identifierType)
    }

    /**
     * GIVEN identifier type optional for country X
     * WHEN participant searches for identifier types for country
     * THEN participant gets identifier type
     */
    @Test
    fun `find optional identifier types for country`(){
        //GIVEN
        val countryX = "US"
        val identifierType = IdentifierTypeV6Dto(
            testName, IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY, testName, testName, testName, testName,
            listOf(IdentifierTypeDetailV6Dto(countryX, false))
        )
        poolClient.metadata.createIdentifierType(identifierType)

        //WHEN
        val fetchResponse = poolClient.metadata.getIdentifierTypes(PaginationRequest(), IdentifierBusinessPartnerTypeV6.LEGAL_ENTITY, countryX)

        //THEN
        Assertions.assertThat(fetchResponse.content).contains(identifierType)
    }

}