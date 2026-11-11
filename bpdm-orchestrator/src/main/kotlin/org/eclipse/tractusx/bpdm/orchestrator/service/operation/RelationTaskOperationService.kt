/*******************************************************************************
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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

package org.eclipse.tractusx.bpdm.orchestrator.service.operation

import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.common.model.DbTimestamp
import org.eclipse.tractusx.bpdm.common.model.toTimestamp
import org.eclipse.tractusx.bpdm.common.util.joinIdentifiersForLog
import org.eclipse.tractusx.bpdm.common.util.replace
import org.eclipse.tractusx.bpdm.orchestrator.config.StateMachineConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.config.TaskConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskResultStateSearchParsed
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsTaskErrorDb
import org.eclipse.tractusx.bpdm.orchestrator.exception.RelationsIllegalStateException
import org.eclipse.tractusx.bpdm.orchestrator.mapper.RawToDbMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskCreateBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskReserveParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskResolveBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskStateSearchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskStepResultParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskMode
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep
import org.eclipse.tractusx.bpdm.orchestrator.repository.RelationsGoldenRecordTaskRepository
import org.eclipse.tractusx.bpdm.orchestrator.repository.fetchRelationsData
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.Instant

/**
 * Writes relation tasks and moves them through the steps their mode defines.
 */
