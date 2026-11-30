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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7

@Schema(requiredProperties = ["relationType", "sourceBpn", "targetBpn"])
data class LegalEntityGoldenRecordRelationV7Dto(
    val relationType: LegalEntityGoldenRecordRelationTypeV7Dto,
    @get:Pattern(regexp = GateConstraintsV7.BPNL_PATTERN)
    val sourceBpn: String,
    @get:Pattern(regexp = GateConstraintsV7.BPNL_PATTERN)
    val targetBpn: String
)

enum class LegalEntityGoldenRecordRelationTypeV7Dto {
    IsAlternativeHeadquarterFor,
    IsManagedBy,
    IsOwnedBy,
    IsReplacedBy
}

@Schema(requiredProperties = ["relationType", "sourceBpn", "targetBpn"])
data class SiteGoldenRecordRelationV7Dto(
    val relationType: SiteGoldenRecordRelationTypeV7Dto,
    @get:Pattern(regexp = GateConstraintsV7.BPNS_PATTERN)
    val sourceBpn: String,
    @get:Pattern(regexp = GateConstraintsV7.BPNS_PATTERN)
    val targetBpn: String
)

enum class SiteGoldenRecordRelationTypeV7Dto {
    IsReplacedBy
}

@Schema(requiredProperties = ["relationType", "sourceBpn", "targetBpn"])
data class AddressGoldenRecordRelationV7Dto(
    val relationType: AddressGoldenRecordRelationTypeV7Dto,
    @get:Pattern(regexp = GateConstraintsV7.BPNA_PATTERN)
    val sourceBpn: String,
    @get:Pattern(regexp = GateConstraintsV7.BPNA_PATTERN)
    val targetBpn: String
)

enum class AddressGoldenRecordRelationTypeV7Dto {
    IsReplacedBy
}
