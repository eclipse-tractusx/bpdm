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
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.GoldenRecordTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.GoldenRecordTaskStateSearchParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Searches the states of golden record tasks for the sharing members that created them.
 */
@Service
class GoldenRecordTaskStateSearchApplicationService(
    private val goldenRecordTaskStateSearchParser: GoldenRecordTaskStateSearchParser,
    private val goldenRecordTaskOperationService: GoldenRecordTaskOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Returns every requested task that belongs to the record it is requested with, or every reason the search is
     * rejected.
     */
    @Transactional(readOnly = true)
    fun search(request: GoldenRecordTaskStateSearchRaw): GoldenRecordTaskStateSearchResult =
        when (val parseResult = goldenRecordTaskStateSearchParser.parse(request)) {
            is ParseResult.Failure -> GoldenRecordTaskStateSearchResult.Rejected(parseResult.errors)
            is ParseResult.Success -> GoldenRecordTaskStateSearchResult.Found(
                goldenRecordTaskOperationService.searchStates(parseResult.parsed).map { task -> dbToOutputMapper.toRecord(task, goldenRecordTaskOperationService.retentionEndFromCreation(task)) }
            )
        }
}
