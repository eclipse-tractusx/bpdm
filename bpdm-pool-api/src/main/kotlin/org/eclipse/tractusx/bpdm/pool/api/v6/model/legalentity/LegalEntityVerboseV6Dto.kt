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

package org.eclipse.tractusx.bpdm.pool.api.v6.model.legalentity

import org.eclipse.tractusx.bpdm.pool.api.v6.model.PoolConstraintsV6
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseLegalEntityDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LegalEntityDescription
import org.eclipse.tractusx.bpdm.pool.api.v6.model.businesspartner.ConfidenceCriteriaV6Dto
import org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata.LegalFormV6Dto
import org.eclipse.tractusx.bpdm.pool.api.v6.model.relation.RelationVerboseV6Dto
import java.time.Instant

@Schema(
    description = LegalEntityDescription.header, deprecated = true,
    requiredProperties = ["bpnl", "legalName", "identifiers", "states", "relations", "currentness", "confidenceCriteria", "isCatenaXMemberData", "createdAt", "updatedAt"]
)
data class LegalEntityVerboseV6Dto(

    @get:Schema(description = LegalEntityDescription.bpnl)
    @get:Pattern(regexp = PoolConstraintsV6.BPNL_PATTERN)
    val bpnl: String,

    @get:Schema(description = LegalEntityDescription.legalName)
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val legalName: String,

    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val legalShortName: String? = null,

    @field:JsonProperty("legalForm")
    @get:Schema(description = LegalEntityDescription.legalForm)
    val legalFormVerbose: LegalFormV6Dto? = null,

    override val identifiers: Collection<LegalEntityIdentifierVerboseV6Dto> = emptyList(),
    override val states: Collection<LegalEntityStateVerboseV6Dto> = emptyList(),

    @get:ArraySchema(arraySchema = Schema(description = LegalEntityDescription.relations))
    val relations: Collection<RelationVerboseV6Dto> = emptyList(),

    @get:Schema(description = LegalEntityDescription.currentness)
    val currentness: Instant,

    override val confidenceCriteria: ConfidenceCriteriaV6Dto,

    @get:Schema(description = "Indicates whether the legal entity is owned and thus provided by a Catena-X Member.", name = "isCatenaXMemberData")
    val isCatenaXMemberData: Boolean,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant,

    ) : IBaseLegalEntityDto {

    @get:JsonIgnore
    override val legalForm: String?
        get() = legalFormVerbose?.technicalKey
}
