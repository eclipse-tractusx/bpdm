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

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Schema
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskCreateV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepResultV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskCreateRelationsV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepResultV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskCreateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepResultV7Request
import org.springdoc.core.customizers.GlobalOpenApiCustomizer

/**
 * Declares the configured upsert limit as the bound of the version 6 and 7 task creation, reservation and result requests.
 */
class UpsertLimitOpenApiCustomizer(
    private val apiConfigProperties: ApiConfigProperties
) : GlobalOpenApiCustomizer {

    override fun customise(openApi: OpenAPI) {
        val limit = apiConfigProperties.upsertLimit

        property(openApi, TaskCreateV6Request::class.simpleName, TaskCreateV6Request::requests.name)?.maxItems = limit
        property(openApi, TaskStepResultV6Request::class.simpleName, TaskStepResultV6Request::results.name)?.maxItems = limit
        property(openApi, TaskStepReservationV6Request::class.simpleName, TaskStepReservationV6Request::amount.name)?.maximum = limit.toBigDecimal()

        property(openApi, TaskCreateV7Request::class.simpleName, TaskCreateV7Request::requests.name)?.maxItems = limit
        property(openApi, TaskCreateRelationsV7Request::class.simpleName, TaskCreateRelationsV7Request::requests.name)?.maxItems = limit
        property(openApi, TaskStepResultV7Request::class.simpleName, TaskStepResultV7Request::results.name)?.maxItems = limit
        property(openApi, TaskRelationsStepResultV7Request::class.simpleName, TaskRelationsStepResultV7Request::results.name)?.maxItems = limit
        property(openApi, TaskStepReservationV7Request::class.simpleName, TaskStepReservationV7Request::amount.name)?.maximum = limit.toBigDecimal()
    }

    private fun property(openApi: OpenAPI, schemaName: String?, propertyName: String): Schema<*>? =
        openApi.components?.schemas?.get(schemaName)?.properties?.get(propertyName)
}
