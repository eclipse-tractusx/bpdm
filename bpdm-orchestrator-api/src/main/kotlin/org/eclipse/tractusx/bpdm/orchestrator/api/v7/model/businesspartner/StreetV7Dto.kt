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

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.StreetDescription
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7

@Schema(description = StreetDescription.header)
data class StreetV7Dto(
    @Schema(description = StreetDescription.name)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val name: String?,
    @Schema(description = StreetDescription.houseNumber)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val houseNumber: String?,
    @Schema(description = "The supplement to the house number")
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val houseNumberSupplement: String?,
    @Schema(description = StreetDescription.milestone)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val milestone: String?,
    @Schema(description = StreetDescription.direction)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val direction: String?,
    @Schema(description = StreetDescription.namePrefix)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val namePrefix: String?,
    @Schema(description = StreetDescription.additionalNamePrefix)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val additionalNamePrefix: String?,
    @Schema(description = StreetDescription.nameSuffix)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val nameSuffix: String?,
    @Schema(description = StreetDescription.additionalNameSuffix)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val additionalNameSuffix: String?,
){
    companion object{
        val empty: StreetV7Dto = StreetV7Dto(null, null, null, null, null, null, null, null, null)
    }
}
