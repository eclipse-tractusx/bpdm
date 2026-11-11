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
import org.eclipse.tractusx.bpdm.common.util.joinIdentifiersForLog
import org.eclipse.tractusx.bpdm.common.model.DbTimestamp
import org.eclipse.tractusx.bpdm.common.model.toTimestamp
import org.eclipse.tractusx.bpdm.common.util.replace
import org.eclipse.tractusx.bpdm.orchestrator.config.StateMachineConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.config.TaskConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.entity.GoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.TaskErrorDb
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmIllegalStateException
import org.eclipse.tractusx.bpdm.orchestrator.mapper.RawToDbMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskCreateBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskReserveParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskResolveBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskResultStateSearchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskStateSearchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskStepResultParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskMode
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep
import org.eclipse.tractusx.bpdm.orchestrator.repository.GoldenRecordTaskRepository
import org.eclipse.tractusx.bpdm.orchestrator.repository.fetchBusinessPartnerData
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.Instant

/**
 * Writes golden record tasks and moves them through the steps their mode defines.
 */
@Service
class GoldenRecordTaskOperationService(
    private val taskConfigProperties: TaskConfigProperties,
    private val taskRepository: GoldenRecordTaskRepository,
    private val rawToDbMapper: RawToDbMapper,
    private val stateMachineConfigProperties: StateMachineConfigProperties,
    private val sharingMemberRecordOperationService: SharingMemberRecordOperationService
) {

    private val logger = KotlinLogging.logger { }

    private val finishedResultStates = setOf(GoldenRecordTaskDb.ResultState.Success, GoldenRecordTaskDb.ResultState.Error)

    /**
     * Persists a task per entry of the batch, queued for the first step of the batch's mode, after aborting the pending
     * tasks of the same records; an entry naming no record gets a new one.
     */
    fun create(batch: GoldenRecordTaskCreateBatchParsed): List<GoldenRecordTaskDb> {
        val gateRecords = batch.entries.map { it.existingGateRecord ?: sharingMemberRecordOperationService.create(isGoldenRecordCounted = null) }
        abortOutdatedTasks(gateRecords.toSet())

        val createdTasks = batch.entries.zip(gateRecords)
            .map { (entry, gateRecord) -> createTask(batch.mode, entry.businessPartner, gateRecord) }

        if (createdTasks.isNotEmpty())
            logger.info { "Created ${createdTasks.size} golden record tasks in mode ${batch.mode}: ${createdTasks.toLogIdentifiers()}" }

        return createdTasks
    }

    private fun abortOutdatedTasks(records: Set<SharingMemberRecordDb>) {
        val abortedTasks = taskRepository.findTasksByGateRecordInAndProcessingStateResultState(records, GoldenRecordTaskDb.ResultState.Pending)
            .map { task -> abort(task) }

        if (abortedTasks.isNotEmpty())
            logger.info { "Aborted ${abortedTasks.size} outdated golden record tasks: ${abortedTasks.toLogIdentifiers()}" }
    }

    private fun createTask(mode: TaskMode, businessPartner: BusinessPartnerRaw, record: SharingMemberRecordDb): GoldenRecordTaskDb {
        logger.debug { "Creating golden record task in mode $mode for business partner $businessPartner" }

        val initProcessingState = GoldenRecordTaskDb.ProcessingState(
            mode = mode,
            resultState = GoldenRecordTaskDb.ResultState.Pending,
            step = getInitialStep(mode),
            errors = mutableListOf(),
            stepState = GoldenRecordTaskDb.StepState.Queued,
            pendingTimeout = Instant.now().plus(taskConfigProperties.taskPendingTimeout).toTimestamp(),
            retentionTimeout = null
        )

        val initialTask = DbTimestamp.now().let { nowTime ->
            GoldenRecordTaskDb(
                gateRecord = record,
                processingState = initProcessingState,
                businessPartner = rawToDbMapper.toBusinessPartner(businessPartner),
                createdAt = nowTime,
                updatedAt = nowTime
            )
        }

        return taskRepository.save(initialTask)
    }

    /**
     * Returns the end of the task's retention period counted from its creation.
     */
    fun retentionEndFromCreation(task: GoldenRecordTaskDb): Instant =
        task.createdAt.instant.plus(taskConfigProperties.taskRetentionTimeout)

    /**
     * Reserves up to the requested amount of tasks queued for the requested step.
     */
    fun reserve(request: GoldenRecordTaskReserveParsed): List<GoldenRecordTaskDb> {
        val queuedTasks = taskRepository.findByStepAndStepState(request.step, GoldenRecordTaskDb.StepState.Queued, Pageable.ofSize(request.amount))
            .content.toSet()
            .also { taskRepository.fetchBusinessPartnerData(it) }
        val reservedTasks = queuedTasks.map { reserve(it) }

        if (reservedTasks.isNotEmpty())
            logger.debug { "Reserved ${reservedTasks.size} golden record tasks for step ${request.step}: ${reservedTasks.toLogIdentifiers()}" }

        return reservedTasks
    }

    /**
     * Returns the requested tasks that belong to the record they are requested with, omitting unknown tasks.
     */
    fun searchStates(criteria: GoldenRecordTaskStateSearchParsed): List<GoldenRecordTaskDb> {
        logger.debug { "Search for the states of ${criteria.entries.size} golden record tasks" }
        val recordIdsByTaskId = criteria.entries.associate { it.taskId to it.recordId }

        return taskRepository.findByUuidIn(recordIdsByTaskId.keys)
            .also { taskRepository.fetchBusinessPartnerData(it) }
            .filter { task -> recordIdsByTaskId[task.uuid] == task.gateRecord.privateId.toString() }
    }

    /**
     * Returns the task for each requested task id in request order, null where no such task exists.
     */
    fun searchResultStates(criteria: GoldenRecordTaskResultStateSearchParsed): List<GoldenRecordTaskDb?> {
        logger.debug { "Search for the result states of ${criteria.taskIds.size} golden record tasks" }
        val tasksByUuid = taskRepository.findByUuidIn(criteria.taskIds.toSet()).associateBy { it.uuid }

        return criteria.taskIds.map { tasksByUuid[it] }
    }

    /**
     * Returns the requested page of tasks that finished successfully or with an error after the given time, in the
     * order they finished.
     */
    fun searchFinished(finishedAfter: Instant, pageable: Pageable): Page<GoldenRecordTaskDb> {
        logger.debug { "Search for golden record tasks finished after $finishedAfter, page ${pageable.pageNumber} of size ${pageable.pageSize}" }
        val pageInFinishingOrder = PageRequest.of(pageable.pageNumber, pageable.pageSize, Sort.Direction.ASC, "updatedAt")

        return taskRepository.findByProcessingStateResultStateInAndUpdatedAtAfter(finishedResultStates, finishedAfter.toTimestamp(), pageInFinishingOrder)
    }

    /**
     * Reserves the queued task for its current step.
     */
    fun reserve(task: GoldenRecordTaskDb): GoldenRecordTaskDb {
        val state = task.processingState

        if (state.resultState != GoldenRecordTaskDb.ResultState.Pending || state.stepState != GoldenRecordTaskDb.StepState.Queued) {
            throw BpdmIllegalStateException(task.uuid, state)
        }

        task.processingState.stepState = GoldenRecordTaskDb.StepState.Reserved
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Resolves the batch's step for every task in it, ignoring the results for steps that are already resolved.
     */
    fun resolve(batch: GoldenRecordTaskResolveBatchParsed): List<GoldenRecordTaskDb> {
        val resolvedTasks = batch.entries.mapNotNull { entry ->
            when (entry) {
                is GoldenRecordTaskStepResultParsed.Succeeded -> resolveToSuccess(entry.task, batch.step, entry.businessPartner)
                is GoldenRecordTaskStepResultParsed.Failed -> resolveToError(entry.task, batch.step, entry.errors)
            }
        }

        logResolvedTasks(resolvedTasks, batch.step)

        return resolvedTasks
    }

    private fun logResolvedTasks(resolvedTasks: List<GoldenRecordTaskDb>, step: TaskStep) {
        val tasksByResultState = resolvedTasks.groupBy { it.processingState.resultState }

        tasksByResultState[GoldenRecordTaskDb.ResultState.Pending]
            ?.groupBy { it.processingState.step }
            ?.forEach { (nextStep, tasks) ->
                logger.info { "Advanced ${tasks.size} golden record tasks from step $step to step $nextStep: ${tasks.toLogIdentifiers()}" }
            }
        tasksByResultState[GoldenRecordTaskDb.ResultState.Success]
            ?.let { tasks -> logger.info { "Completed ${tasks.size} golden record tasks after step $step: ${tasks.toLogIdentifiers()}" } }
        tasksByResultState[GoldenRecordTaskDb.ResultState.Error]
            ?.let { tasks -> logger.info { "Failed ${tasks.size} golden record tasks in step $step: ${tasks.toLogIdentifiers()}" } }
    }

    /**
     * Resolves the given step of the task as successful, moving the task to its next step or to overall success, and
     * answers with null where the step was already resolved and the result is therefore ignored.
     */
    fun resolveToSuccess(task: GoldenRecordTaskDb, step: TaskStep, resultBusinessPartner: BusinessPartnerRaw): GoldenRecordTaskDb? {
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

        task.updateBusinessPartner(rawToDbMapper.toBusinessPartner(resultBusinessPartner))
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Resolves the given step of the task as failed and answers with null where the step was already resolved and the
     * errors are therefore ignored.
     */
    fun resolveToError(task: GoldenRecordTaskDb, step: TaskStep, errors: List<TaskErrorRaw>): GoldenRecordTaskDb? {
        val state = task.processingState

        if (!isResolvableForStep(state, step)) {
            return ignoreAlreadyResolvedStep(task, step)
        }

        task.processingState.toError(errors.map { rawToDbMapper.toTaskError(it) })
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Returns the first page of tasks whose pending timeout has passed.
     */
    fun findPendingTimeoutPassed(pageSize: Int): Page<GoldenRecordTaskDb> =
        taskRepository.findByProcessingStatePendingTimeoutBefore(DbTimestamp.now(), PageRequest.of(0, pageSize))

    /**
     * Fails each of the pending tasks because its pending timeout has passed, leaving out the tasks that cannot be failed.
     */
    fun timeOut(tasks: Collection<GoldenRecordTaskDb>): List<GoldenRecordTaskDb> {
        val timedOutTasks = tasks.mapNotNull { task -> processTimeoutOrNull(task) { timeOut(it) } }

        if (timedOutTasks.isNotEmpty())
            logger.info { "Timed out ${timedOutTasks.size} golden record tasks: ${timedOutTasks.toLogIdentifiers()}" }

        return timedOutTasks
    }

    /**
     * Returns the first page of tasks whose retention timeout has passed.
     */
    fun findRetentionTimeoutPassed(pageSize: Int): Page<GoldenRecordTaskDb> =
        taskRepository.findByProcessingStateRetentionTimeoutBefore(DbTimestamp.now(), PageRequest.of(0, pageSize))

    /**
     * Deletes the tasks because their retention timeout has passed, leaving out the tasks that cannot be deleted.
     */
    fun delete(tasks: Collection<GoldenRecordTaskDb>): List<GoldenRecordTaskDb> {
        val deletedTasks = tasks.mapNotNull { task -> processTimeoutOrNull(task) { taskRepository.delete(it); it } }

        if (deletedTasks.isNotEmpty())
            logger.info { "Deleted ${deletedTasks.size} golden record tasks after their retention timeout: ${deletedTasks.toLogIdentifiers()}" }

        return deletedTasks
    }

    private fun processTimeoutOrNull(task: GoldenRecordTaskDb, process: (GoldenRecordTaskDb) -> GoldenRecordTaskDb): GoldenRecordTaskDb? =
        try {
            process(task)
        } catch (err: RuntimeException) {
            logger.error(err) { "Error processing timeout for task ${task.uuid}" }
            null
        }

    private fun timeOut(task: GoldenRecordTaskDb): GoldenRecordTaskDb {
        val state = task.processingState

        if (state.resultState != GoldenRecordTaskDb.ResultState.Pending) {
            throw BpdmIllegalStateException(task.uuid, state)
        }

        task.processingState.toError(listOf(TaskErrorDb(TaskErrorType.Timeout, "Timeout reached")))
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    /**
     * Aborts the pending task.
     */
    fun abort(task: GoldenRecordTaskDb): GoldenRecordTaskDb {
        if (task.processingState.resultState != GoldenRecordTaskDb.ResultState.Pending)
            throw BpdmIllegalStateException(task.uuid, task.processingState)

        task.processingState.toAborted()
        task.updatedAt = DbTimestamp(Instant.now())

        return taskRepository.save(task)
    }

    private fun ignoreAlreadyResolvedStep(task: GoldenRecordTaskDb, step: TaskStep): GoldenRecordTaskDb? {
        if (!hasAlreadyResolvedStep(task.processingState, step))
            throw BpdmIllegalStateException(task.uuid, task.processingState)

        logger.debug { "Task ${task.uuid} has already been processed for step $step. Result is ignored" }
        return null
    }

    private fun GoldenRecordTaskDb.ProcessingState.toStep(nextStep: TaskStep) {
        step = nextStep
        stepState = GoldenRecordTaskDb.StepState.Queued
    }

    private fun GoldenRecordTaskDb.ProcessingState.toSuccess() {
        resultState = GoldenRecordTaskDb.ResultState.Success
        stepState = GoldenRecordTaskDb.StepState.Success
        pendingTimeout = null
        retentionTimeout = Instant.now().plus(taskConfigProperties.taskRetentionTimeout).toTimestamp()
    }

    private fun GoldenRecordTaskDb.ProcessingState.toError(newErrors: List<TaskErrorDb>) {
        resultState = GoldenRecordTaskDb.ResultState.Error
        stepState = GoldenRecordTaskDb.StepState.Error
        errors.replace(newErrors)
        pendingTimeout = null
        retentionTimeout = Instant.now().plus(taskConfigProperties.taskRetentionTimeout).toTimestamp()
    }

    private fun GoldenRecordTaskDb.ProcessingState.toAborted() {
        resultState = GoldenRecordTaskDb.ResultState.Aborted
        stepState = GoldenRecordTaskDb.StepState.Aborted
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

    private fun hasAlreadyResolvedStep(state: GoldenRecordTaskDb.ProcessingState, step: TaskStep): Boolean {
        if (state.step == step) return state.stepState != GoldenRecordTaskDb.StepState.Reserved && state.stepState != GoldenRecordTaskDb.StepState.Queued
        return isStepBefore(step, state.step, state.mode)
    }

    private fun isStepBefore(stepBefore: TaskStep, stepAfter: TaskStep, mode: TaskMode): Boolean {
        val modeSteps = stateMachineConfigProperties.modeSteps[mode]!!
        return modeSteps.contains(stepBefore) && modeSteps.indexOf(stepBefore) <= modeSteps.indexOf(stepAfter)
    }

    private fun isResolvableForStep(state: GoldenRecordTaskDb.ProcessingState, step: TaskStep): Boolean =
        state.resultState == GoldenRecordTaskDb.ResultState.Pending
                && state.stepState == GoldenRecordTaskDb.StepState.Reserved
                && state.step == step
}

private fun Collection<GoldenRecordTaskDb>.toLogIdentifiers() =
    map { it.uuid.toString() }.joinIdentifiersForLog()
