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

package org.eclipse.tractusx.bpdm.gate.config

import io.swagger.v3.oas.models.OpenAPI
import org.eclipse.tractusx.bpdm.gate.api.ApiCommons
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.input.RelationPutV7Request
import org.springdoc.core.customizers.GlobalOpenApiCustomizer
import org.springframework.http.MediaType

/**
 * Declares the configured upsert limit as the maximum item count of the batch upsert request bodies.
 */
class UpsertLimitOpenApiCustomizer(
    private val apiConfigProperties: ApiConfigProperties
) : GlobalOpenApiCustomizer {

    override fun customise(openApi: OpenAPI) {
        val limit = apiConfigProperties.upsertLimit

        listOf(ApiCommons.BASE_PATH_V6, ApiCommons.BASE_PATH_V7).forEach { basePath ->
            openApi.paths?.get("$basePath/input/business-partners")?.put
                ?.requestBody?.content?.get(MediaType.APPLICATION_JSON_VALUE)?.schema
                ?.maxItems = limit
        }

        openApi.components?.schemas?.get(RelationPutV7Request::class.simpleName)
            ?.properties?.get(RelationPutV7Request::relations.name)
            ?.maxItems = limit
    }
}
