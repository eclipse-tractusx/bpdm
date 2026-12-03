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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.GeoCoordinateDto
import org.eclipse.tractusx.bpdm.common.dto.IBasePhysicalPostalAddressDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.PostalAddressDescription
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7

@Schema(description = PostalAddressDescription.headerPhysical)
data class PhysicalPostalAddressV7Dto(

    override val geographicCoordinates: GeoCoordinateDto? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val country: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val administrativeAreaLevel1: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val administrativeAreaLevel2: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val administrativeAreaLevel3: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val postalCode: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val city: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val district: String? = null,
    override val street: StreetV7Dto? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val companyPostalCode: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val industrialZone: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val building: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val floor: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val door: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val taxJurisdictionCode: String? = null

) : IBasePhysicalPostalAddressDto
