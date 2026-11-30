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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.address

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseLogisticAddressDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LogisticAddressDescription
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import java.time.Instant
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = LogisticAddressDescription.header,
    requiredProperties = ["physicalPostalAddress", "confidenceCriteria"]
)
data class LogisticAddressV7Dto(

    @get:Schema(description = LogisticAddressDescription.name)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val name: String? = null,

    @get:ArraySchema(arraySchema = Schema(description = LogisticAddressDescription.states))
    override val states: Collection<AddressStateV7Dto> = emptyList(),

    @get:ArraySchema(arraySchema = Schema(description = LogisticAddressDescription.identifiers))
    @get:Size(max = PoolConstraintsV7.IDENTIFIERS_MAX_SIZE)
    override val identifiers: Collection<AddressIdentifierV7Dto> = emptyList(),

    override val physicalPostalAddress: PhysicalPostalAddressV7Dto,

    override val alternativePostalAddress: AlternativePostalAddressV7Dto? = null,

    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant? = null
) : IBaseLogisticAddressDto
