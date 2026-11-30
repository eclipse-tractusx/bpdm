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

package org.eclipse.tractusx.bpdm.gate.api.v6.model.businesspartner.output

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.*
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.gate.api.v6.model.GateConstraintsV6
import org.eclipse.tractusx.bpdm.gate.api.v6.model.businesspartner.*
import java.time.Instant

@Schema(
    description = "Generic business partner output with external id",
    requiredProperties = ["externalId", "nameParts", "identifiers", "states", "roles", "isOwnCompanyData", "legalEntity", "address", "createdAt", "updatedAt"]
)
data class BusinessPartnerOutputV6Dto(

    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val externalId: String,
    @get:ArraySchema(
        arraySchema = Schema(description = CommonDescription.nameParts),
        schema = Schema(maxLength = GateConstraintsV6.TEXT_MAX_LENGTH)
    )
    override val nameParts: List<String> = emptyList(),
    override val identifiers: Collection<BusinessPartnerIdentifierV6Dto> = emptyList(),
    override val states: Collection<BusinessPartnerStateOutputV6Dto> = emptyList(),
    override val roles: Collection<BusinessPartnerRole> = emptyList(),
    override val isOwnCompanyData: Boolean = false,
    override val legalEntity: LegalEntityRepresentationOutputV6Dto,
    override val site: SiteRepresentationOutputV6Dto?,
    override val address: AddressComponentOutputV6Dto,
    override val externalSequenceTimestamp: Instant? = null,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant

) : IBaseBusinessPartnerGateV6Dto

@Schema(
    description = "Legal Entity properties of business partner output data",
    requiredProperties = ["legalEntityBpn", "confidenceCriteria", "states"]
)
data class LegalEntityRepresentationOutputV6Dto(
    @get:Pattern(regexp = GateConstraintsV6.BPNL_PATTERN)
    override val legalEntityBpn: String,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val legalName: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val shortName: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val legalForm: String? = null,
    val confidenceCriteria: ConfidenceCriteriaV6Dto,
    override val states: Collection<BusinessPartnerStateOutputV6Dto> = emptyList()
) : IBaseLegalEntityRepresentation

@Schema(
    description = "Site properties of business partner output data",
    requiredProperties = ["siteBpn", "confidenceCriteria", "states"]
)
data class SiteRepresentationOutputV6Dto(
    @get:Pattern(regexp = GateConstraintsV6.BPNS_PATTERN)
    override val siteBpn: String,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val name: String? = null,
    val confidenceCriteria: ConfidenceCriteriaV6Dto,
    override val states: Collection<BusinessPartnerStateOutputV6Dto> = emptyList()
) : IBaseSiteRepresentation

@Schema(
    description = "Address properties of business partner output data",
    requiredProperties = ["addressBpn", "physicalPostalAddress", "confidenceCriteria", "states"]
)
data class AddressComponentOutputV6Dto(
    @get:Pattern(regexp = GateConstraintsV6.BPNA_PATTERN)
    override val addressBpn: String,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val name: String? = null,
    override val addressType: AddressType?,
    override val physicalPostalAddress: PhysicalPostalAddressV6Dto = PhysicalPostalAddressV6Dto(),
    override val alternativePostalAddress: AlternativePostalAddressV6Dto? = null,
    val confidenceCriteria: ConfidenceCriteriaV6Dto,
    override val states: Collection<BusinessPartnerStateOutputV6Dto> = emptyList()
) : IBaseAddressRepresentation
