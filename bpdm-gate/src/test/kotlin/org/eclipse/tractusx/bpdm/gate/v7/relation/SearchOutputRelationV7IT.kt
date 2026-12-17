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

package org.eclipse.tractusx.bpdm.gate.v7.relation

import org.assertj.core.api.Assertions
import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.output.RelationOutputSearchV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.output.RelationOutputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.output.SharableRelationTypeV7
import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.GateTestTypes
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.time.Instant

class SearchOutputRelationV7IT: UnscheduledGateTestBaseV7(){

    /**
     * GIVEN relation output between two legal entities
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees relation output
     *
     */
    @ParameterizedTest
    @EnumSource(GateTestTypes.LegalEntityRelationType::class)
    fun `search relation output between legal entities`(legalEntityRelationType: GateTestTypes.LegalEntityRelationType) {
        //GIVEN
        val (relationInput, relationGoldenRecord) = testDataClient.relation.createLegalEntityRelationOutput(testName, legalEntityRelationType.gateRelationType)

        //WHEN
        val response = gateClient.relationOutput.postSearch()

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(relationInput.externalId, relationGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertRelationOutput(response, expectedResponse)
    }

    /**
     * GIVEN relation output between two legal entities
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees relation output
     *
     */
    @ParameterizedTest
    @EnumSource(GateTestTypes.LegalEntityRelationType::class)
    fun `search updated relation output between legal entities`(legalEntityRelationType: GateTestTypes.LegalEntityRelationType) {
        //GIVEN
        val (relationInput, _) = testDataClient.relation.createLegalEntityRelationOutput(testName, legalEntityRelationType.gateRelationType)
        val otherType = RelationTypeV7.entries.find { it != legalEntityRelationType.gateRelationType }!!
        val relationGoldenRecord = testDataClient.relation.updateLegalEntityRelationOutput(relationInput, "Updated $testName", otherType)

        //WHEN
        val response = gateClient.relationOutput.postSearch()

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(relationInput.externalId, relationGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertRelationOutput(response, expectedResponse)
    }

    /**
     * GIVEN relation output that is updated after its creation
     * WHEN output consumer searches for that output before and after the update
     * THEN the returned createdAt stays the output's creation timestamp, distinct from the updated result timestamp
     */
    @Test
    fun `relation output createdAt is unchanged by output updates`() {
        //GIVEN
        val (relationInput, _) = testDataClient.relation.createLegalEntityRelationOutput(testName)

        //WHEN
        val request = RelationOutputSearchV7Request(externalIds = listOf(relationInput.externalId))
        val beforeUpdate = gateClient.relationOutput.postSearch(request).content.single()

        testDataClient.relation.updateLegalEntityRelationOutput(relationInput, "$testName updated", RelationTypeV7.IsOwnedBy)
        val afterUpdate = gateClient.relationOutput.postSearch(request).content.single()

        //THEN - createdAt is the relation's creation timestamp and does not move with result updates
        Assertions.assertThat(afterUpdate.createdAt).isEqualTo(beforeUpdate.createdAt)
        Assertions.assertThat(beforeUpdate.updatedAt).isAfterOrEqualTo(beforeUpdate.createdAt)
        Assertions.assertThat(afterUpdate.updatedAt).isAfterOrEqualTo(beforeUpdate.updatedAt)
    }

    /**
     * GIVEN relation output between a legal address and additional address
     * WHEN output consumer searches for output with that external-ID
     * THEN output consumer sees relation output
     *
     */
    @ParameterizedTest
    @EnumSource(GateTestTypes.AddressRelationType::class)
    fun `search relation output between legal address and additional address`(addressRelationType: GateTestTypes.AddressRelationType) {
        //GIVEN
        val (relationInput, relationGoldenRecord) = testDataClient.relation.createAddressRelationOutput(testName, addressRelationType.gateRelationType)

        //WHEN
        val response = gateClient.relationOutput.postSearch()

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(relationInput.externalId, relationGoldenRecord)
        val expectedResponse = PageDto(1, 1, 0, 1, listOf(expectedOutput))

        assertRepo.assertRelationOutput(response, expectedResponse)
    }


    /**
     * GIVEN no relation outputs
     * WHEN output consumer searches without filters
     * THEN an empty page is returned
     */
    @Test
    fun `find no outputs when none exist`() {
        //WHEN
        val response = gateClient.relationOutput.postSearch()

        //THEN
        val emptyOutputs: List<RelationOutputV7Dto> = emptyList()
        assertRepo.assertRelationOutput(response, PageDto(0, 0, 0, 0, emptyOutputs))
    }

    /**
     * GIVEN three relation outputs
     * WHEN output consumer searches by a single external ID
     * THEN only the output with that external ID is returned
     */
    @Test
    fun `find output by external ID`() {
        //GIVEN
        val (inquired, goldenRecord) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(RelationOutputSearchV7Request(externalIds = listOf(inquired.externalId)))

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(inquired.externalId, goldenRecord)
        assertRepo.assertRelationOutput(response, PageDto(1, 1, 0, 1, listOf(expectedOutput)))
    }

    /**
     * GIVEN three relation outputs
     * WHEN output consumer searches by two external IDs
     * THEN only the two matching outputs are returned
     */
    @Test
    fun `find outputs by multiple external IDs`() {
        //GIVEN
        val (rel1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        val (rel2, golden2) = testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(externalIds = listOf(rel1.externalId, rel2.externalId))
        )

        //THEN
        val expectedOutputs = listOf(
            testData.relation.output.fromGoldenRecord(rel1.externalId, golden1),
            testData.relation.output.fromGoldenRecord(rel2.externalId, golden2)
        )
        assertRepo.assertRelationOutput(response, PageDto(2, 1, 0, 2, expectedOutputs))
    }

    /**
     * GIVEN three relation outputs of potentially differing types
     * WHEN output consumer filters by a specific relation type
     * THEN only outputs of that type are returned
     */
    @Test
    fun `find outputs by relation type`() {
        //GIVEN
        val (rel1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        val (rel2, golden2) = testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        val (rel3, golden3) = testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        val filterType = SharableRelationTypeV7.valueOf(golden1.relationType.name)

        //WHEN
        val response = gateClient.relationOutput.postSearch(RelationOutputSearchV7Request(relationType = filterType))

        //THEN
        val allOutputs = listOf(
            testData.relation.output.fromGoldenRecord(rel1.externalId, golden1),
            testData.relation.output.fromGoldenRecord(rel2.externalId, golden2),
            testData.relation.output.fromGoldenRecord(rel3.externalId, golden3)
        )
        val expectedOutputs = allOutputs.filter { it.relationType == filterType }
        assertRepo.assertRelationOutput(response, PageDto(expectedOutputs.size.toLong(), 1, 0, expectedOutputs.size, expectedOutputs))
    }

    /**
     * GIVEN three relation outputs with distinct source BPNs
     * WHEN output consumer filters by a single source BPN
     * THEN only the output with that source BPN is returned
     */
    @Test
    fun `find output by source BPN`() {
        //GIVEN
        val (inquired, goldenRecord) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(sourceBpns = listOf(goldenRecord.businessPartnerSourceBpn))
        )

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(inquired.externalId, goldenRecord)
        assertRepo.assertRelationOutput(response, PageDto(1, 1, 0, 1, listOf(expectedOutput)))
    }

    /**
     * GIVEN three relation outputs with distinct source BPNs
     * WHEN output consumer filters by two source BPNs
     * THEN only the two matching outputs are returned
     */
    @Test
    fun `find outputs by multiple source BPNs`() {
        //GIVEN
        val (rel1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        val (rel2, golden2) = testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(sourceBpns = listOf(golden1.businessPartnerSourceBpn, golden2.businessPartnerSourceBpn))
        )

        //THEN
        val expectedOutputs = listOf(
            testData.relation.output.fromGoldenRecord(rel1.externalId, golden1),
            testData.relation.output.fromGoldenRecord(rel2.externalId, golden2)
        )
        assertRepo.assertRelationOutput(response, PageDto(2, 1, 0, 2, expectedOutputs))
    }

    /**
     * GIVEN three relation outputs with distinct target BPNs
     * WHEN output consumer filters by a single target BPN
     * THEN only the output with that target BPN is returned
     */
    @Test
    fun `find output by target BPN`() {
        //GIVEN
        val (inquired, goldenRecord) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(targetBpns = listOf(goldenRecord.businessPartnerTargetBpn))
        )

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(inquired.externalId, goldenRecord)
        assertRepo.assertRelationOutput(response, PageDto(1, 1, 0, 1, listOf(expectedOutput)))
    }

    /**
     * GIVEN three relation outputs with distinct target BPNs
     * WHEN output consumer filters by two target BPNs
     * THEN only the two matching outputs are returned
     */
    @Test
    fun `find outputs by multiple target BPNs`() {
        //GIVEN
        val (rel1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        val (rel2, golden2) = testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(targetBpns = listOf(golden1.businessPartnerTargetBpn, golden2.businessPartnerTargetBpn))
        )

        //THEN
        val expectedOutputs = listOf(
            testData.relation.output.fromGoldenRecord(rel1.externalId, golden1),
            testData.relation.output.fromGoldenRecord(rel2.externalId, golden2)
        )
        assertRepo.assertRelationOutput(response, PageDto(2, 1, 0, 2, expectedOutputs))
    }

    /**
     * GIVEN outputs created before and after a timestamp
     * WHEN output consumer filters by updatedAtFrom set to that timestamp
     * THEN only outputs created after the timestamp are returned
     */
    @WireNotRecorded("The test filters by a time it takes itself, which lies in the past when replayed")
    @Test
    fun `find outputs updated after timestamp`() {
        //GIVEN
        testDataClient.relation.createLegalEntityRelationOutput("$testName old 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName old 2")

        val updatedAtFrom = Instant.now()

        val (new1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName new 1")
        val (new2, golden2) = testDataClient.relation.createLegalEntityRelationOutput("$testName new 2")

        //WHEN
        val response = gateClient.relationOutput.postSearch(RelationOutputSearchV7Request(updatedAtFrom = updatedAtFrom))

        //THEN
        val expectedOutputs = listOf(
            testData.relation.output.fromGoldenRecord(new1.externalId, golden1),
            testData.relation.output.fromGoldenRecord(new2.externalId, golden2)
        )
        assertRepo.assertRelationOutput(response, PageDto(2, 1, 0, 2, expectedOutputs))
    }

    /**
     * GIVEN several relation outputs with different types, sources and targets
     * WHEN output consumer applies multiple filters simultaneously
     * THEN only the single output matching all criteria is returned
     */
    @Test
    fun `find output using combined filters`() {
        //GIVEN
        val (rel1, golden1) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        val (rel2, _) = testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        val filterType = SharableRelationTypeV7.valueOf(golden1.relationType.name)

        //WHEN
        val response = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(
                externalIds = listOf(rel1.externalId, rel2.externalId),
                relationType = filterType,
                sourceBpns = listOf(golden1.businessPartnerSourceBpn)
            )
        )

        //THEN
        val expectedOutput = testData.relation.output.fromGoldenRecord(rel1.externalId, golden1)
        assertRepo.assertRelationOutput(response, PageDto(1, 1, 0, 1, listOf(expectedOutput)))
    }

    /**
     * GIVEN a relation output that gets updated with new source and target business partners
     * WHEN output consumer searches by the new source and target BPNs
     * THEN the updated output is returned; searching by the superseded BPNs returns nothing
     */
    @Test
    fun `search updated output is findable by new source and target BPNs`() {
        //GIVEN
        val (relationInput, initialGoldenRecord) = testDataClient.relation.createLegalEntityRelationOutput(testName, RelationTypeV7.IsManagedBy)
        val updatedGoldenRecord = testDataClient.relation.updateLegalEntityRelationOutput(relationInput, "$testName updated", RelationTypeV7.IsOwnedBy)

        //WHEN - search by new source and target BPNs
        val responseByNewBpns = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(
                sourceBpns = listOf(updatedGoldenRecord.businessPartnerSourceBpn),
                targetBpns = listOf(updatedGoldenRecord.businessPartnerTargetBpn)
            )
        )

        //WHEN - search by the superseded source BPN
        val responseByOldSource = gateClient.relationOutput.postSearch(
            RelationOutputSearchV7Request(sourceBpns = listOf(initialGoldenRecord.businessPartnerSourceBpn))
        )

        //THEN - new BPNs find the updated output
        val expectedOutput = testData.relation.output.fromGoldenRecord(relationInput.externalId, updatedGoldenRecord)
        assertRepo.assertRelationOutput(responseByNewBpns, PageDto(1, 1, 0, 1, listOf(expectedOutput)))

        //THEN - superseded source BPN returns nothing
        assertRepo.assertRelationOutput(responseByOldSource, PageDto(0, 0, 0, 0, emptyList()))
    }
}