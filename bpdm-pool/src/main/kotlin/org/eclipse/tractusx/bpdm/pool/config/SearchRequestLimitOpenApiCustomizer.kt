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

package org.eclipse.tractusx.bpdm.pool.config

import io.swagger.v3.oas.models.OpenAPI
import org.eclipse.tractusx.bpdm.pool.api.v6.model.bpn.BpnRequestIdentifierSearchV6Request
import org.eclipse.tractusx.bpdm.pool.api.v6.model.bpn.IdentifiersSearchV6Request
import org.eclipse.tractusx.bpdm.pool.api.v6.model.changelog.ChangelogSearchV6Request
import org.eclipse.tractusx.bpdm.pool.api.v7.model.bpn.BpnRequestIdentifierSearchV7Request
import org.eclipse.tractusx.bpdm.pool.api.v7.model.bpn.IdentifiersSearchV7Request
import org.eclipse.tractusx.bpdm.pool.api.v7.model.changelog.ChangelogSearchV7Request
import org.springdoc.core.customizers.GlobalOpenApiCustomizer
import org.springframework.stereotype.Component
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1

/**
 * Declares the configured search request limit as the maximum item count of the search values it bounds.
 */
@Component
class SearchRequestLimitOpenApiCustomizer(
    private val controllerConfigProperties: ControllerConfigProperties
) : GlobalOpenApiCustomizer {

    override fun customise(openApi: OpenAPI) {
        limitItems(openApi, ChangelogSearchV7Request::class, ChangelogSearchV7Request::bpns)
        limitItems(openApi, BpnRequestIdentifierSearchV7Request::class, BpnRequestIdentifierSearchV7Request::requestedIdentifiers)
        limitItems(openApi, IdentifiersSearchV7Request::class, IdentifiersSearchV7Request::idValues)
        limitItems(openApi, ChangelogSearchV6Request::class, ChangelogSearchV6Request::bpns)
        limitItems(openApi, BpnRequestIdentifierSearchV6Request::class, BpnRequestIdentifierSearchV6Request::requestedIdentifiers)
        limitItems(openApi, IdentifiersSearchV6Request::class, IdentifiersSearchV6Request::idValues)
    }

    private fun <T : Any> limitItems(openApi: OpenAPI, schema: KClass<T>, property: KProperty1<T, *>) {
        openApi.components?.schemas?.get(schema.simpleName)
            ?.properties?.get(property.name)
            ?.maxItems = controllerConfigProperties.searchRequestLimit
    }
}
