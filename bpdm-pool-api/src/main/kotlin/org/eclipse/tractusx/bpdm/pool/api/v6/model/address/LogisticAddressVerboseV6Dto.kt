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
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.AddressType
import org.eclipse.tractusx.bpdm.common.dto.IBaseLogisticAddressDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LogisticAddressDescription
import org.eclipse.tractusx.bpdm.pool.api.v6.model.businesspartner.ConfidenceCriteriaV6Dto
import java.time.Instant

@Schema(
    description = LogisticAddressDescription.header, deprecated = true,
    requiredProperties = ["bpna", "states", "identifiers", "physicalPostalAddress", "isCatenaXMemberData", "createdAt", "updatedAt", "confidenceCriteria"]
)
data class LogisticAddressVerboseV6Dto(

    @get:Schema(description = LogisticAddressDescription.bpna)
    @get:Pattern(regexp = PoolConstraintsV6.BPNA_PATTERN)
    val bpna: String,

    @get:Schema(description = LogisticAddressDescription.name)
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val name: String? = null,

    override val states: Collection<AddressStateVerboseV6Dto> = emptyList(),
    override val identifiers: Collection<AddressIdentifierVerboseV6Dto> = emptyList(),
    override val physicalPostalAddress: PhysicalPostalAddressVerboseV6Dto,
    override val alternativePostalAddress: AlternativePostalAddressVerboseV6Dto? = null,

    @get:Schema(description = LogisticAddressDescription.bpnLegalEntity)
    @get:Pattern(regexp = PoolConstraintsV6.BPNL_PATTERN)
    val bpnLegalEntity: String?,

    @get:Schema(description = LogisticAddressDescription.bpnSite)
    @get:Pattern(regexp = PoolConstraintsV6.BPNS_PATTERN)
    val bpnSite: String?,

    @get:Schema(description = "Indicates whether the address is owned and thus provided by a Catena-X Member.", name = "isCatenaXMemberData")
    val isCatenaXMemberData: Boolean,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant,

    override val confidenceCriteria: ConfidenceCriteriaV6Dto,

    @get:Schema(name = "addressType", description = LogisticAddressDescription.addressType)
    val addressType: AddressType? = null,
) : IBaseLogisticAddressDto
