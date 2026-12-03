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
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResultStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskResultStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7InboundMapper
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7TaskMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskCreateResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskReserveResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResolveResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskCreateApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskReserveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskResolveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.OrchestratorGoldenRecordTaskV7Api
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskCreateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskCreateV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStateV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepResultV7Request
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class GoldenRecordTaskController(
    val goldenRecordTaskCreateApplicationService: GoldenRecordTaskCreateApplicationService,
    val apiV7InboundMapper: ApiV7InboundMapper,
    val apiV7TaskMapper: ApiV7TaskMapper,
    val goldenRecordTaskReserveApplicationService: GoldenRecordTaskReserveApplicationService,
    val goldenRecordTaskResolveApplicationService: GoldenRecordTaskResolveApplicationService,
    val goldenRecordTaskStateSearchApplicationService: GoldenRecordTaskStateSearchApplicationService,
    val goldenRecordTaskResultStateSearchApplicationService: GoldenRecordTaskResultStateSearchApplicationService
):OrchestratorGoldenRecordTaskV7Api {

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.CREATE_TASK})")
    override fun createTasks(createRequest: TaskCreateV7Request): TaskCreateV7Response =
        when (val result = goldenRecordTaskCreateApplicationService.create(apiV7InboundMapper.toTaskCreateRaw(createRequest))) {
            is GoldenRecordTaskCreateResult.Created -> TaskCreateV7Response(createdTasks = result.tasks.map(apiV7TaskMapper::toClientState))
            is GoldenRecordTaskCreateResult.Rejected -> throw apiV7TaskMapper.toCreateException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasReservationAuthority(authentication, #reservationRequest.step)")
    override fun reserveTasksForStep(reservationRequest: TaskStepReservationV7Request): TaskStepReservationV7Response =
        when (val result = goldenRecordTaskReserveApplicationService.reserve(apiV7InboundMapper.toTaskReserveRaw(reservationRequest))) {
            is GoldenRecordTaskReserveResult.Reserved -> apiV7TaskMapper.toReservationResponse(result.reservation)
            is GoldenRecordTaskReserveResult.Rejected -> throw apiV7TaskMapper.toReserveException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasResultAuthority(authentication, #resultRequest.step)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    override fun resolveStepResults(resultRequest: TaskStepResultV7Request) {
        val result = goldenRecordTaskResolveApplicationService.resolve(apiV7InboundMapper.toTaskResolveRaw(resultRequest))
        if (result is GoldenRecordTaskResolveResult.Rejected) throw apiV7TaskMapper.toResolveException(result.errors)
    }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskStates(stateRequest: TaskStateV7Request): TaskStateV7Response =
        when (val result = goldenRecordTaskStateSearchApplicationService.search(apiV7InboundMapper.toTaskStateSearchRaw(stateRequest))) {
            is GoldenRecordTaskStateSearchResult.Found -> TaskStateV7Response(tasks = result.tasks.map(apiV7TaskMapper::toClientState))
            is GoldenRecordTaskStateSearchResult.Rejected -> throw apiV7TaskMapper.toStateSearchException(result.errors)
        }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskResultStates(stateRequest: TaskResultStateSearchV7Request): TaskResultStateSearchV7Response =
        when (val result = goldenRecordTaskResultStateSearchApplicationService.search(apiV7InboundMapper.toTaskResultStateSearchRaw(stateRequest))) {
            is GoldenRecordTaskResultStateSearchResult.Found -> apiV7TaskMapper.toResultStateSearchResponse(result.resultStates)
            is GoldenRecordTaskResultStateSearchResult.Rejected -> throw apiV7TaskMapper.toResultStateSearchException(result.errors)
        }

}
