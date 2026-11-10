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

package org.eclipse.tractusx.bpdm.orchestrator.service.operation

import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.orchestrator.entity.GoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.GoldenRecordTaskResolveParsed
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.ApiV7InboundMapper
import org.eclipse.tractusx.bpdm.orchestrator.util.toLogIdentifiers
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GoldenRecordTaskResolveOperation(
    private val goldenRecordTaskOperationService: GoldenRecordTaskOperationService,
    private val apiV7InboundMapper: ApiV7InboundMapper
) {

    private val logger = KotlinLogging.logger { }

    @Transactional
    fun execute(parsedList: List<GoldenRecordTaskResolveParsed>): List<GoldenRecordTaskDb> {
        val resolvedTasks = parsedList.mapNotNull { parsed ->
            val step = parsed.step
            val errors = parsed.resultEntry.errors

            when {
                errors.isNotEmpty() -> goldenRecordTaskOperationService.resolveToError(parsed.task, step, errors.map(apiV7InboundMapper::toTaskErrorRaw))
                else -> goldenRecordTaskOperationService.resolveToSuccess(parsed.task, step, apiV7InboundMapper.toBusinessPartnerRaw(parsed.resultEntry.businessPartner))
            }
        }

        logResolvedTasks(resolvedTasks, parsedList.firstOrNull()?.step)

        return resolvedTasks
    }

    private fun logResolvedTasks(resolvedTasks: List<GoldenRecordTaskDb>, step: org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep?) {
        if (step == null) return

        val tasksByResultState = resolvedTasks.groupBy { it.processingState.resultState }

        tasksByResultState[GoldenRecordTaskDb.ResultState.Pending]
            ?.groupBy { it.processingState.step }
            ?.forEach { (nextStep, tasks) ->
                logger.info { "Advanced ${tasks.size} golden record tasks from step $step to step $nextStep: ${tasks.toLogIdentifiers()}" }
            }
        tasksByResultState[GoldenRecordTaskDb.ResultState.Success]
            ?.let { tasks -> logger.info { "Completed ${tasks.size} golden record tasks after step $step: ${tasks.toLogIdentifiers()}" } }
        tasksByResultState[GoldenRecordTaskDb.ResultState.Error]
            ?.let { tasks -> logger.info { "Failed ${tasks.size} golden record tasks in step $step: ${tasks.toLogIdentifiers()}" } }
    }
}
