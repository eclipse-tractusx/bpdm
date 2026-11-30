/*******************************************************************************
 * Copyright (c) 2021,2024 Contributors to the Eclipse Foundation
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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner

import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size

@Schema(requiredProperties = ["legalEntityBpn", "confidenceCriteria", "states"])
data class BusinessPartnerSearchLegalEntityV7Dto(
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val legalEntityBpn: String,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val legalName: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val shortName: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val legalForm: String? = null,
    val confidenceCriteria: BusinessPartnerSearchConfidenceCriteriaV7Dto,
    val states: Collection<BusinessPartnerSearchStateV7Dto> = emptyList()
)
