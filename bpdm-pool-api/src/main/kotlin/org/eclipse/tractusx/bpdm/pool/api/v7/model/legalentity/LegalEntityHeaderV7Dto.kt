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

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseLegalEntityDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.CommonDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LegalEntityDescription
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import java.time.Instant
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = LegalEntityDescription.header,
    requiredProperties = ["legalName", "confidenceCriteria", "isParticipantData"]
)
data class LegalEntityHeaderV7Dto(

    @get:Schema(description = LegalEntityDescription.legalName)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val legalName: String,

    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    override val legalShortName: String?,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    override val legalForm: String? = null,
    @get:Size(max = PoolConstraintsV7.IDENTIFIERS_MAX_SIZE)
    override val identifiers: Collection<LegalEntityIdentifierV7Dto> = emptyList(),
    override val states: Collection<LegalEntityStateV7Dto> = emptyList(),
    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    @field:JsonProperty("isParticipantData")
    @get:Schema(description = "Indicates whether the legal entity is a data space participant or is managed by one.", name = "isParticipantData")
    val isParticipantData: Boolean,

    @get:Schema(description = "Whether this legal entity is the ultimate owner in the ownership chain. " +
            "This flag is provided by the golden record process and persisted in the Pool. " +
            "The resulting ultimate owner BPNL is derived by the Pool and only returned on read.")
    val ownershipUltimate: Boolean? = null,

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant? = null

) : IBaseLegalEntityDto