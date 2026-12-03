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

package org.eclipse.tractusx.bpdm.orchestrator.service.application

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.mapper.DbToOutputMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskReserveResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskReserveRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.RelationTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.RelationTaskReserveParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Reserves queued relation tasks for the service processing a step.
 */
@Service
class RelationTaskReserveApplicationService(
    private val relationTaskReserveParser: RelationTaskReserveParser,
    private val relationTaskOperationService: RelationTaskOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Reserves up to the requested amount of relation tasks queued for the step and returns them with the time by which
     * they must be resolved, or the reason the request is rejected.
     */
    @Transactional
    fun reserve(request: RelationTaskReserveRaw): RelationTaskReserveResult =
        when (val parseResult = relationTaskReserveParser.parse(request)) {
            is ParseResult.Failure -> RelationTaskReserveResult.Rejected(parseResult.errors)
            is ParseResult.Success -> {
                val reservedTasks = relationTaskOperationService.reserve(parseResult.parsed)
                RelationTaskReserveResult.Reserved(dbToOutputMapper.toRelationReservationRecord(reservedTasks, earliestPendingTimeout(reservedTasks)))
            }
        }

    private fun earliestPendingTimeout(reservedTasks: List<RelationsGoldenRecordTaskDb>): Instant =
        reservedTasks.mapNotNull { it.processingState.pendingTimeout?.instant }.minOrNull() ?: Instant.now()
}
