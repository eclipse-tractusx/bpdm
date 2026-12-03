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

import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.orchestrator.entity.GoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.GoldenRecordTaskOperationService
import org.springframework.data.domain.Page
import org.springframework.stereotype.Service
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

/**
 * Fails the golden record tasks whose pending timeout has passed and removes those whose retention timeout has passed.
 */
@Service
class TaskTimeoutApplicationService(
    private val taskOperationService: GoldenRecordTaskOperationService,
    transactionManager: PlatformTransactionManager
) {
    private val logger = KotlinLogging.logger { }

    // One transaction per page instead of one per run: the backlog of timed out tasks is unbounded.
    private val pageTransaction = TransactionTemplate(transactionManager).apply {
        setName("${TaskTimeoutApplicationService::class.qualifiedName}.processTimeouts")
    }

    /**
     * Fails every task whose pending timeout has passed, then deletes every task whose retention timeout has passed,
     * committing one page at a time.
     */
    fun processTimeouts() {
        try {
            logger.debug { "Checking for golden record task timeouts" }
            val timedOutCount = processPageByPage(taskOperationService::findPendingTimeoutPassed, taskOperationService::timeOut)
            val deletedCount = processPageByPage(taskOperationService::findRetentionTimeoutPassed, taskOperationService::delete)
            logger.debug { "Finished processing golden record task timeouts. Total processed tasks: ${timedOutCount + deletedCount}" }
        } catch (err: RuntimeException) {
            logger.error(err) { "Error checking for golden record task timeouts" }
        }
    }

    private fun processPageByPage(
        fetchFirstPage: (Int) -> Page<GoldenRecordTaskDb>,
        process: (List<GoldenRecordTaskDb>) -> List<GoldenRecordTaskDb>
    ): Int {
        var processedCount = 0
        do {
            val hasNextPage = pageTransaction.execute {
                val page = fetchFirstPage(PAGE_SIZE)
                processedCount += process(page.content).size
                page.hasNext()
            } ?: false
        } while (hasNextPage)
        return processedCount
    }

    companion object {
        private const val PAGE_SIZE = 1000
    }
}
