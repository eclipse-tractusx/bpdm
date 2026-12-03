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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.input

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.BusinessPartnerRole
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.BusinessPartnerIdentifierV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.BusinessPartnerScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.BusinessPartnerStateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.IBaseBusinessPartnerGateV7Dto
import java.time.Instant

@Schema(
    description = "Generic business partner with external id",
    requiredProperties = ["externalId"]
)
data class BusinessPartnerInputV7Request(

    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val externalId: String,
    @get:ArraySchema(
        arraySchema = Schema(description = CommonDescription.nameParts),
        schema = Schema(maxLength = GateConstraintsV7.TEXT_MAX_LENGTH)
    )
    override val nameParts: List<String> = emptyList(),
    override val identifiers: Collection<BusinessPartnerIdentifierV7Dto> = emptyList(),
    override val states: Collection<BusinessPartnerStateV7Dto> = emptyList(),
    override val roles: Collection<BusinessPartnerRole> = emptyList(),
    override val isOwnCompanyData: Boolean = false,
    override val legalEntity: LegalEntityRepresentationInputV7Dto = LegalEntityRepresentationInputV7Dto(),
    override val site: SiteRepresentationInputV7Dto = SiteRepresentationInputV7Dto(),
    override val address: AddressRepresentationInputV7Dto = AddressRepresentationInputV7Dto(),
    override val externalSequenceTimestamp: Instant? = null,
    val scriptVariants: List<BusinessPartnerScriptVariantV7Dto> = emptyList(),

    @get:Schema(description = AdditionalSiteInputV7Dto.collectionDescription)
    val additionalSites: List<AdditionalSiteInputV7Dto> = emptyList(),

    @get:Schema(description = "Alternative refinement process. Absent or blank means the golden record process.")
    val process: String? = null
) : IBaseBusinessPartnerGateV7Dto
