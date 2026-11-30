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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = "Country subdivision",
    requiredProperties = ["countryCode", "code", "name"]
)
data class CountrySubdivisionV7Dto(

    @get:Schema(description = "Country code from the maintained country catalogue")
    @get:Size(max = PoolConstraintsV7.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV7.COUNTRY_CODE_PATTERN)
    val countryCode: String,

    @get:Schema(description = "The country subdivision code according to ISO 3166-2")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val code: String,

    @get:Schema(description = "The name of the country subdivision according to ISO 3166-2")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val name: String
)
