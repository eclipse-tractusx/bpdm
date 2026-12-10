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
import org.eclipse.tractusx.bpdm.orchestrator.mapper.DbToOutputMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskCreateResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.GoldenRecordTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.GoldenRecordTaskCreateParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Creates golden record tasks for the business partners of sharing member records.
 */
@Service
class GoldenRecordTaskCreateApplicationService(
    private val goldenRecordTaskCreateParser: GoldenRecordTaskCreateParser,
    private val goldenRecordTaskOperationService: GoldenRecordTaskOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Creates a task for every entry of [request] and returns them as stored, or every reason the batch is rejected.
     */
    @Transactional
    fun create(request: GoldenRecordTaskCreateRaw): GoldenRecordTaskCreateResult =
        when (val parseResult = goldenRecordTaskCreateParser.parse(request)) {
            is ParseResult.Failure -> GoldenRecordTaskCreateResult.Rejected(parseResult.errors)
            is ParseResult.Success -> GoldenRecordTaskCreateResult.Created(
                goldenRecordTaskOperationService.create(parseResult.parsed).map { task -> dbToOutputMapper.toRecord(task, goldenRecordTaskOperationService.retentionEndFromCreation(task)) }
            )
        }
}
