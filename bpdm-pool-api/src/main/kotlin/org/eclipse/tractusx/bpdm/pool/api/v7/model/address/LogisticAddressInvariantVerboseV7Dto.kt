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
import org.eclipse.tractusx.bpdm.common.dto.AddressType
import org.eclipse.tractusx.bpdm.common.dto.IBaseLogisticAddressDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LogisticAddressDescription
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import java.time.Instant
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = LogisticAddressDescription.header,
    requiredProperties = ["bpna", "states", "identifiers", "physicalPostalAddress", "relations", "isParticipantData", "createdAt", "updatedAt", "confidenceCriteria", "additionalSites"]
)
data class LogisticAddressInvariantVerboseV7Dto(

    @get:Schema(description = LogisticAddressDescription.bpna)
    @get:Pattern(regexp = PoolConstraintsV7.BPNA_PATTERN)
    val bpna: String,

    @get:Schema(description = LogisticAddressDescription.name)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val name: String? = null,

    override val states: Collection<AddressStateVerboseV7Dto> = emptyList(),
    override val identifiers: Collection<AddressIdentifierVerboseV7Dto> = emptyList(),
    override val physicalPostalAddress: PhysicalPostalAddressVerboseV7Dto,
    override val alternativePostalAddress: AlternativePostalAddressVerboseV7Dto? = null,

    @get:ArraySchema(arraySchema = Schema(description = LogisticAddressDescription.relations))
    val relations: Collection<AddressRelationVerboseV7Dto> = emptyList(),

    @get:Schema(description = LogisticAddressDescription.bpnLegalEntity)
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val bpnLegalEntity: String?,

    @get:Schema(description = LogisticAddressDescription.bpnSite)
    @get:Pattern(regexp = PoolConstraintsV7.BPNS_PATTERN)
    val bpnSite: String?,

    @get:Schema(description = "Indicates whether the legal entity the address belongs to is a data space participant or is managed by one.", name = "isParticipantData")
    val isParticipantData: Boolean,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant,

    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    @get:Schema(name = "addressType", description = LogisticAddressDescription.addressType)
    val addressType: AddressType? = null,

    @get:ArraySchema(schema = Schema(pattern = PoolConstraintsV7.BPNS_PATTERN))
    val additionalSites: List<String> = emptyList()
) : IBaseLogisticAddressDto