@Service
class RelationTaskOperationService(
    private val taskConfigProperties: TaskConfigProperties,
    private val taskRepository: RelationsGoldenRecordTaskRepository,
    private val rawToDbMapper: RawToDbMapper,
    private val stateMachineConfigProperties: StateMachineConfigProperties,
    private val sharingMemberRecordOperationService: SharingMemberRecordOperationService
) {

    private val logger = KotlinLogging.logger { }

    private val finishedResultStates = setOf(RelationsGoldenRecordTaskDb.ResultState.Success, RelationsGoldenRecordTaskDb.ResultState.Error)

    /**
     * Persists a task per entry of the batch, queued for the first step of the batch's mode, after aborting the pending
     * tasks of the same records; an entry naming no record gets a new one.
     */
    fun create(batch: RelationTaskCreateBatchParsed): List<RelationsGoldenRecordTaskDb> {
        val gateRecords = batch.entries.map { it.existingGateRecord ?: sharingMemberRecordOperationService.create(isGoldenRecordCounted = true) }
        abortOutdatedTasks(gateRecords.toSet())

        val createdTasks = batch.entries.zip(gateRecords)
            .map { (entry, gateRecord) -> createTask(batch.mode, entry.businessPartnerRelations, gateRecord) }

        if (createdTasks.isNotEmpty())
            logger.info { "Created ${createdTasks.size} relations golden record tasks in mode ${batch.mode}: ${createdTasks.toLogIdentifiers()}" }

        return createdTasks
    }

    private fun abortOutdatedTasks(records: Set<SharingMemberRecordDb>) {
        val abortedTasks = taskRepository.findTasksByGateRecordInAndProcessingStateResultState(records, RelationsGoldenRecordTaskDb.ResultState.Pending)
            .map { task -> abort(task) }

        if (abortedTasks.isNotEmpty())
            logger.info { "Aborted ${abortedTasks.size} outdated relations golden record tasks: ${abortedTasks.toLogIdentifiers()}" }
    }

    private fun createTask(mode: TaskMode, businessPartnerRelations: BusinessPartnerRelationsRaw, record: SharingMemberRecordDb): RelationsGoldenRecordTaskDb {
        logger.debug { "Creating relation task in mode $mode for business partner relations $businessPartnerRelations" }

        val initProcessingState = RelationsGoldenRecordTaskDb.ProcessingState(
            mode = mode,
            resultState = RelationsGoldenRecordTaskDb.ResultState.Pending,
            step = getInitialStep(mode),
            errors = mutableListOf(),
            stepState = RelationsGoldenRecordTaskDb.StepState.Queued,
            pendingTimeout = Instant.now().plus(taskConfigProperties.taskPendingTimeout).toTimestamp(),
            retentionTimeout = null
        )

        val initialTask = DbTimestamp.now().let { nowTime ->
            RelationsGoldenRecordTaskDb(
                gateRecord = record,
                processingState = initProcessingState,
                businessPartnerRelations = rawToDbMapper.toBusinessPartnerRelations(businessPartnerRelations),
                createdAt = nowTime,
                updatedAt = nowTime
            )
        }

        return taskRepository.save(initialTask)
    }

    /**
     * Returns the end of the task's retention period counted from its creation.
     */
    fun retentionEndFromCreation(task: RelationsGoldenRecordTaskDb): Instant =
        task.createdAt.instant.plus(taskConfigProperties.taskRetentionTimeout)

    /**
     * Returns the requested tasks that belong to the record they are requested with.
     */
    fun searchStates(criteria: RelationTaskStateSearchParsed): List<RelationsGoldenRecordTaskDb> {
        logger.debug { "Search for the states of ${criteria.entries.size} relation tasks" }
        val recordIdsByTaskId = criteria.entries.associate { it.taskId to it.recordId }

        return taskRepository.findByUuidIn(recordIdsByTaskId.keys)
            .also { taskRepository.fetchRelationsData(it) }
            .filter { task -> recordIdsByTaskId[task.uuid] == task.gateRecord.privateId.toString() }
    }

    /**
     * Returns the task for each requested task id in request order, null where no such task exists.
     */
    fun searchResultStates(criteria: RelationTaskResultStateSearchParsed): List<RelationsGoldenRecordTaskDb?> {
        logger.debug { "Search for the result states of ${criteria.taskIds.size} relation tasks" }
        val tasksByUuid = taskRepository.findByUuidIn(criteria.taskIds.toSet()).associateBy { it.uuid }

        return criteria.taskIds.map { tasksByUuid[it] }
    }

    /**
     * Returns the requested page of relation tasks that finished successfully or with an error after the given time, in
     * the order they finished.
     */
    fun searchFinished(finishedAfter: Instant, pageable: Pageable): Page<RelationsGoldenRecordTaskDb> {
        logger.debug { "Search for relation tasks finished after $finishedAfter, page ${pageable.pageNumber} of size ${pageable.pageSize}" }
        val pageInFinishingOrder = PageRequest.of(pageable.pageNumber, pageable.pageSize, Sort.Direction.ASC, "updatedAt")

        return taskRepository.findByProcessingStateResultStateInAndUpdatedAtAfter(finishedResultStates, finishedAfter.toTimestamp(), pageInFinishingOrder)
    }

    /**
     * Reserves up to the requested amount of tasks queued for the requested step.
     */
    fun reserve(request: RelationTaskReserveParsed): List<RelationsGoldenRecordTaskDb> {
        val queuedTasks = taskRepository.findByStepAndStepState(request.step, RelationsGoldenRecordTaskDb.StepState.Queued, Pageable.ofSize(request.amount))
            .content.toSet()
            .also { taskRepository.fetchRelationsData(it) }
        val reservedTasks = queuedTasks.map { reserve(it) }

        logger.debug { "Reserved ${reservedTasks.size} relation golden record tasks for step ${request.step}: ${reservedTasks.toLogIdentifiers()}" }

        return reservedTasks
    }

    /**
     * Reserves the queued task for its current step.
     */
    fun reserve(task: RelationsGoldenRecordTaskDb): RelationsGoldenRecordTaskDb {
        val state = task.processingState

        if (state.resultState != RelationsGoldenRecordTaskDb.ResultState.Pending || state.stepState != RelationsGoldenRecordTaskDb.StepState.Queued) {
            throw RelationsIllegalStateException(task.uuid, state)
        }

        task.processingState.stepState = RelationsGoldenRecordTaskDb.StepState.Reserved
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Applies each step result of the batch to its task, leaving out results for steps that were already resolved.
     */
    fun resolve(batch: RelationTaskResolveBatchParsed): List<RelationsGoldenRecordTaskDb> {
        val resolvedTasks = batch.entries.mapNotNull { entry ->
            when (entry) {
                is RelationTaskStepResultParsed.Succeeded -> resolveToSuccess(entry.task, batch.step, entry.businessPartnerRelations)
                is RelationTaskStepResultParsed.Failed -> resolveToError(entry.task, batch.step, entry.errors)
            }
        }

        logResolvedTasks(resolvedTasks, batch.step)

        return resolvedTasks
    }

    private fun logResolvedTasks(resolvedTasks: List<RelationsGoldenRecordTaskDb>, step: TaskStep) {
        val tasksByResultState = resolvedTasks.groupBy { it.processingState.resultState }

        tasksByResultState[RelationsGoldenRecordTaskDb.ResultState.Pending]
            ?.groupBy { it.processingState.step }
            ?.forEach { (nextStep, tasks) ->
                logger.info { "Advanced ${tasks.size} relation golden record tasks from step $step to step $nextStep: ${tasks.toLogIdentifiers()}" }
            }
        tasksByResultState[RelationsGoldenRecordTaskDb.ResultState.Success]
            ?.let { tasks -> logger.info { "Completed ${tasks.size} relation golden record tasks after step $step: ${tasks.toLogIdentifiers()}" } }
        tasksByResultState[RelationsGoldenRecordTaskDb.ResultState.Error]
            ?.let { tasks -> logger.info { "Failed ${tasks.size} relation golden record tasks in step $step: ${tasks.toLogIdentifiers()}" } }
    }

    /**
     * Resolves the given step of the task as successful, moving the task to its next step or to overall success, and
     * answers with null where the step was already resolved and the result is therefore ignored.
     */
    fun resolveToSuccess(task: RelationsGoldenRecordTaskDb, step: TaskStep, resultBusinessPartnerRelations: BusinessPartnerRelationsRaw): RelationsGoldenRecordTaskDb? {
        val state = task.processingState

        if (!isResolvableForStep(state, step)) {
            return ignoreAlreadyResolvedStep(task, step)
        }

        val nextStep = getNextStep(state.mode, state.step)

        if (nextStep != null) {
            task.processingState.toStep(nextStep)
        } else {
            task.processingState.toSuccess()
        }

        task.updateBusinessPartnerRelations(rawToDbMapper.toBusinessPartnerRelations(resultBusinessPartnerRelations))
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Resolves the given step of the task as failed and answers with null where the step was already resolved and the
     * errors are therefore ignored.
     */
    fun resolveToError(task: RelationsGoldenRecordTaskDb, step: TaskStep, errors: List<RelationTaskErrorRaw>): RelationsGoldenRecordTaskDb? {
        val state = task.processingState

        if (!isResolvableForStep(state, step)) {
            return ignoreAlreadyResolvedStep(task, step)
        }

        task.processingState.toError(errors.map { rawToDbMapper.toRelationTaskError(it) })
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Aborts the pending task.
     */
    fun abort(task: RelationsGoldenRecordTaskDb): RelationsGoldenRecordTaskDb {
        if (task.processingState.resultState != RelationsGoldenRecordTaskDb.ResultState.Pending)
            throw RelationsIllegalStateException(task.uuid, task.processingState)

        task.processingState.toAborted()
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    private fun ignoreAlreadyResolvedStep(task: RelationsGoldenRecordTaskDb, step: TaskStep): RelationsGoldenRecordTaskDb? {
        if (!hasAlreadyResolvedStep(task.processingState, step))
            throw RelationsIllegalStateException(task.uuid, task.processingState)

        logger.debug { "Task ${task.uuid} has already been processed for step $step. Result is ignored" }
        return null
    }

    private fun RelationsGoldenRecordTaskDb.ProcessingState.toStep(nextStep: TaskStep) {
        step = nextStep
        stepState = RelationsGoldenRecordTaskDb.StepState.Queued
    }

    private fun RelationsGoldenRecordTaskDb.ProcessingState.toSuccess() {
        resultState = RelationsGoldenRecordTaskDb.ResultState.Success
        stepState = RelationsGoldenRecordTaskDb.StepState.Success
        pendingTimeout = null
        retentionTimeout = Instant.now().plus(taskConfigProperties.taskRetentionTimeout).toTimestamp()
    }

    private fun RelationsGoldenRecordTaskDb.ProcessingState.toError(newErrors: List<RelationsTaskErrorDb>) {
        resultState = RelationsGoldenRecordTaskDb.ResultState.Error
        stepState = RelationsGoldenRecordTaskDb.StepState.Error
        errors.replace(newErrors)
        pendingTimeout = null
        retentionTimeout = Instant.now().plus(taskConfigProperties.taskRetentionTimeout).toTimestamp()
    }

    private fun RelationsGoldenRecordTaskDb.ProcessingState.toAborted() {
        resultState = RelationsGoldenRecordTaskDb.ResultState.Aborted
        stepState = RelationsGoldenRecordTaskDb.StepState.Aborted
        pendingTimeout = null
        retentionTimeout = Instant.now().plus(taskConfigProperties.taskRetentionTimeout).toTimestamp()
    }

    private fun getInitialStep(mode: TaskMode): TaskStep =
        stateMachineConfigProperties.modeSteps[mode]!!.first()

    private fun getNextStep(mode: TaskMode, currentStep: TaskStep): TaskStep? =
        stateMachineConfigProperties.modeSteps[mode]!!
            .dropWhile { it != currentStep }
            .drop(1)
            .firstOrNull()

    private fun hasAlreadyResolvedStep(state: RelationsGoldenRecordTaskDb.ProcessingState, step: TaskStep): Boolean {
        if (state.step == step) return state.stepState != RelationsGoldenRecordTaskDb.StepState.Reserved && state.stepState != RelationsGoldenRecordTaskDb.StepState.Queued
        return isStepBefore(step, state.step, state.mode)
    }

    private fun isStepBefore(stepBefore: TaskStep, stepAfter: TaskStep, mode: TaskMode): Boolean {
        val modeSteps = stateMachineConfigProperties.modeSteps[mode]!!
        return modeSteps.contains(stepBefore) && modeSteps.indexOf(stepBefore) <= modeSteps.indexOf(stepAfter)
    }

    private fun isResolvableForStep(state: RelationsGoldenRecordTaskDb.ProcessingState, step: TaskStep): Boolean =
        state.resultState == RelationsGoldenRecordTaskDb.ResultState.Pending
                && state.stepState == RelationsGoldenRecordTaskDb.StepState.Reserved
                && state.step == step

    private fun Collection<RelationsGoldenRecordTaskDb>.toLogIdentifiers() =
        map { it.uuid.toString() }.joinIdentifiersForLog()
}
