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
 * SPDX-License-IdentifierV7Dto: Apache-2.0
 ******************************************************************************/

package org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7

@Schema(
    description = "Business partner data that has not yet or can not be categorized",
    requiredProperties = ["nameParts", "identifiers", "states"]
)
data class UncategorizedPropertiesV7Dto(
    @get:ArraySchema(
        arraySchema = Schema(description = "The plain uncategorized name of the business partner how it appears in the sharing member system"),
        schema = Schema(maxLength = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    )
    val nameParts: List<String>,
    @Schema(description = "Identifiers for which it is unknown whether they belong to the legal entity, site or any address")
    val identifiers: List<IdentifierV7Dto>,
    @Schema(description = "Business states for which it is unknown whether they belong to the legal entity, site or any address")
    val states: List<BusinessStateV7Dto>,
    @Schema(description = "Address information for which it is unknown whether they belong to the legal, site main or additional address")
    val address: PostalAddressWithScriptVariantsV7Dto?,
    @Schema(description = "Name parts in a different script for which it is unknown whether they belong to the legal entity, site or any address")
    val scriptVariants: List<UncategorizedScriptVariantV7Dto> = emptyList()
){
    companion object{
        val empty = UncategorizedPropertiesV7Dto(
            nameParts = emptyList(),
            identifiers = emptyList(),
            states = emptyList(),
            address = null,
            scriptVariants = emptyList()
        )
    }
}
