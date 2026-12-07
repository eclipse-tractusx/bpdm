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

package org.eclipse.tractusx.bpdm.gate.v7.businesspartner

import org.eclipse.tractusx.bpdm.common.dto.AddressType
import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output.AdditionalSiteOutputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output.BusinessPartnerOutputV7Dto
import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.test.wire.WireRecorded
import org.junit.jupiter.api.Test
import java.time.Instant

@WireRecorded
class SearchBusinessPartnerOutputV7IT: UnscheduledGateTestBaseV7() {

    @Test
    fun `output searches select exactly the requested process`() {
        // GIVEN
        val golden = testDataClient.businessPartner.createOutput("$testName golden")
        val alternativeInput = testDataClient.businessPartner.upsertInput("$testName alternative", "provider")
        val alternative = testDataClient.businessPartner.refineAlternatively(alternativeInput, "provider")

        // WHEN / THEN
        assertRepo.assertBusinessPartnerOutput(
            gateClient.businessParters.getBusinessPartnersOutput(),
            PageDto(1, 1, 0, 1, listOf(golden))
        )
        assertRepo.assertBusinessPartnerOutput(
            gateClient.businessParters.getBusinessPartnersOutput(processes = listOf("provider")),
            PageDto(1, 1, 0, 1, listOf(alternative))
        )
    }

    /**
     * GIVEN an output for site B whose address is the main address of another site A
     *       and a Pool change to that address has been synchronized
     * WHEN the output consumer searches for site B's output
     * THEN its address remains an additional address of site B
     *
     */
    @Test
    fun `pool sync keeps address additional for the tracked site`() {
        //GIVEN
        val input = testDataClient.businessPartner.upsertInput(testName)
        val records = testDataClient.businessPartner.refineToAdditionalAddressWithAdditionalSites(input)
        val siteA = records.additionalSites.single().copy(mainAddress = records.additionalAddress.address)
        val changedAddress = records.additionalAddress.copy(
            address = records.additionalAddress.address.copy(
                name = "$testName changed", addressType = AddressType.SiteMainAddress, updatedAt = Instant.now()
            )
        )
        testDataClient.businessPartner.syncAddressChangeFromPool(changedAddress, listOf(siteA, records.siteParent))

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(input.externalId))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromAdditionalAddressOnSite(
            input,
            records.legalEntityParent,
            records.siteParent,
            records.additionalAddress.copy(address = changedAddress.address),
            listOf(AdditionalSiteOutputV7Dto(siteA.site.bpns, siteA.site.name))
        ).copy(nameParts = emptyList())
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on legal entity
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees received golden record result
     *
     */
    @Test
    fun `search legal entity business partner output`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val legalEntityGoldenRecord = testDataClient.businessPartner.refineToLegalEntity(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedOutput =  testData.businessPartner.output.fromLegalEntity(createdInput, legalEntityGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on legal entity whose golden record the Pool changed while its task was pending
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees the changed golden record instead of the task result
     *
     */
    @Test
    fun `search legal entity business partner output changed while task was pending`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val changedGoldenRecord = testDataClient.businessPartner.refineToLegalEntityChangedInPool(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedOutput =  testData.businessPartner.output.fromLegalEntity(createdInput, changedGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on legal entity that is also a site main address
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees golden record result with both legal entity and site references
     *
     */
    @Test
    fun `search legal entity on site business partner output`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val goldenRecord = testDataClient.businessPartner.refineToLegalEntityOnSite(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromLegalEntityOnSite(createdInput, goldenRecord.legalEntityParent, goldenRecord.site)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on site main address
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees golden record result with site address and legal entity reference
     *
     */
    @Test
    fun `search site business partner output`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val goldenRecord = testDataClient.businessPartner.refineToSite(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromSite(createdInput, goldenRecord.legalEntityParent, goldenRecord.site)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on additional address belonging to a site
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees golden record result with additional address, site, and legal entity references
     *
     */
    @Test
    fun `search additional address of site business partner output`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val goldenRecord = testDataClient.businessPartner.refineToAdditionalAddressOfSite(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromAdditionalAddressOnSite(createdInput, goldenRecord.legalEntityParent, goldenRecord.siteParent, goldenRecord.additionalAddress)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output based on an additional address that belongs to further sites beyond its primary site
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees the further site memberships in the additionalSites collection, resolved to name/BPN pairs
     *
     */
    @Test
    fun `search additional address business partner output with additional sites`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val goldenRecord = testDataClient.businessPartner.refineToAdditionalAddressWithAdditionalSites(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId))

        //THEN
        val expectedAdditionalSites = goldenRecord.additionalSites.map { AdditionalSiteOutputV7Dto(it.site.bpns, it.site.name) }
        val expectedOutput = testData.businessPartner.output.fromAdditionalAddressOnSite(
            createdInput, goldenRecord.legalEntityParent, goldenRecord.siteParent, goldenRecord.additionalAddress, expectedAdditionalSites
        )
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output whose script variant carries uncategorized name parts
     * WHEN that business partner is shared again and the refinement result drops the name parts
     * THEN the output variant has no name parts instead of restoring the previously stored ones
     *
     */
    @Test
    fun `search output does not restore dropped script variant name parts`(){
        //GIVEN
        val firstInput = testDataClient.businessPartner.upsertInput(testName)
        testDataClient.businessPartner.refineToLegalEntity(firstInput)

        //WHEN
        val resubmittedInput = testDataClient.businessPartner.upsertInput(
            testData.businessPartner.input.request.fromSeed("$testName Second").copy(
                externalId = firstInput.externalId,
                scriptVariants = firstInput.scriptVariants.map { it.copy(nameParts = emptyList()) }
            )
        )
        val goldenRecord = testDataClient.businessPartner.refineToLegalEntity(resubmittedInput)
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(firstInput.externalId))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromLegalEntity(resubmittedInput, goldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN no business partner output for a given external-ID
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees an empty result
     *
     */
    @Test
    fun `search business partner output by non-existing external-ID`(){
        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf("non-existing-external-id"))

        //THEN
        val expectedResponse = PageDto(0, 0, 0, 0, emptyList<BusinessPartnerOutputV7Dto>())

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }

    /**
     * GIVEN business partner output exists for one external-ID but not for another
     * WHEN output consumer searches for outputs with both external-IDs
     * THEN output consumer sees only the output for the existing external-ID
     *
     */
    @Test
    fun `search business partner output filters out non-existing external-IDs`(){
        //GIVEN
        val createdInput = testDataClient.businessPartner.upsertInput(testName)
        val legalEntityGoldenRecord = testDataClient.businessPartner.refineToLegalEntity(createdInput)

        //WHEN
        val response = gateClient.businessParters.getBusinessPartnersOutput(listOf(createdInput.externalId, "non-existing-external-id"))

        //THEN
        val expectedOutput = testData.businessPartner.output.fromLegalEntity(createdInput, legalEntityGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertBusinessPartnerOutput(response, expectedResponse)
    }
}