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

package org.eclipse.tractusx.bpdm.orchestrator.service

import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.common.util.joinIdentifiersForLog
import org.eclipse.tractusx.bpdm.orchestrator.config.TaskConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.RelationTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toTaskStep
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmTaskNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.repository.RelationsGoldenRecordTaskRepository
import org.eclipse.tractusx.bpdm.orchestrator.repository.fetchRelationsData
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.ResultStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.StepStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStateV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepReservationEntryV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepReservationV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Request
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class RelationsGoldenRecordTaskService(
    private val relationTaskOperationService: RelationTaskOperationService,
    private val taskConfigProperties: TaskConfigProperties,
    private val relationsResponseMapper: RelationsResponseMapper,
    private val relationsTaskRepository: RelationsGoldenRecordTaskRepository
) {

    private val logger = KotlinLogging.logger { }

    fun searchTaskStates(stateRequest: TaskStateV7Request): TaskRelationsStateV7Response {
        logger.debug { "Search for the state of relations golden record task: executing searchTaskStates() with parameters $stateRequest" }
        val requestsByTaskId = stateRequest.entries.associateBy { it.taskId }

        return stateRequest.entries.map { toUUID(it.taskId) }
            .let { uuids -> relationsTaskRepository.findByUuidIn(uuids.toSet()) }
            .also { tasks -> relationsTaskRepository.fetchRelationsData(tasks) }
            .filter { task -> requestsByTaskId[task.uuid.toString()]?.recordId == task.gateRecord.privateId.toString() }
            .map { task -> relationsResponseMapper.toClientState(task, calculateTaskRetentionTimeout(task)) }
            .let { TaskRelationsStateV7Response(tasks = it) }
    }

    fun searchTaskResultStates(stateRequest: TaskResultStateSearchV7Request): TaskResultStateSearchV7Response{
        logger.debug { "Search for ${stateRequest.taskIds.size} task result states" }

        val uuidsToSearch = stateRequest.taskIds.map { toUUID(it) }.toSet()
        val tasksByUuid  = relationsTaskRepository.findByUuidIn(uuidsToSearch).associateBy { it.uuid }

        return TaskResultStateSearchV7Response(uuidsToSearch
            .map { tasksByUuid[it]?.processingState?.resultState }
            .map { it?.let { relationsResponseMapper.toResultState(it) }
            })
    }

    @Transactional
    fun reserveTasksForStep(reservationRequest: TaskStepReservationV7Request): TaskRelationsStepReservationV7Response {
        logger.debug { "Reservation of next relations golden record tasks: executing reserveTasksForStep() with parameters $reservationRequest" }
        val now = Instant.now()

        val foundTasks = relationsTaskRepository.findByStepAndStepState(reservationRequest.step.toTaskStep(),RelationsGoldenRecordTaskDb.StepState.Queued, Pageable.ofSize(reservationRequest.amount))
            .content.toSet()
            .also { relationsTaskRepository.fetchRelationsData(it) }
        val reservedTasks = foundTasks.map { relationTaskOperationService.reserve(it) }
        val pendingTimeout = reservedTasks.minOfOrNull { calculateTaskPendingTimeout(it) } ?: now

        logger.debug { "Reserved ${reservedTasks.size} relation golden record tasks for step ${reservationRequest.step}: ${reservedTasks.toLogIdentifiers()}" }

        return reservedTasks
            .map { task ->
                TaskRelationsStepReservationEntryV7Dto(
                    task.uuid.toString(),
                    task.gateRecord.publicId.toString(),
                    relationsResponseMapper.toBusinessPartnerRelationsResult(task.businessPartnerRelations)
                )
            }
            .let { reservations -> TaskRelationsStepReservationV7Response(reservations, pendingTimeout) }
    }

    private fun toUUID(uuidString: String) =
        try {
            UUID.fromString(uuidString)
        } catch (e: IllegalArgumentException) {
            throw BpdmTaskNotFoundException(uuidString)
        }

    private fun calculateTaskRetentionTimeout(task: RelationsGoldenRecordTaskDb) =
        task.createdAt.instant.plus(taskConfigProperties.taskRetentionTimeout)

    private fun calculateTaskPendingTimeout(task: RelationsGoldenRecordTaskDb) =
        task.createdAt.instant.plus(taskConfigProperties.taskPendingTimeout)

}

private fun Collection<RelationsGoldenRecordTaskDb>.toLogIdentifiers() =
    map { it.uuid.toString() }.joinIdentifiersForLog()