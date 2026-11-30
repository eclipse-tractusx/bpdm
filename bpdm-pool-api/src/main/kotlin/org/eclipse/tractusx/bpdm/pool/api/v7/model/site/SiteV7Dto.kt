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
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.LogisticAddressV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import java.time.Instant
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = SiteDescription.header,
    requiredProperties = ["name", "mainAddress", "confidenceCriteria"]
)
data class SiteV7Dto(

    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    override val name: String,
    override val states: Collection<SiteStateV7Dto> = emptyList(),

    val mainAddress: LogisticAddressV7Dto,

    override val confidenceCriteria: ConfidenceCriteriaV7Dto,

    val scriptVariants: List<SiteScriptVariantV7Dto> = emptyList(),

    @get:Schema(description = CommonDescription.updatedAt)
    val updatedAt: Instant? = null
) : IBaseSiteDto{
    fun toHeader(): SiteHeaderV7Dto{
        return SiteHeaderV7Dto(
            name,
            states,
            confidenceCriteria,
            scriptVariants.map { it.toHeader() }
        )
    }
}
