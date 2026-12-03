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
import jakarta.validation.constraints.Size
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.IBaseLegalEntityDto
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LegalEntityDescription
import org.eclipse.tractusx.bpdm.pool.api.v6.model.businesspartner.ConfidenceCriteriaV6Dto

@Schema(
    description = LegalEntityDescription.header, deprecated = true,
    requiredProperties = ["legalName", "confidenceCriteria", "isCatenaXMemberData"]
)
data class LegalEntityV6Dto(

    @get:Schema(description = LegalEntityDescription.legalName)
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val legalName: String,

    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val legalShortName: String?,
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    override val legalForm: String? = null,
    @get:Size(max = PoolConstraintsV6.IDENTIFIERS_MAX_SIZE)
    override val identifiers: Collection<LegalEntityIdentifierV6Dto> = emptyList(),
    override val states: Collection<LegalEntityStateV6Dto> = emptyList(),
    override val confidenceCriteria: ConfidenceCriteriaV6Dto,

    @get:Schema(description = "Indicates whether the legal entity is owned and thus provided by a Catena-X Member.", name = "isCatenaXMemberData")
    val isCatenaXMemberData: Boolean

) : IBaseLegalEntityDto
