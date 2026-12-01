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

package org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7

@Schema(
    description = "A golden record relation between legal entities, pointing from a source BPNL to a target BPNL",
    requiredProperties = ["relationType", "sourceBpn", "targetBpn"]
)
data class LegalEntityGoldenRecordRelationV7Dto(
    @Schema(description = "The type of this relation")
    val relationType: LegalEntityGoldenRecordRelationTypeV7,
    @Schema(description = "The BPNL of the source legal entity")
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val sourceBpn: String,
    @Schema(description = "The BPNL of the target legal entity")
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val targetBpn: String
)
