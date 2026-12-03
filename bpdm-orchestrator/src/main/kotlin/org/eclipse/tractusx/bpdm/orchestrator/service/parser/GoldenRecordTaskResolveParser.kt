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

package org.eclipse.tractusx.bpdm.orchestrator.service.parser

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.config.ApiConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.entity.GoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskResolveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskResolveBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskStepResultParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStepResultRaw
import org.eclipse.tractusx.bpdm.orchestrator.repository.GoldenRecordTaskRepository
import org.eclipse.tractusx.bpdm.orchestrator.repository.fetchBusinessPartnerData
import org.eclipse.tractusx.bpdm.orchestrator.util.toUuidOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Validates a batch of golden record task step results and resolves the tasks they belong to.
 */
@Service
@Transactional(readOnly = true)
class GoldenRecordTaskResolveParser(
    private val apiConfigProperties: ApiConfigProperties,
    private val taskRepository: GoldenRecordTaskRepository
) {

    /**
     * Parses the whole batch, leaving out results for aborted tasks; the batch is rejected with the errors of every
     * entry if any entry is invalid.
     */
    fun parse(request: GoldenRecordTaskResolveRaw): ParseResult<GoldenRecordTaskResolveBatchParsed, GoldenRecordTaskResolveError> {
        val limit = apiConfigProperties.upsertLimit
        if (request.results.size > limit)
            return ParseResult.ofSingleFailure(GoldenRecordTaskResolveError.UpsertLimitExceeded(limit, request.results.size))

        val tasksById = findTasks(request.results)
        val entryResults = request.results
            .filterNot { tasksById[it.taskId]?.processingState?.resultState == GoldenRecordTaskDb.ResultState.Aborted }
            .map { parseEntry(it, tasksById[it.taskId]) }

        val errors = entryResults.filterIsInstance<ParseResult.Failure<GoldenRecordTaskResolveError>>().flatMap { it.errors }
        if (errors.isNotEmpty())
            return ParseResult.Failure(errors)

        val entries = entryResults.filterIsInstance<ParseResult.Success<GoldenRecordTaskStepResultParsed>>().map { it.parsed }
        return ParseResult.Success(GoldenRecordTaskResolveBatchParsed(request.step, entries))
    }

    private fun findTasks(results: List<GoldenRecordTaskStepResultRaw>): Map<String, GoldenRecordTaskDb> =
        taskRepository.findByUuidIn(results.mapNotNull { toUuidOrNull(it.taskId) }.toSet())
            .also { taskRepository.fetchBusinessPartnerData(it) }
            .associateBy { it.uuid.toString() }

    private fun parseEntry(
        result: GoldenRecordTaskStepResultRaw,
        task: GoldenRecordTaskDb?
    ): ParseResult<GoldenRecordTaskStepResultParsed, GoldenRecordTaskResolveError> =
        when {
            task == null ->
                ParseResult.ofSingleFailure(GoldenRecordTaskResolveError.TaskNotFound(result.taskId))

            result.errors.isNotEmpty() ->
                ParseResult.Success(GoldenRecordTaskStepResultParsed.Failed(task, result.errors))

            result.businessPartner.additionalSites.isNotEmpty() && result.businessPartner.site == null ->
                ParseResult.ofSingleFailure(GoldenRecordTaskResolveError.AdditionalSitesWithoutSite(result.taskId))

            else ->
                ParseResult.Success(GoldenRecordTaskStepResultParsed.Succeeded(task, result.businessPartner))
        }
}
