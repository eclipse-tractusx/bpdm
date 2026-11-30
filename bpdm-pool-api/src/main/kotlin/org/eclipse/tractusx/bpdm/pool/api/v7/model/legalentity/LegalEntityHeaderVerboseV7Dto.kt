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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseLegalEntityDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LegalEntityDescription
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata.LegalFormV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.relation.RelationVerboseV7Dto
import java.time.Instant
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = LegalEntityDescription.header,
    requiredProperties = ["bpnl", "legalName", "identifiers", "states", "relations", "currentness", "confidenceCriteria", "isParticipantData", "createdAt", "updatedAt"]
)
data class LegalEntityHeaderVerboseV7Dto(

    @get:Schema(description = LegalEntityDescription.bpnl)
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val bpnl: String,

    @get:Schema(description = LegalEntityDescription.legalName)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val legalName: String,

    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    override val legalShortName: String? = null,

    @field:JsonProperty("legalForm")
    @get:Schema(description = LegalEntityDescription.legalForm)
    val legalFormVerbose: LegalFormV7Dto? = null,

    override val identifiers: Collection<LegalEntityIdentifierVerboseV7Dto> = emptyList(),
    override val states: Collection<LegalEntityStateVerboseV7Dto> = emptyList(),

    @get:ArraySchema(arraySchema = Schema(description = LegalEntityDescription.relations))
    val relations: Collection<RelationVerboseV7Dto> = emptyList(),

    @get:Schema(description = LegalEntityDescription.currentness)
    val currentness: Instant,

    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    @get:Schema(description = "Indicates whether the legal entity is a data space participant or is managed by one.", name = "isParticipantData")
    val isParticipantData: Boolean,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant,

    @get:Schema(description = "Whether this legal entity is the ultimate owner in the ownership chain. " +
            "This flag is provided by the golden record process and persisted in the Pool. " +
            "The ultimate owner resolution logic is not implemented in this feature.")
    val ownershipUltimate: Boolean? = null,

    @get:Schema(description = "The BPNL of the ultimate owner in the ownership chain. " +
            "This field is persisted in the Pool but not resolved in this feature. " +
            "It will be populated by future features that implement ultimate owner resolution.")
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val ultimateOwnerBpnl: String? = null,

    ) : IBaseLegalEntityDto {

    @get:JsonIgnore
    override val legalForm: String?
        get() = legalFormVerbose?.technicalKey
}
