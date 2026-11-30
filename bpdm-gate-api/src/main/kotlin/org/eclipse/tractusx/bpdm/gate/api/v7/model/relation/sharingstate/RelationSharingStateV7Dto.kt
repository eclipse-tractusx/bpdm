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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.sharingstate

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7
import java.time.Instant

@Schema(requiredProperties = ["externalId", "sharingStateType", "updatedAt"])
data class RelationSharingStateV7Dto(
    @get:Schema(description = "The external identifier of the business partner for which the sharing state entry was created.")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val externalId: String,

    @get:Schema(description = "One of the sharing state types of the current sharing state.")
    val sharingStateType: RelationSharingStateTypeV7 = RelationSharingStateTypeV7.Ready,

    @get:Schema(description = "One of the sharing error codes in case the current sharing state type is \"error\". \n" +
            "* `SharingProcessError`: A general error occurred during the sharing process.\n" +
            "* `SharingTimeout`: The processing took to long to complete.\n")
    val sharingErrorCode: RelationSharingStateErrorCodeV7? = null,

    @get:Schema(description = "The error message in case the current sharing state type is \"error\".")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val sharingErrorMessage: String? = null,

    @get:Schema(description = "The orchestrator task identifier that was created")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val taskId: String?,

    @get:Schema(description = "When the sharing state last changed.")
    val updatedAt: Instant,


)
