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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.site

import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseSiteDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.SiteDescription
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import java.time.Instant
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = SiteDescription.header,
    requiredProperties = ["bpns", "name", "states", "isParticipantData", "bpnLegalEntity", "createdAt", "updatedAt", "confidenceCriteria", "scriptVariants", "relations"]
)
data class SiteVerboseV7Dto(

    @get:Schema(description = SiteDescription.bpns)
    @get:Pattern(regexp = PoolConstraintsV7.BPNS_PATTERN)
    val bpns: String,

    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    override val name: String,
    override val states: Collection<SiteStateVerboseV7Dto> = emptyList(),

    @get:Schema(description = "Indicates whether the legal entity the site belongs to is a data space participant or is managed by one.", name = "isParticipantData")
    val isParticipantData: Boolean,

    @get:Schema(description = SiteDescription.bpnLegalEntity)
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val bpnLegalEntity: String,

    @get:Schema(description = CommonDescription.createdAt)
    val createdAt: Instant,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant,

    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    val scriptVariants: List<SiteScriptVariantV7Dto>,

    @get:Schema(description = "Relations this site is the source or the target of")
    val relations: Collection<SiteRelationVerboseV7Dto> = emptyList()

) : IBaseSiteDto
