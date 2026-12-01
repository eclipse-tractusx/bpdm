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

package org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata

import org.eclipse.tractusx.bpdm.pool.api.v6.model.PoolConstraintsV6
import jakarta.validation.constraints.Size
import jakarta.validation.constraints.Pattern
import io.swagger.v3.oas.annotations.media.Schema

@Schema(
    description = "Region within a country", deprecated = true,
    requiredProperties = ["countryCode", "regionCode", "regionName"]
)
data class RegionV6Dto(

    @get:Schema(description = "Country code from the maintained country catalogue")
    @get:Size(max = PoolConstraintsV6.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV6.COUNTRY_CODE_PATTERN)
    val countryCode: String,

    @get:Schema(description = "Abbreviation or shorthand of the area")
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val regionCode: String,

    @get:Schema(description = "Describes the full name of the region within a country according to ISO 3166-214")
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val regionName: String
)
