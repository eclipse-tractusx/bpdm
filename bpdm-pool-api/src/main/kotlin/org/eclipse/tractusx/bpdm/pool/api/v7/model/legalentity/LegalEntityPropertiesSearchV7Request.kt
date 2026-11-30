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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity

import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7

@Schema(description = "Contains keywords used for searching in legal entity properties")
data class LegalEntityPropertiesSearchV7Request(
    @field:Parameter(description = "Filter legal entities by name")
    @get:Schema(minLength = PoolConstraintsV7.SEARCH_LEGAL_NAME_MIN_LENGTH)
    val legalName: String?,

    @field:Parameter(description = "Filter business partners by CX-BPN.")
    val bpn: String?,

    @field:Parameter(description = "Filter business partners by street name.")
    val streetName: String?,

    @field:Parameter(description = "Filter business partners by zip code.")
    val postalCode: String?,

    @field:Parameter(description = "Filter business partners by city.")
    val city: String?,

    @field:Parameter(description = "Filter business partners by country code ISO 3166-1.")
    val country: String?,

    ) {
    companion object {
        val EmptySearchRequest = LegalEntityPropertiesSearchV7Request(null, null, null, null, null, null)
    }
}
