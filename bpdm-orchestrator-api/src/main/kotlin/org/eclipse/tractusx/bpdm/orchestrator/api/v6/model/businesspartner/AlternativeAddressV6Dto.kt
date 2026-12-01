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

package org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.PostalAddressDescription
import org.eclipse.tractusx.bpdm.common.model.DeliveryServiceType
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.OrchestratorConstraintsV6

@Schema(
    description = PostalAddressDescription.headerAlternative,
    requiredProperties = ["geographicCoordinates"]
)
data class AlternativeAddressV6Dto(
    val geographicCoordinates: GeoCoordinateV6Dto,
    @Schema(description = PostalAddressDescription.country)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val country: String?,
    @Schema(description = PostalAddressDescription.administrativeAreaLevel1)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val administrativeAreaLevel1: String?,
    @Schema(description = PostalAddressDescription.postalCode)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val postalCode: String?,
    @Schema(description = PostalAddressDescription.city)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val city: String?,
    @Schema(description = PostalAddressDescription.deliveryServiceType)
    val deliveryServiceType: DeliveryServiceType?,
    @Schema(description = PostalAddressDescription.deliveryServiceQualifier)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val deliveryServiceQualifier: String?,
    @Schema(description = PostalAddressDescription.deliveryServiceNumber)
    @get:Size(max = OrchestratorConstraintsV6.TEXT_MAX_LENGTH)
    val deliveryServiceNumber: String?
){
    companion object{
        val empty: AlternativeAddressV6Dto = AlternativeAddressV6Dto(
            GeoCoordinateV6Dto.empty, null, null,
            null, null, null, null, null)
    }
}
