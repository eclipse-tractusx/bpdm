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
import org.eclipse.tractusx.bpdm.common.dto.IAddressIdentifierDto
import org.eclipse.tractusx.bpdm.common.dto.TypeKeyNameVerboseDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.AddressIdentifierDescription

@Schema(
    description = AddressIdentifierDescription.header, deprecated = true,
    requiredProperties = ["value", "type"]
)
data class AddressIdentifierVerboseV6Dto(

    @get:Schema(description = AddressIdentifierDescription.value)
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val value: String,

    @field:JsonProperty("type")
    @get:Schema(description = AddressIdentifierDescription.type)
    val typeVerbose: TypeKeyNameVerboseDto<String>,

    ) : IAddressIdentifierDto {

    @get:JsonIgnore
    override val type: String
        get() = typeVerbose.technicalKey
}
