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

package org.eclipse.tractusx.bpdm.orchestrator.config

import jakarta.annotation.PostConstruct
import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.orchestrator.service.application.TaskTimeoutApplicationService
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.support.CronTrigger

/**
 * Schedules the processing of task timeouts.
 */
@Configuration
class TaskTimeoutScheduler(
    private val taskConfigProperties: TaskConfigProperties,
    private val taskScheduler: TaskScheduler,
    private val taskTimeoutService: TaskTimeoutApplicationService
) {

    private val logger = KotlinLogging.logger { }

    /**
     * Schedules task timeout processing on the configured cron, unless it is disabled.
     */
    @PostConstruct
    fun scheduleTimeoutProcessing() {
        val cron = taskConfigProperties.timeoutCheckCron
        if (cron == CRON_DISABLED) {
            logger.info { "Task timeout processing schedule is disabled" }
            return
        }

        logger.info { "Task timeout processing scheduled with cron '$cron'" }
        taskScheduler.schedule(taskTimeoutService::processTimeouts, CronTrigger(cron))
    }

    companion object {
        private const val CRON_DISABLED = "-"
    }
}
