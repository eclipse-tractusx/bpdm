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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.input

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.RelationDescription
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.RelationValidityPeriodDescription
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.IRelationV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationValidityPeriodV7Dto

@Schema(
    description = "A request to update the content of the given business partner relation",
    requiredProperties = ["externalId", "relationType", "businessPartnerSourceExternalId", "businessPartnerTargetExternalId"]
)
data class RelationPutV7Entry(
    @get:Schema(description = "The external identifier of the business partner relation to update")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val externalId: String,
    @get:Schema(description = "The type the relation should be")
    override val relationType: RelationTypeV7,
    @get:Schema(description = "The external identifier of the business partner from which the relation should emerge (the source)")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val businessPartnerSourceExternalId: String,
    @get:Schema(description = "The external identifier of the business partner to which the relation should point (the target)")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    override val businessPartnerTargetExternalId: String,
    @get:Schema(description = RelationDescription.reasonCode)
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val reasonCode: String?,
    @get:Schema(description = RelationValidityPeriodDescription.header)
    val validityPeriods: List<RelationValidityPeriodV7Dto> = listOf(),
): IRelationV7Dto
