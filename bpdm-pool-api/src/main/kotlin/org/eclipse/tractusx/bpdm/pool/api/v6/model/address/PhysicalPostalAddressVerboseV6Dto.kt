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

package org.eclipse.tractusx.bpdm.pool.api.v6.model.address

import org.eclipse.tractusx.bpdm.pool.api.v6.model.PoolConstraintsV6
import jakarta.validation.constraints.Size
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.GeoCoordinateDto
import org.eclipse.tractusx.bpdm.common.dto.IBasePhysicalPostalAddressDto
import org.eclipse.tractusx.bpdm.common.dto.TypeKeyNameVerboseDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.PostalAddressDescription
import org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata.RegionV6Dto

@Schema(
    description = PostalAddressDescription.headerPhysical, deprecated = true,
    requiredProperties = ["country", "city"]
)
data class PhysicalPostalAddressVerboseV6Dto(

    override val geographicCoordinates: GeoCoordinateDto?,

    @field:JsonProperty("country")
    @get:Schema(description = PostalAddressDescription.country)
    val countryVerbose: TypeKeyNameVerboseDto<String>,

    @field:JsonProperty("administrativeAreaLevel1")
    @get:Schema(description = PostalAddressDescription.administrativeAreaLevel1)
    val administrativeAreaLevel1Verbose: RegionV6Dto?,

    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val administrativeAreaLevel2: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val administrativeAreaLevel3: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val postalCode: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val city: String,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val district: String?,
    override val street: StreetV6Dto?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val companyPostalCode: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val industrialZone: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val building: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val floor: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val door: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val taxJurisdictionCode: String?

) : IBasePhysicalPostalAddressDto {

    @get:JsonIgnore
    override val country: String
        get() = countryVerbose.technicalKey

    @get:JsonIgnore
    override val administrativeAreaLevel1: String?
        get() = administrativeAreaLevel1Verbose?.regionCode
}
