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

package org.eclipse.tractusx.bpdm.orchestrator.service.parser

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.config.ApiConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskResolveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskResolveBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskStepResultParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskStepResultRaw
import org.eclipse.tractusx.bpdm.orchestrator.repository.RelationsGoldenRecordTaskRepository
import org.eclipse.tractusx.bpdm.orchestrator.repository.fetchRelationsData
import org.eclipse.tractusx.bpdm.orchestrator.util.toUuidOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * Validates a batch of relation task step results and resolves the tasks they belong to.
 */
@Service
@Transactional(readOnly = true)
class RelationTaskResolveParser(
    private val apiConfigProperties: ApiConfigProperties,
    private val taskRepository: RelationsGoldenRecordTaskRepository
) {

    /**
     * Parses the whole batch, leaving out results for aborted tasks; the batch is rejected with the errors of every
     * entry if any entry is invalid.
     */
    fun parse(request: RelationTaskResolveRaw): ParseResult<RelationTaskResolveBatchParsed, RelationTaskResolveError> {
        val limit = apiConfigProperties.upsertLimit
        if (request.results.size > limit)
            return ParseResult.ofSingleFailure(RelationTaskResolveError.UpsertLimitExceeded(limit, request.results.size))

        val tasksByUuid = findTasks(request.results)
        val entryResults = request.results
            .map { it to toUuidOrNull(it.taskId)?.let(tasksByUuid::get) }
            .filterNot { (_, task) -> task?.processingState?.resultState == RelationsGoldenRecordTaskDb.ResultState.Aborted }
            .map { (result, task) -> parseEntry(result, task) }

        val errors = entryResults.filterIsInstance<ParseResult.Failure<RelationTaskResolveError>>().flatMap { it.errors }
        if (errors.isNotEmpty())
            return ParseResult.Failure(errors)

        val entries = entryResults.filterIsInstance<ParseResult.Success<RelationTaskStepResultParsed>>().map { it.parsed }
        return ParseResult.Success(RelationTaskResolveBatchParsed(request.step, entries))
    }

    private fun findTasks(results: List<RelationTaskStepResultRaw>): Map<UUID, RelationsGoldenRecordTaskDb> =
        taskRepository.findByUuidIn(results.mapNotNull { toUuidOrNull(it.taskId) }.toSet())
            .also { taskRepository.fetchRelationsData(it) }
            .associateBy { it.uuid }

    private fun parseEntry(
        result: RelationTaskStepResultRaw,
        task: RelationsGoldenRecordTaskDb?
    ): ParseResult<RelationTaskStepResultParsed, RelationTaskResolveError> =
        when {
            task == null ->
                ParseResult.ofSingleFailure(RelationTaskResolveError.TaskNotFound(result.taskId))

            result.errors.isNotEmpty() ->
                ParseResult.Success(RelationTaskStepResultParsed.Failed(task, result.errors))

            result.businessPartnerRelations.businessPartnerSourceBpn.isBlank() || result.businessPartnerRelations.businessPartnerTargetBpn.isBlank() ->
                ParseResult.ofSingleFailure(RelationTaskResolveError.SourceOrTargetBpnBlank(result.taskId))

            else ->
                ParseResult.Success(RelationTaskStepResultParsed.Succeeded(task, result.businessPartnerRelations))
        }
}
