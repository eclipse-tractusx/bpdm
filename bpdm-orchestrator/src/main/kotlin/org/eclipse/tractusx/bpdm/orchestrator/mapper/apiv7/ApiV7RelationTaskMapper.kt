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

package org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7

import org.eclipse.tractusx.bpdm.common.exception.BpdmUpsertLimitException
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.BusinessPartnerRelationsV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationValidityPeriodV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskClientRelationsStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskProcessingRelationsStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStateV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepReservationEntryV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepReservationV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.FinishedTaskEventsV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.ResultStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.StepStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Response
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmInvalidBusinessPartnerException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordIdNotValid
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmTaskNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toV7
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskProcessingStateRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskReservationRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.FinishedTaskEventRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ResultState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.StepState
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskCreateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskReserveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskResolveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskResultStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationType
import org.springframework.data.domain.Page
import org.springframework.stereotype.Component
import java.util.UUID

private const val SOURCE_OR_TARGET_BPN_BLANK_MESSAGE = "Business partner source and target BPNs must not be blank"

/**
 * Translates relation task Output models and rejections into the v7 API.
 */
@Component
class ApiV7RelationTaskMapper {

    /**
     * Translates the relation task into the client state the v7 API answers with.
     */
    fun toClientState(task: RelationTaskRecord): TaskClientRelationsStateV7Dto =
        TaskClientRelationsStateV7Dto(
            taskId = task.taskId.toString(),
            recordId = task.privateRecordId.toString(),
            businessPartnerRelationsResult = toBusinessPartnerRelations(task.businessPartnerRelations),
            processingState = toProcessingState(task.processingState)
        )

    /**
     * Translates the relation task reservation into the response the v7 API answers with.
     */
    fun toReservationResponse(reservation: RelationTaskReservationRecord): TaskRelationsStepReservationV7Response =
        TaskRelationsStepReservationV7Response(
            reservedTasks = reservation.tasks.map { task ->
                TaskRelationsStepReservationEntryV7Dto(
                    taskId = task.taskId.toString(),
                    recordId = task.publicRecordId.toString(),
                    businessPartnerRelations = toBusinessPartnerRelations(task.businessPartnerRelations)
                )
            },
            timeout = reservation.timeout
        )

    /**
     * Translates the rejection of a relation task reservation into the exception the v7 API answers with.
     */
    fun toReserveException(errors: List<RelationTaskReserveError>): RuntimeException =
        when (val error = errors.first()) {
            is RelationTaskReserveError.UpsertLimitExceeded -> BpdmUpsertLimitException(error.amount, error.limit)
        }

