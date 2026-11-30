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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.relation

import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity.LegalEntityRelationTypeV7
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    name = "RelationVerboseV7Dto", description = "Directed relation between two business partners",
    requiredProperties = ["type", "businessPartnerSourceBpnl", "businessPartnerTargetBpnl", "validityPeriods"]
)
data class RelationVerboseV7Dto(

    @get:Schema(description = "The type of relation between the Legal Entities")
    val type: LegalEntityRelationTypeV7,

    @get:Schema(description = "BPN of partner from which the relation emerges (the source)")
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val businessPartnerSourceBpnl: String,

    @get:Schema(description = "BPN of partner to which this relation goes (the target)")
    @get:Pattern(regexp = PoolConstraintsV7.BPNL_PATTERN)
    val businessPartnerTargetBpnl: String,

    val validityPeriods: Collection<RelationValidityPeriodV7Dto>,

    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val reasonCode: String?
)
