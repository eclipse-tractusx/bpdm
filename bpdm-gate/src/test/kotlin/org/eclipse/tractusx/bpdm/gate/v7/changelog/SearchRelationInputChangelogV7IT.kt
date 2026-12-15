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

package org.eclipse.tractusx.bpdm.gate.v7.changelog

import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogGateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogSearchV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.withRelationType
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test
import java.time.Instant

class SearchRelationInputChangelogV7IT : UnscheduledGateTestBaseV7() {

    private val anyTime = Instant.now()

    /**
     * GIVEN created relation input
     * WHEN input consumer searches for relation input changelogs
     * THEN input consumer sees created changelog
     */
    @Test
    fun `find relation input create changelog`() {
        //GIVEN
        val relation = testDataClient.relation.upsertRelationInputWithBusinessPartners(testName, RelationTypeV7.IsManagedBy)

        //WHEN
        val response = gateClient.relationChangelog.getInputChangelog(PaginationRequest(), ChangelogSearchV7Request())

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(relation.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation input updated
     * WHEN input consumer searches for relation input changelogs
     * THEN input consumer sees update changelog after create changelog
     */
    @Test
    fun `find relation input update changelog`() {
        //GIVEN
        testDataClient.relation.upsertRelationInputWithBusinessPartners(testName, RelationTypeV7.IsManagedBy)
        val updateEntry = testData.relation.input.request.fromSeed(testName).withRelationType(RelationTypeV7.IsOwnedBy)
        testDataClient.relation.upsertRelationInput(updateEntry)

        //WHEN
        val response = gateClient.relationChangelog.getInputChangelog(PaginationRequest(), ChangelogSearchV7Request())

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(testName, anyTime, ChangelogTypeV7.CREATE),
            ChangelogGateV7Dto(testName, anyTime, ChangelogTypeV7.UPDATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation inputs with distinct external-IDs
     * WHEN input consumer searches for relation input changelogs by external-ID
     * THEN input consumer sees only changelog for that external-ID
     */
    @Test
    fun `find relation input changelogs by external-ID`() {
        //GIVEN
        val rel1 = testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 1", RelationTypeV7.IsManagedBy)
        testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 2", RelationTypeV7.IsOwnedBy)
        testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 3", RelationTypeV7.IsManagedBy)

        //WHEN
        val request = ChangelogSearchV7Request(externalIds = setOf(rel1.externalId))
        val response = gateClient.relationChangelog.getInputChangelog(PaginationRequest(), request)

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(rel1.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation input created after time X
     * WHEN input consumer searches for relation input changelogs after time X
     * THEN input consumer sees only the changelog entry created after time X
     */
    @WireNotRecorded("The test filters by a time it takes itself, which lies in the past when replayed")
    @Test
    fun `find relation input changelogs by timestamp after`() {
        //GIVEN
        testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 1", RelationTypeV7.IsManagedBy)
        testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 2", RelationTypeV7.IsOwnedBy)

        val timeX = Instant.now()

        val rel3 = testDataClient.relation.upsertRelationInputWithBusinessPartners("$testName 3", RelationTypeV7.IsManagedBy)

        //WHEN
        val request = ChangelogSearchV7Request(timestampAfter = timeX)
        val response = gateClient.relationChangelog.getInputChangelog(PaginationRequest(), request)

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(rel3.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }
}
