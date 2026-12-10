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

package org.eclipse.tractusx.bpdm.gate.v7.sharingstate

import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.sharingstate.RelationSharingStateErrorCodeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.sharingstate.RelationSharingStateTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.sharingstate.RelationSharingStateV7Dto
import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorTypeV7
import org.junit.jupiter.api.Test
import java.time.Instant

class FindRelationSharingStatesV7IT : UnscheduledGateTestBaseV7() {

    /**
     * GIVEN three upserted relations
     * WHEN input consumer searches for relation sharing state by external ID
     * THEN only the sharing state for that relation is returned
     */
    @Test
    fun `find relation sharing state by external id`() {
        //GIVEN
        testDataClient.relation.upsertRelationInputWithBusinessPartners("IGNORED 1 $testName", RelationTypeV7.IsManagedBy)
        testDataClient.relation.upsertRelationInputWithBusinessPartners("IGNORED 2 $testName", RelationTypeV7.IsOwnedBy)
        val relation = testDataClient.relation.upsertRelationInputWithBusinessPartners(testName, RelationTypeV7.IsManagedBy)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Ready,
            taskId = null,
            updatedAt = Instant.MIN
        )
        val expectedResponse = PageDto(1L, 1, 0, 1, listOf(expected))
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN three upserted relations
     * WHEN input consumer searches for sharing states by all three external IDs
     * THEN all three relation sharing states are returned
     */
    @Test
    fun `find relation sharing states by multiple external ids`() {
        //GIVEN
        val rel1 = testDataClient.relation.upsertRelationInputWithBusinessPartners("1 $testName", RelationTypeV7.IsManagedBy)
        val rel2 = testDataClient.relation.upsertRelationInputWithBusinessPartners("2 $testName", RelationTypeV7.IsOwnedBy)
        val rel3 = testDataClient.relation.upsertRelationInputWithBusinessPartners("3 $testName", RelationTypeV7.IsAlternativeHeadquarterFor)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get(
            externalIds = listOf(rel1.externalId, rel2.externalId, rel3.externalId)
        )

        //THEN
        val expectedStates = listOf(rel1, rel2, rel3).map { rel ->
            RelationSharingStateV7Dto(
                externalId = rel.externalId,
                sharingStateType = RelationSharingStateTypeV7.Ready,
                taskId = null,
                updatedAt = Instant.MIN
            )
        }
        val expectedResponse = PageDto(3L, 1, 0, 3, expectedStates)
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN a relation in Ready state
     * WHEN input consumer searches relation sharing states
     * THEN the relation's sharing state shows Ready
     */
    @Test
    fun `find ready relation sharing state`() {
        //GIVEN
        val relation = testDataClient.relation.upsertRelationInputWithBusinessPartners(testName, RelationTypeV7.IsManagedBy)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get()

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Ready,
            taskId = null,
            updatedAt = Instant.MIN
        )
        val expectedResponse = PageDto(1L, 1, 0, 1, listOf(expected))
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN a relation moved to Pending state (with source/target BP outputs present)
     * WHEN input consumer searches relation sharing states
     * THEN the relation's sharing state shows Pending with the orchestrator task ID
     */
    @Test
    fun `find pending relation sharing state`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationInputWithRefinedLegalEntityBPs(testName)
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get()

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Pending,
            taskId = createdTask.taskId,
            updatedAt = Instant.MIN
        )
        val expectedResponse = PageDto(1L, 1, 0, 1, listOf(expected))
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN a relation refined to Success state (with source/target BP outputs present)
     * WHEN input consumer searches relation sharing states
     * THEN the relation's sharing state shows Success with the orchestrator task ID
     */
    @Test
    fun `find success relation sharing state`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationInputWithRefinedLegalEntityBPs(testName)
        val refinedTask = testDataClient.relation.setRelationStateToSuccess(relation.externalId)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get()

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Success,
            taskId = refinedTask.taskId,
            updatedAt = Instant.MIN
        )
        val expectedResponse = PageDto(1L, 1, 0, 1, listOf(expected))
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN a relation moved to Error state (with source/target BP outputs present)
     * WHEN input consumer searches relation sharing states
     * THEN the relation's sharing state shows Error with the error code and message
     */
    @Test
    fun `find error relation sharing state`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationInputWithRefinedLegalEntityBPs(testName)
        val errorTask = testDataClient.relation.setRelationStateToError(relation.externalId, errorType = TaskRelationsErrorTypeV7.Unspecified)

        //WHEN
        val actualResponse = gateClient.relationSharingState.get()

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Error,
            sharingErrorCode = RelationSharingStateErrorCodeV7.SharingProcessError,
            sharingErrorMessage = errorTask.processingState.errors.single().description,
            taskId = errorTask.taskId,
            updatedAt = Instant.MIN
        )
        val expectedResponse = PageDto(1L, 1, 0, 1, listOf(expected))
        assertRepo.assertRelationSharingStates(actualResponse, expectedResponse)
    }

    /**
     * GIVEN relations in Pending and Ready states
     * WHEN input consumer filters by a specific sharing state type
     * THEN only relations in that state are returned
     */
    @Test
    fun `filter relation sharing states by sharing state type`() {
        //GIVEN - create relPending with refined BP outputs, move it to Pending, then create relReady (stays Ready)
        val relPending = testDataClient.relation.createRelationInputWithRefinedLegalEntityBPs("pending $testName")
        val createdTask = testDataClient.relation.setRelationStateToPending(relPending.externalId)

        val relReady = testDataClient.relation.upsertRelationInputWithBusinessPartners("ready $testName", RelationTypeV7.IsOwnedBy)

        //WHEN filter by Pending
        val pendingResponse = gateClient.relationSharingState.get(sharingStateTypes = listOf(RelationSharingStateTypeV7.Pending))

        //THEN only the Pending relation is returned
        val expectedPending = RelationSharingStateV7Dto(
            externalId = relPending.externalId,
            sharingStateType = RelationSharingStateTypeV7.Pending,
            taskId = createdTask.taskId,
            updatedAt = Instant.MIN
        )
        assertRepo.assertRelationSharingStates(pendingResponse, PageDto(1L, 1, 0, 1, listOf(expectedPending)))

        //WHEN filter by Ready
        val readyResponse = gateClient.relationSharingState.get(sharingStateTypes = listOf(RelationSharingStateTypeV7.Ready))

        //THEN only the Ready relation is returned
        val expectedReady = RelationSharingStateV7Dto(
            externalId = relReady.externalId,
            sharingStateType = RelationSharingStateTypeV7.Ready,
            taskId = null,
            updatedAt = Instant.MIN
        )
        assertRepo.assertRelationSharingStates(readyResponse, PageDto(1L, 1, 0, 1, listOf(expectedReady)))
    }

    /**
     * GIVEN three upserted relations
     * WHEN input consumer requests sharing states with page size 2
     * THEN pages are returned with correct metadata and all three relations across both pages
     */
    @Test
    fun `paginate relation sharing states across multiple pages`() {
        //GIVEN
        val rel1 = testDataClient.relation.upsertRelationInputWithBusinessPartners("1 $testName", RelationTypeV7.IsManagedBy)
        val rel2 = testDataClient.relation.upsertRelationInputWithBusinessPartners("2 $testName", RelationTypeV7.IsOwnedBy)
        val rel3 = testDataClient.relation.upsertRelationInputWithBusinessPartners("3 $testName", RelationTypeV7.IsAlternativeHeadquarterFor)

        //WHEN
        val page0 = gateClient.relationSharingState.get(paginationRequest = PaginationRequest(page = 0, size = 2))
        val page1 = gateClient.relationSharingState.get(paginationRequest = PaginationRequest(page = 1, size = 2))

        //THEN
        assertRepo.assertRelationSharingStatePageMetadata(page0, totalElements = 3L, totalPages = 2, page = 0, contentSize = 2)
        assertRepo.assertRelationSharingStatePageMetadata(page1, totalElements = 3L, totalPages = 2, page = 1, contentSize = 1)

        val allReturned = page0.content + page1.content
        val expectedStates = listOf(rel1, rel2, rel3).map { rel ->
            RelationSharingStateV7Dto(
                externalId = rel.externalId,
                sharingStateType = RelationSharingStateTypeV7.Ready,
                taskId = null,
                updatedAt = Instant.MIN
            )
        }
        assertRepo.assertRelationSharingStates(allReturned, expectedStates)
    }

    /**
     * GIVEN two upserted relations
     * WHEN input consumer requests a page beyond the available data
     * THEN an empty page with correct total metadata is returned
     */
    @Test
    fun `get page beyond available relation sharing states returns empty`() {
        //GIVEN
        testDataClient.relation.upsertRelationInputWithBusinessPartners("1 $testName", RelationTypeV7.IsManagedBy)
        testDataClient.relation.upsertRelationInputWithBusinessPartners("2 $testName", RelationTypeV7.IsOwnedBy)

        //WHEN
        val response = gateClient.relationSharingState.get(paginationRequest = PaginationRequest(page = 1, size = 5))

        //THEN
        assertRepo.assertRelationSharingStatePageMetadata(response, totalElements = 2L, totalPages = 1, page = 1, contentSize = 0)
    }

    /**
     * GIVEN an IsReplacedBy relation where both sides have a site output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because a site can be replaced by another site
     */
    @Test
    fun `IsReplacedBy between two site outputs leads to pending sharing state`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsReplacedBy,
            { testDataClient.businessPartner.refineToSite(it) },
            { testDataClient.businessPartner.refineToSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsManagedBy relation where the source has a legal entity output and the target has a site output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsManagedBy relates the legal entities of both sides
     */
    @Test
    fun `IsManagedBy between legal entity source and site target is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsManagedBy,
            { testDataClient.businessPartner.refineToLegalEntity(it) },
            { testDataClient.businessPartner.refineToSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsManagedBy relation where the source has a site output and the target has a legal entity output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsManagedBy relates the legal entities of both sides
     */
    @Test
    fun `IsManagedBy between site source and legal entity target is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsManagedBy,
            { testDataClient.businessPartner.refineToSite(it) },
            { testDataClient.businessPartner.refineToLegalEntity(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsManagedBy relation where the source has a legal entity output and the target has an additional address output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsManagedBy relates the legal entities of both sides
     */
    @Test
    fun `IsManagedBy between legal entity source and additional address target is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsManagedBy,
            { testDataClient.businessPartner.refineToLegalEntity(it) },
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsManagedBy relation where the source has an additional address output and the target has a legal entity output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsManagedBy relates the legal entities of both sides
     */
    @Test
    fun `IsManagedBy between additional address source and legal entity target is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsManagedBy,
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) },
            { testDataClient.businessPartner.refineToLegalEntity(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsOwnedBy relation where both source and target have site outputs,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsOwnedBy relates the legal entities of both sides
     */
    @Test
    fun `IsOwnedBy between two sites is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsOwnedBy,
            { testDataClient.businessPartner.refineToSite(it) },
            { testDataClient.businessPartner.refineToSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsAlternativeHeadquarterFor relation where both source and target have additional address outputs,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsAlternativeHeadquarterFor relates the legal entities of both sides
     */
    @Test
    fun `IsAlternativeHeadquarterFor between two additional addresses is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsAlternativeHeadquarterFor,
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) },
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsReplacedBy relation where both source and target have legal entity outputs
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because IsReplacedBy is shared as a legal entity relation
     */
    @Test
    fun `IsReplacedBy between two legal entities is shared as legal entity relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationInputWithRefinedLegalEntityBPs(testName, RelationTypeV7.IsReplacedBy)
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = RelationSharingStateV7Dto(
            externalId = relation.externalId,
            sharingStateType = RelationSharingStateTypeV7.Pending,
            taskId = createdTask.taskId,
            updatedAt = Instant.MIN
        )
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsReplacedBy relation where the source has a site output and the target has an additional address output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because a pair claimed by neither the legal entity nor the site level
     *   is shared as a succession between the two addresses
     */
    @Test
    fun `IsReplacedBy between site source and additional address target is shared as address relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsReplacedBy,
            { testDataClient.businessPartner.refineToSite(it) },
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsReplacedBy relation where the source has a legal entity output and the target has a site output,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because only two legal entities succeed each other as legal entities,
     *   so this pair is shared as a succession between the two addresses
     */
    @Test
    fun `IsReplacedBy between legal entity source and site target is shared as address relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsReplacedBy,
            { testDataClient.businessPartner.refineToLegalEntity(it) },
            { testDataClient.businessPartner.refineToSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    /**
     * GIVEN an IsReplacedBy relation where both source and target have additional address outputs,
     *   and the golden record task creation has been triggered
     * WHEN input consumer searches for the relation sharing state
     * THEN the sharing state shows Pending because an additional address can be replaced by another address
     */
    @Test
    fun `IsReplacedBy between two additional addresses is shared as address relation`() {
        //GIVEN
        val relation = testDataClient.relation.createRelationWithOutputs(testName, RelationTypeV7.IsReplacedBy,
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) },
            { testDataClient.businessPartner.refineToAdditionalAddressOfSite(it) }
        )
        val createdTask = testDataClient.relation.setRelationStateToPending(relation.externalId, testName)

        //WHEN
        val actual = gateClient.relationSharingState.get(externalIds = listOf(relation.externalId))

        //THEN
        val expected = expectedPendingState(relation.externalId, createdTask.taskId)
        assertRepo.assertRelationSharingStates(actual, PageDto(1L, 1, 0, 1, listOf(expected)))
    }

    private fun expectedPendingState(externalId: String, taskId: String?) = RelationSharingStateV7Dto(
        externalId = externalId,
        sharingStateType = RelationSharingStateTypeV7.Pending,
        taskId = taskId,
        updatedAt = Instant.MIN
    )
}
