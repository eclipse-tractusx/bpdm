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

package org.eclipse.tractusx.bpdm.orchestrator.controller

import org.eclipse.tractusx.bpdm.orchestrator.config.PermissionConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7InboundMapper
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7RelationTaskMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskCreateResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.RelationTaskCreateApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.RelationTaskReserveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskReserveResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskResolveResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.RelationTaskResolveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.RelationTaskStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskResultStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.RelationTaskResultStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.OrchestratorRelationsGoldenRecordTaskV7Api
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskCreateRelationsV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskCreateRelationsV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStateV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepReservationV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepResultV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Request
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class RelationsGoldenRecordTaskController(
    val relationTaskCreateApplicationService: RelationTaskCreateApplicationService,
    val relationTaskReserveApplicationService: RelationTaskReserveApplicationService,
    val apiV7InboundMapper: ApiV7InboundMapper,
    val apiV7RelationTaskMapper: ApiV7RelationTaskMapper,
    val relationTaskResolveApplicationService: RelationTaskResolveApplicationService,
    val relationTaskStateSearchApplicationService: RelationTaskStateSearchApplicationService,
    val relationTaskResultStateSearchApplicationService: RelationTaskResultStateSearchApplicationService
) : OrchestratorRelationsGoldenRecordTaskV7Api{

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.CREATE_TASK})")
    override fun createTasks(createRequest: TaskCreateRelationsV7Request): TaskCreateRelationsV7Response =
        when (val result = relationTaskCreateApplicationService.create(apiV7InboundMapper.toRelationTaskCreateRaw(createRequest))) {
            is RelationTaskCreateResult.Created -> TaskCreateRelationsV7Response(createdTasks = result.tasks.map(apiV7RelationTaskMapper::toClientState))
            is RelationTaskCreateResult.Rejected -> throw apiV7RelationTaskMapper.toCreateException(result.errors)
        }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskStates(stateRequest: TaskStateV7Request): TaskRelationsStateV7Response =
        when (val result = relationTaskStateSearchApplicationService.search(apiV7InboundMapper.toRelationTaskStateSearchRaw(stateRequest))) {
            is RelationTaskStateSearchResult.Found -> apiV7RelationTaskMapper.toStateSearchResponse(result.tasks)
            is RelationTaskStateSearchResult.Rejected -> throw apiV7RelationTaskMapper.toStateSearchException(result.errors)
        }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskResultStates(stateRequest: TaskResultStateSearchV7Request): TaskResultStateSearchV7Response =
        when (val result = relationTaskResultStateSearchApplicationService.search(apiV7InboundMapper.toRelationTaskResultStateSearchRaw(stateRequest))) {
            is RelationTaskResultStateSearchResult.Found -> apiV7RelationTaskMapper.toResultStateSearchResponse(result.resultStates)
            is RelationTaskResultStateSearchResult.Rejected -> throw apiV7RelationTaskMapper.toResultStateSearchException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasReservationAuthority(authentication, #reservationRequest.step)")
    override fun reserveTasksForStep(reservationRequest: TaskStepReservationV7Request): TaskRelationsStepReservationV7Response =
        when (val result = relationTaskReserveApplicationService.reserve(apiV7InboundMapper.toRelationTaskReserveRaw(reservationRequest))) {
            is RelationTaskReserveResult.Reserved -> apiV7RelationTaskMapper.toReservationResponse(result.reservation)
            is RelationTaskReserveResult.Rejected -> throw apiV7RelationTaskMapper.toReserveException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasResultAuthority(authentication, #resultRequest.step)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    override fun resolveStepResults(resultRequest: TaskRelationsStepResultV7Request) {
        when (val result = relationTaskResolveApplicationService.resolve(apiV7InboundMapper.toRelationTaskResolveRaw(resultRequest))) {
            is RelationTaskResolveResult.Resolved -> Unit
            is RelationTaskResolveResult.Rejected -> throw apiV7RelationTaskMapper.toResolveException(result.errors)
        }
    }

}
