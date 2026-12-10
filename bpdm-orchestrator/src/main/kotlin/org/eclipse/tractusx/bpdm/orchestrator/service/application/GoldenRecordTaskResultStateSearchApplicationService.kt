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
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResultStateSearchResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResultStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.GoldenRecordTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.GoldenRecordTaskResultStateSearchParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Searches the result states of golden record tasks.
 */
@Service
class GoldenRecordTaskResultStateSearchApplicationService(
    private val goldenRecordTaskResultStateSearchParser: GoldenRecordTaskResultStateSearchParser,
    private val goldenRecordTaskOperationService: GoldenRecordTaskOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Returns the result state of each requested task in request order, null for a task that does not exist, or every
     * reason the search is rejected.
     */
    @Transactional(readOnly = true)
    fun search(request: GoldenRecordTaskResultStateSearchRaw): GoldenRecordTaskResultStateSearchResult =
        when (val parseResult = goldenRecordTaskResultStateSearchParser.parse(request)) {
            is ParseResult.Failure -> GoldenRecordTaskResultStateSearchResult.Rejected(parseResult.errors)
            is ParseResult.Success -> GoldenRecordTaskResultStateSearchResult.Found(
                goldenRecordTaskOperationService.searchResultStates(parseResult.parsed).map { task -> task?.let { dbToOutputMapper.toResultState(it) } }
            )
        }
}
