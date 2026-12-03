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

package org.eclipse.tractusx.bpdm.gate.v7.util

import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.gate.api.v7.client.GateV7Client
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.input.BusinessPartnerInputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.input.BusinessPartnerInputV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output.BusinessPartnerOutputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.sharingstate.PostSharingStateReadyV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.sharingstate.SharingStateTypeV7
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordConsistencyCheckApplicationService
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordCountedSyncApplicationService
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordTaskCreationApplicationService
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordTaskHealthCheckApplicationService
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordTaskResolutionApplicationService
import org.eclipse.tractusx.bpdm.gate.service.application.GoldenRecordUpdateApplicationService
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.LogisticAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.changelog.ChangelogEntryVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.changelog.ChangelogTypeV7
import org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity.LegalEntityWithLegalAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteWithMainAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.test.testdata.GoldenRecordMockFactory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.TestDataFactoryGateV7
import org.eclipse.tractusx.bpdm.test.testdata.orchestrator.OrchestratorMockDataFactory
import org.eclipse.tractusx.bpdm.test.testdata.pool.PoolMockDataFactory
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessPartnerV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordUpdateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskClientStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.UncategorizedScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.common.dto.BusinessPartnerType
import java.time.Instant

class BusinessPartnerTestDataClientV7(
    private val gateClient: GateV7Client,
    private val testDataFactory: TestDataFactoryGateV7,
    private val orchestratorMockDataFactory: OrchestratorMockDataFactory,
    private val taskCreationService: GoldenRecordTaskCreationApplicationService,
    private val taskResolutionService: GoldenRecordTaskResolutionApplicationService,
    private val taskHealthCheckService: GoldenRecordTaskHealthCheckApplicationService,
    private val consistencyCheckService: GoldenRecordConsistencyCheckApplicationService,
    private val goldenRecordCountedSyncService: GoldenRecordCountedSyncApplicationService,
    private val goldenRecordMockFactory: GoldenRecordMockFactory,
    private val poolMockDataFactory: PoolMockDataFactory,
    private val goldenRecordUpdateService: GoldenRecordUpdateApplicationService,
    private val tenantBpnL: String,
) {

    fun upsertInput(seed: String, process: String? = null): BusinessPartnerInputV7Dto {
        val request = testDataFactory.businessPartner.input.request.fromSeed(seed).copy(process = process)
        return upsertInput(request)
    }

    /** Runs an alternative worker's successful result through the real Gate API. */
    fun refineAlternatively(input: BusinessPartnerInputV7Dto, process: String): BusinessPartnerOutputV7Dto {
        val state = gateClient.sharingState.getSharingStates(
            PaginationRequest(), listOf(input.externalId), processes = listOf(process)
        ).content.single().sharingStateType
        if (state == SharingStateTypeV7.Initial) setStateToReady(input.externalId)
        return gateClient.businessParters.upsertBusinessPartnersOutput(
            listOf(testDataFactory.businessPartner.output.alternativeRequest(input, process))
        ).single()
    }

    /** Marks a record picked up without invoking any golden record task. */
    fun setAlternativeStateToPending(externalId: String, process: String) {
        gateClient.sharingState.postSharingStatePending(
            org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.sharingstate.PostSharingStatePendingV7Request(listOf(externalId), process)
        )
    }

    fun upsertInput(request: BusinessPartnerInputV7Request): BusinessPartnerInputV7Dto {
        return gateClient.businessParters.upsertBusinessPartnersInput(listOf(request)).body!!.single()
    }

    fun setStateToReady(externalId: String) {
        gateClient.sharingState.postSharingStateReady(PostSharingStateReadyV7Request(listOf(externalId)))
    }

    fun setStateToPending(externalId: String, seed: String = externalId): TaskClientStateV7Dto {
        setStateToReady(externalId)
        val createdTask = orchestratorMockDataFactory.mockCreateTask(seed)
        taskCreationService.createTasksForReadyBusinessPartners()
        return createdTask
    }

    fun sharedBusinessPartnerOf(externalId: String, seed: String = externalId): BusinessPartnerV7Dto {
        // Other tests share this mock server, so only what is recorded from here on is this record's sharing.
        orchestratorMockDataFactory.resetRecordedRequests()
        setStateToPending(externalId, seed)
        return orchestratorMockDataFactory.getCreatedTaskBusinessPartners().single()
    }

    fun goldenRecordCountedSyncedToOrchestrator(): List<SharingMemberRecordUpdateV7Request> {
        orchestratorMockDataFactory.mockSharingMemberRecordUpdates()
        orchestratorMockDataFactory.resetRecordedRequests()
        goldenRecordCountedSyncService.synchronizeGoldenRecordCounted()
        return orchestratorMockDataFactory.getSharingMemberRecordUpdates()
    }

    fun setStateToSuccess(externalId: String, seed: String = externalId): TaskClientStateV7Dto {
        val refinement = goldenRecordMockFactory.mockAdditionalAddressOfSiteRefinement(seed, null, emptyList())
        setStateToReady(externalId)
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return refinement.taskState
    }

    /** Runs refinement for [externalId] with task [taskSeed] resolving to [golden]'s existing golden records. */
    fun setStateToSuccess(externalId: String, taskSeed: String, golden: PoolMockDataFactory.AdditionalAddressOfSiteResult): TaskClientStateV7Dto {
        val task = orchestratorMockDataFactory.mockRefineToAdditionalAddressOfSite(
            taskSeed, golden.legalEntityParent, golden.siteParent, golden.additionalAddress, null, emptyList()
        )
        setStateToReady(externalId)
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return task
    }

    fun setStateToError(externalId: String, seed: String = externalId, errorType: TaskErrorTypeV7): TaskClientStateV7Dto {
        val errorTask = orchestratorMockDataFactory.mockSharingError(seed, errorType)
        setStateToReady(externalId)
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return errorTask
    }

    fun setStateToResultWithoutCountry(externalId: String, seed: String = externalId): TaskClientStateV7Dto {
        val refinedTask = goldenRecordMockFactory.mockAdditionalAddressOfSiteRefinement(seed, null, emptyList()).taskState
        val refinedResult = refinedTask.businessPartnerResult
        val additionalAddress = refinedResult.additionalAddress!!
        val physicalAddressWithoutCountry = additionalAddress.postalProperties.physicalAddress.copy(country = null)
        val resultWithoutCountry = refinedResult.copy(
            additionalAddress = additionalAddress.copy(postalProperties = additionalAddress.postalProperties.copy(physicalAddress = physicalAddressWithoutCountry))
        )
        val incompleteTask = orchestratorMockDataFactory.mockTaskRefinedSuccessfully(refinedTask.taskId, resultWithoutCountry, seed)
        setStateToReady(externalId)
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return incompleteTask
    }

    fun setStateToTaskMissing(externalId: String, seed: String = externalId): TaskClientStateV7Dto {
        val createdTask = orchestratorMockDataFactory.mockMissingTask(seed)
        setStateToReady(externalId)
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return createdTask
    }

    fun setStateToPendingAfterHealthCheck(externalId: String, seed: String = externalId): TaskClientStateV7Dto {
        val createdTask = setStateToPending(externalId, seed)
        orchestratorMockDataFactory.mockTasksPending()
        taskHealthCheckService.checkPendingTasks()
        return createdTask
    }

    fun setStateToTaskLost(externalId: String, seed: String = externalId): TaskClientStateV7Dto =
        setStatesToTaskLost(listOf(externalId)).single()

    fun setStatesToTaskLost(externalIds: List<String>): List<TaskClientStateV7Dto> {
        val createdTasks = externalIds.map { setStateToPending(it) }
        orchestratorMockDataFactory.mockTasksLost()
        taskHealthCheckService.checkPendingTasks()
        return createdTasks
    }

    fun setStateToSuccessAfterConsistencyCheck(input: BusinessPartnerInputV7Dto): LegalEntityWithLegalAddressVerboseV7Dto {
        val goldenRecord = refineToLegalEntity(input)
        consistencyCheckService.checkSharedBusinessPartners()
        return goldenRecord
    }

    fun setStateToGoldenRecordLost(input: BusinessPartnerInputV7Dto): LegalEntityWithLegalAddressVerboseV7Dto =
        setStatesToGoldenRecordLost(listOf(input)).single()

    fun setStatesToGoldenRecordLost(inputs: List<BusinessPartnerInputV7Dto>): List<LegalEntityWithLegalAddressVerboseV7Dto> {
        val goldenRecords = inputs.map { refineToLegalEntity(it) }
        goldenRecordMockFactory.mockGoldenRecordsDeletedInPool()
        consistencyCheckService.checkSharedBusinessPartners()
        return goldenRecords
    }

    fun createOutput(seed: String): BusinessPartnerOutputV7Dto {
        val upsertedInput = upsertInput(seed)
        return refineToSuccess(upsertedInput)
    }

    fun updateOutput(output: BusinessPartnerOutputV7Dto, newSeed: String): BusinessPartnerOutputV7Dto {
        val upsertedInput = upsertInput(
            testDataFactory.businessPartner.input.request.fromSeed(newSeed).copy(externalId = output.externalId)
        )
        return refineToSuccess(upsertedInput)
    }

    fun refineToSuccess(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): BusinessPartnerOutputV7Dto {
        prepareLegalEntityRefinement(input, seed)
        return shareBusinessPartnerAndResolve(input.externalId)
    }

    fun refineToLegalEntity(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): LegalEntityWithLegalAddressVerboseV7Dto {
        val poolMockResult = prepareLegalEntityRefinement(input)
        shareBusinessPartnerAndResolve(input.externalId)
        return poolMockResult
    }

    fun refineToLegalEntityChangedInPool(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): LegalEntityWithLegalAddressVerboseV7Dto {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        val changedGoldenRecord = goldenRecordMockFactory.mockLegalEntityRefinementChangedInPool(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
        shareBusinessPartnerAndResolve(input.externalId)
        return changedGoldenRecord
    }

    fun refineToLegalEntityOnSite(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): PoolMockDataFactory.SiteWithLegalEntityParent {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        val poolMockResult = goldenRecordMockFactory.mockLegalEntityOnSiteRefinement(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
        shareBusinessPartnerAndResolve(input.externalId)
        return poolMockResult
    }

    fun refineToSite(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): PoolMockDataFactory.SiteWithLegalEntityParent {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        val poolMockResult = goldenRecordMockFactory.mockSiteRefinement(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
        shareBusinessPartnerAndResolve(input.externalId)
        return poolMockResult
    }

    fun refineToAdditionalAddressOfSite(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): PoolMockDataFactory.AdditionalAddressOfSiteResult {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        val refinement = goldenRecordMockFactory.mockAdditionalAddressOfSiteRefinement(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
        shareBusinessPartnerAndResolve(input.externalId)
        return refinement.poolResult
    }

    fun refineToAdditionalAddressWithAdditionalSites(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): PoolMockDataFactory.AdditionalAddressWithAdditionalSitesResult {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        val refinement = goldenRecordMockFactory.mockAdditionalAddressWithAdditionalSitesRefinement(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
        shareBusinessPartnerAndResolve(input.externalId)
        return refinement.poolResult
    }

    private fun prepareLegalEntityRefinement(input: BusinessPartnerInputV7Dto, seed: String = input.externalId): LegalEntityWithLegalAddressVerboseV7Dto {
        val owningCompany = if (input.isOwnCompanyData) tenantBpnL else null
        return goldenRecordMockFactory.mockLegalEntityRefinement(seed, owningCompany, input.nameParts, input.uncategorizedScriptVariants())
    }

    private fun shareBusinessPartnerAndResolve(externalId: String): BusinessPartnerOutputV7Dto {
        gateClient.sharingState.postSharingStateReady(PostSharingStateReadyV7Request(listOf(externalId)))
        taskCreationService.createTasksForReadyBusinessPartners()
        taskResolutionService.resolveFinishedTasks()
        return gateClient.businessParters.getBusinessPartnersOutput(listOf(externalId)).content.single()
    }

    /**
     * Lets the Pool report [changedAddress] as updated and synchronizes that change into the Gate output,
     * with the Pool returning [memberSites] as the sites the address belongs to.
     */
    fun syncAddressChangeFromPool(changedAddress: LogisticAddressVerboseV7Dto, memberSites: List<SiteWithMainAddressVerboseV7Dto>) {
        poolMockDataFactory.mockSiteSearchResult(memberSites)
        poolMockDataFactory.mockAddressSearchResult(changedAddress)
        poolMockDataFactory.mockChangelogSearchResult(
            listOf(ChangelogEntryVerboseV7Dto(changedAddress.address.bpna, BusinessPartnerType.ADDRESS, Instant.now(), ChangelogTypeV7.UPDATE))
        )
        goldenRecordUpdateService.updateFromPoolChanges()
    }
}

private fun BusinessPartnerInputV7Dto.uncategorizedScriptVariants() =
    scriptVariants.map { UncategorizedScriptVariantV7Dto(it.scriptCode, it.nameParts) }
