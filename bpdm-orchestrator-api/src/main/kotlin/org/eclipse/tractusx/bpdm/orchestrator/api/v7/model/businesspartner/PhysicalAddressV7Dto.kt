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
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.PostalAddressDescription
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7

@Schema(
    description = PostalAddressDescription.headerPhysical,
    requiredProperties = ["geographicCoordinates", "street"]
)
data class PhysicalAddressV7Dto(
    val geographicCoordinates: GeoCoordinateV7Dto,
    @Schema(description = PostalAddressDescription.country)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val country: String?,
    @Schema(description = PostalAddressDescription.administrativeAreaLevel1)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val administrativeAreaLevel1: String?,
    @Schema(description = PostalAddressDescription.administrativeAreaLevel2)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val administrativeAreaLevel2: String?,
    @Schema(description = PostalAddressDescription.administrativeAreaLevel3)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val administrativeAreaLevel3: String?,
    @Schema(description = PostalAddressDescription.postalCode)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val postalCode: String?,
    @Schema(description = PostalAddressDescription.city)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val city: String?,
    @Schema(description = PostalAddressDescription.district)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val district: String?,
    val street: StreetV7Dto,
    @Schema(description = PostalAddressDescription.companyPostalCode)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val companyPostalCode: String?,
    @Schema(description = PostalAddressDescription.industrialZone)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val industrialZone: String?,
    @Schema(description = PostalAddressDescription.building)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val building: String?,
    @Schema(description = PostalAddressDescription.floor)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val floor: String?,
    @Schema(description = PostalAddressDescription.door)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val door: String?,
    @Schema(description = PostalAddressDescription.taxJurisdictionCode)
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val taxJurisdictionCode: String?
){
    companion object {
        val empty: PhysicalAddressV7Dto = PhysicalAddressV7Dto(
            GeoCoordinateV7Dto.empty, null, null, null,
            null, null, null, null, StreetV7Dto.empty, null, null,
            null, null, null, null
        )
    }
}
