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

package org.eclipse.tractusx.bpdm.orchestrator.service.application

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskResolveResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.GoldenRecordTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.GoldenRecordTaskResolveParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Resolves the step results enrichment services report for the golden record tasks they reserved.
 */
@Service
class GoldenRecordTaskResolveApplicationService(
    private val goldenRecordTaskResolveParser: GoldenRecordTaskResolveParser,
    private val goldenRecordTaskOperationService: GoldenRecordTaskOperationService
) {

    /**
     * Applies every step result of [request], ignoring those for aborted tasks or already resolved steps, or returns
     * every reason the batch is rejected.
     */
    @Transactional
    fun resolve(request: GoldenRecordTaskResolveRaw): GoldenRecordTaskResolveResult =
        when (val parseResult = goldenRecordTaskResolveParser.parse(request)) {
            is ParseResult.Failure -> GoldenRecordTaskResolveResult.Rejected(parseResult.errors)
            is ParseResult.Success -> {
                goldenRecordTaskOperationService.resolve(parseResult.parsed)
                GoldenRecordTaskResolveResult.Resolved
            }
        }
}
