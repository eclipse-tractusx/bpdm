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

import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.common.service.toPageRequest
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.OrchestratorSharingMemberRecordV7Api
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordQueryV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordUpdateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.config.PermissionConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7InboundMapper
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7SharingMemberRecordMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.sharingmemberrecord.SharingMemberRecordUpdateResult
import org.eclipse.tractusx.bpdm.orchestrator.service.application.SharingMemberRecordSearchApplicationService
import org.eclipse.tractusx.bpdm.orchestrator.service.application.SharingMemberRecordUpdateApplicationService
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController

@RestController
class SharingMemberRecordController(
    private val sharingMemberRecordUpdateApplicationService: SharingMemberRecordUpdateApplicationService,
    private val sharingMemberRecordSearchApplicationService: SharingMemberRecordSearchApplicationService,
    private val apiV7InboundMapper: ApiV7InboundMapper,
    private val apiV7SharingMemberRecordMapper: ApiV7SharingMemberRecordMapper
): OrchestratorSharingMemberRecordV7Api{

    @PreAuthorize("hasAuthority(${PermissionConfigProperties.CREATE_TASK})")
    override fun update(request: SharingMemberRecordUpdateV7Request): SharingMemberRecordV7Dto =
        when (val result = sharingMemberRecordUpdateApplicationService.update(apiV7InboundMapper.toSharingMemberRecordUpdateRaw(request))) {
            is SharingMemberRecordUpdateResult.Updated -> apiV7SharingMemberRecordMapper.toUpdateResponse(result.record)
            is SharingMemberRecordUpdateResult.Rejected -> throw apiV7SharingMemberRecordMapper.toUpdateException(result.errors)
        }

    @PreAuthorize("@stepSecurityService.assertHasReservationAuthority(authentication, T(org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepV7).PoolSync)")
    override fun queryRecords(
        request: SharingMemberRecordQueryV7Request,
        paginationRequest: PaginationRequest
    ): PageDto<SharingMemberRecordV7Dto> =
        apiV7SharingMemberRecordMapper.toSearchResponse(
            sharingMemberRecordSearchApplicationService.search(request.timestampAfter, paginationRequest.toPageRequest())
        )
}
