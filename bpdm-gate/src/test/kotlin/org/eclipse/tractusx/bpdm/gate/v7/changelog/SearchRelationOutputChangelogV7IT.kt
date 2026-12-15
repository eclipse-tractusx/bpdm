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
import org.eclipse.tractusx.bpdm.gate.api.v7.exception.ChangeLogOutputErrorV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogGateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogSearchV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.ChangelogTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.changelog.PageChangeLogV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.error.ErrorInfoV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test
import java.time.Instant

class SearchRelationOutputChangelogV7IT : UnscheduledGateTestBaseV7() {

    private val anyTime = Instant.now()

    /**
     * GIVEN created relation output
     * WHEN output consumer searches for relation output changelogs
     * THEN output consumer sees created changelog
     */
    @Test
    fun `find relation output create changelog`() {
        //GIVEN
        val (relationInput, _) = testDataClient.relation.createLegalEntityRelationOutput(testName)

        //WHEN
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), ChangelogSearchV7Request())

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(relationInput.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation output updated
     * WHEN output consumer searches for relation output changelogs
     * THEN output consumer sees update changelog after create changelog
     */
    @Test
    fun `find relation output update changelog`() {
        //GIVEN
        val (relationInput, _) = testDataClient.relation.createLegalEntityRelationOutput(testName)
        testDataClient.relation.updateLegalEntityRelationOutput(relationInput, "Updated $testName", RelationTypeV7.IsOwnedBy)

        //WHEN
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), ChangelogSearchV7Request())

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(relationInput.externalId, anyTime, ChangelogTypeV7.CREATE),
            ChangelogGateV7Dto(relationInput.externalId, anyTime, ChangelogTypeV7.UPDATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation outputs with distinct external-IDs
     * WHEN output consumer searches for relation output changelogs by external-ID
     * THEN output consumer sees only changelog for that external-ID
     */
    @Test
    fun `find relation output changelogs by external-ID`() {
        //GIVEN
        val (rel1, _) = testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val request = ChangelogSearchV7Request(externalIds = setOf(rel1.externalId))
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), request)

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(rel1.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation output created after time X
     * WHEN output consumer searches for relation output changelogs after time X
     * THEN output consumer sees only the changelog entry created after time X
     */
    @WireNotRecorded("The test filters by a time it takes itself, which lies in the past when replayed")
    @Test
    fun `find relation output changelogs by timestamp after`() {
        //GIVEN
        testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")

        val timeX = Instant.now()

        val (rel3, _) = testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val request = ChangelogSearchV7Request(timestampAfter = timeX)
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), request)

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(rel3.externalId, anyTime, ChangelogTypeV7.CREATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN relation output A created before time X, then updated after time X, and relation output B created after time X
     * WHEN output consumer searches for changelogs by external-ID of A and after time X
     * THEN output consumer sees only the update changelog entry for A
     */
    @WireNotRecorded("The test filters by a time it takes itself, which lies in the past when replayed")
    @Test
    fun `find relation output changelogs combining external-ID and timestamp filters`() {
        //GIVEN
        val (relA, _) = testDataClient.relation.createLegalEntityRelationOutput("$testName A")

        val timeX = Instant.now()

        testDataClient.relation.updateLegalEntityRelationOutput(relA, "Updated $testName A", RelationTypeV7.IsOwnedBy)
        testDataClient.relation.createLegalEntityRelationOutput("$testName B")

        //WHEN
        val request = ChangelogSearchV7Request(externalIds = setOf(relA.externalId), timestampAfter = timeX)
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), request)

        //THEN
        val expected = testData.changelog.ofOnePage(
            ChangelogGateV7Dto(relA.externalId, anyTime, ChangelogTypeV7.UPDATE)
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN no changelog entry exists for a given external-ID
     * WHEN output consumer searches for relation output changelogs by that external-ID
     * THEN output consumer gets an empty page without errors
     */
    @Test
    fun `ignore non-existing external-ID in relation output changelog`() {
        //GIVEN
        testDataClient.relation.createLegalEntityRelationOutput(testName)
        val unknownExternalId = "non-existing-relation-external-id"

        //WHEN
        val request = ChangelogSearchV7Request(externalIds = setOf(unknownExternalId))
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(), request)

        //THEN
        val expected = PageChangeLogV7Dto(
            totalElements = 0L,
            totalPages = 0,
            page = 0,
            contentSize = 0,
            content = emptyList<ChangelogGateV7Dto>(),
            invalidEntries = 0,
            errors = emptyList<ErrorInfoV7<ChangeLogOutputErrorV7>>()
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN multiple relation output changelog entries
     * WHEN output consumer requests the first page with a page size smaller than the total
     * THEN output consumer sees only the entries for that page and correct pagination metadata
     */
    @Test
    fun `paginate relation output changelogs - first page`() {
        //GIVEN
        testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(page = 0, size = 2), ChangelogSearchV7Request())

        //THEN
        val expected = PageChangeLogV7Dto(
            totalElements = 3L,
            totalPages = 2,
            page = 0,
            contentSize = 2,
            content = listOf(
                ChangelogGateV7Dto("$testName 1", anyTime, ChangelogTypeV7.CREATE),
                ChangelogGateV7Dto("$testName 2", anyTime, ChangelogTypeV7.CREATE)
            ),
            invalidEntries = 0,
            errors = emptyList()
        )
        assertRepo.assertChangelog(response, expected)
    }

    /**
     * GIVEN multiple relation output changelog entries
     * WHEN output consumer requests the second page with a page size smaller than the total
     * THEN output consumer sees the remaining entries and correct pagination metadata
     */
    @Test
    fun `paginate relation output changelogs - second page`() {
        //GIVEN
        testDataClient.relation.createLegalEntityRelationOutput("$testName 1")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 2")
        testDataClient.relation.createLegalEntityRelationOutput("$testName 3")

        //WHEN
        val response = gateClient.relationChangelog.getOutputChangelog(PaginationRequest(page = 1, size = 2), ChangelogSearchV7Request())

        //THEN
        val expected = PageChangeLogV7Dto(
            totalElements = 3L,
            totalPages = 2,
            page = 1,
            contentSize = 1,
            content = listOf(
                ChangelogGateV7Dto("$testName 3", anyTime, ChangelogTypeV7.CREATE)
            ),
            invalidEntries = 0,
            errors = emptyList()
        )
        assertRepo.assertChangelog(response, expected)
    }
}