    /**
     * Translates the rejection of a batch of relation task step results into the exception the v7 API answers with.
     */
    fun toResolveException(errors: List<RelationTaskResolveError>): RuntimeException =
        when (val error = errors.minBy(::toPrecedence)) {
            is RelationTaskResolveError.UpsertLimitExceeded ->
                BpdmUpsertLimitException(error.amount, error.limit)

            is RelationTaskResolveError.SourceOrTargetBpnBlank ->
                BpdmInvalidBusinessPartnerException(SOURCE_OR_TARGET_BPN_BLANK_MESSAGE)

            is RelationTaskResolveError.TaskNotFound ->
                BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the relation tasks found by a state search into the response the v7 API answers with.
     */
    fun toStateSearchResponse(tasks: List<RelationTaskRecord>): TaskRelationsStateV7Response =
        TaskRelationsStateV7Response(tasks = tasks.map(::toClientState))

    /**
     * Translates the rejection of a relation task state search into the exception the v7 API answers with.
     */
    fun toStateSearchException(errors: List<RelationTaskStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is RelationTaskStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the result states found by a relation task result state search into the response the v7 API answers
     * with.
     */
    fun toResultStateSearchResponse(resultStates: List<ResultState?>): TaskResultStateSearchV7Response =
        TaskResultStateSearchV7Response(resultStates.map { it?.let(::toResultState) })

    /**
     * Translates the rejection of a relation task result state search into the exception the v7 API answers with.
     */
    fun toResultStateSearchException(errors: List<RelationTaskResultStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is RelationTaskResultStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the page of finished relation task events into the response the v7 API answers with.
     */
    fun toFinishedTaskEventsResponse(events: Page<FinishedTaskEventRecord>): FinishedTaskEventsV7Response =
        FinishedTaskEventsV7Response(
            totalElements = events.totalElements,
            totalPages = events.totalPages,
            page = events.number,
            contentSize = events.content.size,
            content = events.content.map { event ->
                FinishedTaskEventsV7Response.Event(
                    timestamp = event.timestamp,
                    resultState = toResultState(event.resultState),
                    taskId = event.taskId.toString()
                )
            }
        )

    /**
     * Translates the rejection of a relation task creation into the exception the v7 API answers with.
     */
    fun toCreateException(errors: List<RelationTaskCreateError>): RuntimeException =
        when (val error = errors.minBy(::toPrecedence)) {
            is RelationTaskCreateError.UpsertLimitExceeded ->
                BpdmUpsertLimitException(error.amount, error.limit)

            is RelationTaskCreateError.RecordIdInvalid ->
                BpdmRecordIdNotValid(error.recordId)

            is RelationTaskCreateError.RecordNotFound ->
                BpdmRecordNotFoundException(
                    errors.filterIsInstance<RelationTaskCreateError.RecordNotFound>().map { UUID.fromString(it.recordId) }
                )
        }

    private fun toPrecedence(error: RelationTaskResolveError): Int =
        when (error) {
            is RelationTaskResolveError.UpsertLimitExceeded -> 0
            is RelationTaskResolveError.SourceOrTargetBpnBlank -> 1
            is RelationTaskResolveError.TaskNotFound -> 2
        }

    private fun toPrecedence(error: RelationTaskCreateError): Int =
        when (error) {
            is RelationTaskCreateError.UpsertLimitExceeded -> 0
            is RelationTaskCreateError.RecordIdInvalid -> 1
            is RelationTaskCreateError.RecordNotFound -> 2
        }

    private fun toBusinessPartnerRelations(businessPartnerRelations: BusinessPartnerRelationsRaw) =
        with(businessPartnerRelations) {
            BusinessPartnerRelationsV7Dto(
                relationType = toRelationType(relationType),
                businessPartnerSourceBpn = businessPartnerSourceBpn,
                businessPartnerTargetBpn = businessPartnerTargetBpn,
                validityPeriods = validityPeriods.map { RelationValidityPeriodV7Dto(validFrom = it.validFrom, validTo = it.validTo) },
                reasonCode = reasonCode
            )
        }

    private fun toRelationType(relationType: RelationType) =
        when (relationType) {
            RelationType.IsAlternativeHeadquarterFor -> RelationTypeV7.IsAlternativeHeadquarterFor
            RelationType.IsManagedBy -> RelationTypeV7.IsManagedBy
            RelationType.IsOwnedBy -> RelationTypeV7.IsOwnedBy
            RelationType.IsReplacedBy -> RelationTypeV7.IsReplacedBy
        }

    private fun toProcessingState(processingState: RelationTaskProcessingStateRecord) =
        with(processingState) {
            TaskProcessingRelationsStateV7Dto(
                resultState = toResultState(resultState),
                step = step.toV7(),
                stepState = toStepState(stepState),
                errors = errors.map { TaskRelationsErrorV7Dto(type = it.type.toV7(), description = it.description) },
                createdAt = createdAt,
                modifiedAt = modifiedAt,
                timeout = timeout
            )
        }

    private fun toResultState(resultState: ResultState) =
        when (resultState) {
            ResultState.Pending -> ResultStateV7.Pending
            ResultState.Success -> ResultStateV7.Success
            ResultState.Error -> ResultStateV7.Error
            ResultState.Aborted -> ResultStateV7.Error
        }

    private fun toStepState(stepState: StepState) =
        when (stepState) {
            StepState.Queued -> StepStateV7.Queued
            StepState.Reserved -> StepStateV7.Reserved
            StepState.Success -> StepStateV7.Success
            StepState.Error -> StepStateV7.Error
            StepState.Aborted -> StepStateV7.Error
        }
}
