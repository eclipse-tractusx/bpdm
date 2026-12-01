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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.*
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.*
import java.time.Instant

@Schema(
    description = "Generic business partner output with external id",
    requiredProperties = ["externalId", "nameParts", "identifiers", "states", "roles", "isOwnCompanyData", "legalEntity", "address", "scriptVariants", "additionalSites", "createdAt", "updatedAt"]
)
data class BusinessPartnerOutputV7Dto(

    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val externalId: String,
    @get:ArraySchema(
        arraySchema = Schema(description = CommonDescription.nameParts),
        schema = Schema(maxLength = GateConstraintsV7.TEXT_MAX_LENGTH)
    )
    override val nameParts: List<String> = emptyList(),
    override val identifiers: Collection<BusinessPartnerIdentifierV7Dto> = emptyList(),
    override val states: Collection<BusinessPartnerStateOutputV7Dto> = emptyList(),
    override val roles: Collection<BusinessPartnerRole> = emptyList(),
    override val isOwnCompanyData: Boolean = false,
    override val legalEntity: LegalEntityRepresentationOutputV7Dto,
    override val site: SiteRepresentationOutputV7Dto?,
    override val address: AddressComponentOutputV7Dto,
    override val externalSequenceTimestamp: Instant? = null,
    val scriptVariants: List<BusinessPartnerScriptVariantV7Dto> = emptyList(),

    @get:Schema(description = "The further sites this business partner's address belongs to, in addition to the primary 'site'.")
    val additionalSites: Collection<AdditionalSiteOutputV7Dto> = emptyList(),

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = "Timestamp when the business partner record was last updated")
    val updatedAt: Instant,

    @get:Schema(description = "The alternative refinement process this record belongs to. Absent means the golden record process.")
    val process: String? = null

) : IBaseBusinessPartnerGateV7Dto

@Schema(
    description = "Legal Entity properties of business partner output data",
    requiredProperties = ["legalEntityBpn", "confidenceCriteria", "states", "goldenRecordRelations"]
)
data class LegalEntityRepresentationOutputV7Dto(
    @get:Pattern(regexp = GateConstraintsV7.BPNL_PATTERN)
    override val legalEntityBpn: String,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val legalName: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val shortName: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val legalForm: String? = null,
    val confidenceCriteria: ConfidenceCriteriaV7Dto? = null,
    @get:Schema(description = "Designates whether this legal entity is the ultimate owner in an ownership chain.")
    val ownershipUltimate: Boolean? = null,
    @get:Schema(description = "The BPNL of the designated ultimate owner up in the ownership chain.")
    @get:Pattern(regexp = GateConstraintsV7.BPNL_PATTERN)
    val ultimateOwnerBpnl: String? = null,
    override val states: Collection<BusinessPartnerStateOutputV7Dto> = emptyList(),
    val goldenRecordRelations: List<LegalEntityGoldenRecordRelationV7Dto> = emptyList(),

    @get:Schema(description = "Timestamp when the associated legal entity golden record was last updated")
    val updatedAt: Instant? = null
) : IBaseLegalEntityRepresentation

@Schema(
    description = "Site properties of business partner output data",
    requiredProperties = ["siteBpn", "confidenceCriteria", "states", "goldenRecordRelations"]
)
data class SiteRepresentationOutputV7Dto(
    @get:Pattern(regexp = GateConstraintsV7.BPNS_PATTERN)
    override val siteBpn: String,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val name: String? = null,
    val confidenceCriteria: ConfidenceCriteriaV7Dto? = null,
    override val states: Collection<BusinessPartnerStateOutputV7Dto> = emptyList(),
    val goldenRecordRelations: List<SiteGoldenRecordRelationV7Dto> = emptyList(),

    @get:Schema(description = "Timestamp when the associated site golden record was last updated")
    val updatedAt: Instant? = null
) : IBaseSiteRepresentation

@Schema(
    description = "A further site a business partner's address belongs to, in addition to its primary site",
    requiredProperties = ["siteBpn"]
)
data class AdditionalSiteOutputV7Dto(
    @get:Schema(description = "The BPNS of the site")
    @get:Pattern(regexp = GateConstraintsV7.BPNS_PATTERN)
    val siteBpn: String,
    @get:Schema(description = "The name of the site")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val name: String? = null
)

@Schema(
    description = "Address properties of business partner output data",
    requiredProperties = ["addressBpn", "physicalPostalAddress", "confidenceCriteria", "states", "identifiers", "goldenRecordRelations"]
)
data class AddressComponentOutputV7Dto(
    @get:Pattern(regexp = GateConstraintsV7.BPNA_PATTERN)
    override val addressBpn: String,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val name: String? = null,
    override val addressType: AddressType? = null,
    override val physicalPostalAddress: PhysicalPostalAddressV7Dto = PhysicalPostalAddressV7Dto(),
    override val alternativePostalAddress: AlternativePostalAddressV7Dto? = null,
    val confidenceCriteria: ConfidenceCriteriaV7Dto? = null,
    override val states: Collection<BusinessPartnerStateOutputV7Dto> = emptyList(),
    val identifiers: Collection<AddressIdentifierV7Dto> = emptyList(),
    val goldenRecordRelations: List<AddressGoldenRecordRelationV7Dto> = emptyList(),

    @get:Schema(description = "Timestamp when the associated address golden record was last updated")
    val updatedAt: Instant? = null
) : IBaseAddressRepresentation
