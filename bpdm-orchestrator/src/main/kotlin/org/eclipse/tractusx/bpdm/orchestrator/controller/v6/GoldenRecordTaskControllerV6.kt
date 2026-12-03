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

package org.eclipse.tractusx.bpdm.orchestrator.controller.v6

import org.eclipse.tractusx.bpdm.orchestrator.config.PermissionConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.ApiV6InboundMapper
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.ApiV6TaskMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskCreateResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskReserveResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResolveResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskCreateApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskReserveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskResolveApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResultStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.GoldenRecordTaskResultStateSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.OrchestratorGoldenRecordTaskV6Api
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskCreateV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskCreateV6Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskResultStateSearchV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskResultStateSearchV6Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStateV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStateV6Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationV6Response
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepResultV6Request
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController("GoldenRecordTaskControllerLegacy")
class GoldenRecordTaskControllerV6(
    val goldenRecordTaskCreateApplicationService: GoldenRecordTaskCreateApplicationService,
    val goldenRecordTaskReserveApplicationService: GoldenRecordTaskReserveApplicationService,
    val goldenRecordTaskResolveApplicationService: GoldenRecordTaskResolveApplicationService,
    val goldenRecordTaskStateSearchApplicationService: GoldenRecordTaskStateSearchApplicationService,
    val goldenRecordTaskResultStateSearchApplicationService: GoldenRecordTaskResultStateSearchApplicationService,
    val apiV6InboundMapper: ApiV6InboundMapper,
    val apiV6TaskMapper: ApiV6TaskMapper
): OrchestratorGoldenRecordTaskV6Api {

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.CREATE_TASK})")
    override fun createTasks(createRequest: TaskCreateV6Request): TaskCreateV6Response =
        when (val result = goldenRecordTaskCreateApplicationService.create(apiV6InboundMapper.toTaskCreateRaw(createRequest))) {
            is GoldenRecordTaskCreateResult.Created -> TaskCreateV6Response(createdTasks = result.tasks.map(apiV6TaskMapper::toClientState))
            is GoldenRecordTaskCreateResult.Rejected -> throw apiV6TaskMapper.toCreateException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasReservationAuthority(authentication, #reservationRequest.step)")
    override fun reserveTasksForStep(reservationRequest: TaskStepReservationV6Request): TaskStepReservationV6Response =
        when (val result = goldenRecordTaskReserveApplicationService.reserve(apiV6InboundMapper.toTaskReserveRaw(reservationRequest))) {
            is GoldenRecordTaskReserveResult.Reserved -> apiV6TaskMapper.toReservationResponse(result.reservation)
            is GoldenRecordTaskReserveResult.Rejected -> throw apiV6TaskMapper.toReserveException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasResultAuthority(authentication, #resultRequest.step)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    override fun resolveStepResults(resultRequest: TaskStepResultV6Request) {
        val result = goldenRecordTaskResolveApplicationService.resolve(apiV6InboundMapper.toTaskResolveRaw(resultRequest))
        if (result is GoldenRecordTaskResolveResult.Rejected) throw apiV6TaskMapper.toResolveException(result.errors)
    }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskStates(stateRequest: TaskStateV6Request): TaskStateV6Response =
        when (val result = goldenRecordTaskStateSearchApplicationService.search(apiV6InboundMapper.toTaskStateSearchRaw(stateRequest))) {
            is GoldenRecordTaskStateSearchResult.Found -> TaskStateV6Response(tasks = result.tasks.map(apiV6TaskMapper::toClientState))
            is GoldenRecordTaskStateSearchResult.Rejected -> throw apiV6TaskMapper.toStateSearchException(result.errors)
        }

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.VIEW_TASK})")
    override fun searchTaskResultStates(stateRequest: TaskResultStateSearchV6Request): TaskResultStateSearchV6Response =
        when (val result = goldenRecordTaskResultStateSearchApplicationService.search(apiV6InboundMapper.toTaskResultStateSearchRaw(stateRequest))) {
            is GoldenRecordTaskResultStateSearchResult.Found -> apiV6TaskMapper.toResultStateSearchResponse(result.resultStates)
            is GoldenRecordTaskResultStateSearchResult.Rejected -> throw apiV6TaskMapper.toResultStateSearchException(result.errors)
        }
}
