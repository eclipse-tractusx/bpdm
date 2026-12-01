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

package org.eclipse.tractusx.bpdm.gate.api.v6.model.businesspartner.input

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.*
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.gate.api.v6.model.GateConstraintsV6
import org.eclipse.tractusx.bpdm.gate.api.v6.model.businesspartner.*
import java.time.Instant


@Schema(
    description = "Generic business partner with external id",
    requiredProperties = ["externalId", "nameParts", "identifiers", "states", "roles", "isOwnCompanyData", "legalEntity", "site", "address", "scriptVariants", "additionalSites", "createdAt", "updatedAt"]
)
data class BusinessPartnerInputV6Dto(

    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val externalId: String,
    @get:ArraySchema(
        arraySchema = Schema(description = CommonDescription.nameParts),
        schema = Schema(maxLength = GateConstraintsV6.TEXT_MAX_LENGTH)
    )
    override val nameParts: List<String> = emptyList(),
    override val identifiers: Collection<BusinessPartnerIdentifierV6Dto> = emptyList(),
    override val states: Collection<BusinessPartnerStateV6Dto> = emptyList(),
    override val roles: Collection<BusinessPartnerRole> = emptyList(),
    override val isOwnCompanyData: Boolean = false,
    override val legalEntity: LegalEntityRepresentationInputV6Dto = LegalEntityRepresentationInputV6Dto(),
    override val site: SiteRepresentationInputV6Dto = SiteRepresentationInputV6Dto(),
    override val address: AddressRepresentationInputV6Dto = AddressRepresentationInputV6Dto(),
    override val externalSequenceTimestamp:Instant? = null,
    val scriptVariants: List<BusinessPartnerScriptVariantV6Dto> = emptyList(),

    @get:Schema(description = AdditionalSiteInputV6Dto.collectionDescription)
    val additionalSites: List<AdditionalSiteInputV6Dto> = emptyList(),

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = "Timestamp when the business partner record was last updated")
    val updatedAt: Instant

) : IBaseBusinessPartnerGateV6Dto

data class LegalEntityRepresentationInputV6Dto(
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val legalEntityBpn: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val legalName: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val shortName: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val legalForm: String? = null,
    @get:Schema(description = "Designates whether this legal entity is the ultimate owner in an ownership chain.")
    val ownershipUltimate: Boolean? = null,
    @get:Schema(description = "The BPNL of the designated ultimate owner up in the ownership chain.")
    @get:Size(max = GateConstraintsV6.ULTIMATE_OWNER_BPNL_MAX_LENGTH)
    val ultimateOwnerBpnl: String? = null,
    override val states: Collection<BusinessPartnerStateV6Dto> = emptyList(),
) : IBaseLegalEntityRepresentation

data class SiteRepresentationInputV6Dto(
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val siteBpn: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val name: String? = null,
    override val states: Collection<BusinessPartnerStateV6Dto> = emptyList()
) : IBaseSiteRepresentation

@Schema(description = "A further site the business partner's address belongs to, next to the site in 'site'")
data class AdditionalSiteInputV6Dto(
    @get:Schema(description = "The BPNS of the site, if it is known")
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    val siteBpn: String? = null,
    @get:Schema(description = "The name of the site")
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    val name: String? = null
) {
    companion object {
        const val collectionDescription =
            "The further sites this business partner's address belongs to, next to the site in 'site'. " +
                    "A site is identified by its BPNS or, where that is unknown, by its name, which the golden record " +
                    "process resolves to an existing site or creates a new site for. " +
                    "An address is never taken away from a site it already belongs to, so removing an entry here has no effect."
    }
}

data class AddressRepresentationInputV6Dto(
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val addressBpn: String? = null,
    @get:Size(max = GateConstraintsV6.TEXT_MAX_LENGTH)
    override val name: String? = null,
    override val addressType: AddressType? = null,
    override val physicalPostalAddress: PhysicalPostalAddressV6Dto = PhysicalPostalAddressV6Dto(),
    override val alternativePostalAddress: AlternativePostalAddressV6Dto? = null,
    override val states: Collection<BusinessPartnerStateV6Dto> = emptyList(),
) : IBaseAddressRepresentation