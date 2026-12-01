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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.sharingstate

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.gate.api.v7.exception.BusinessPartnerSharingErrorV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7
import java.time.Instant
import java.time.LocalDateTime

@Schema(
    description = "A sharing state entry shows the progress in the sharing process and is updated each time the " +
            "progress for a business partner changes. The business partner is identified by a combination " +
            "of external ID and business partner type.\n",
    requiredProperties = ["externalId", "sharingStateType", "updatedAt"]
)
data class SharingStateV7Dto(

    @get:Schema(description = "The external identifier of the business partner for which the sharing state entry was created.")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val externalId: String,

    @get:Schema(description = "One of the sharing state types of the current sharing state.")
    val sharingStateType: SharingStateTypeV7 = SharingStateTypeV7.Initial,

    @get:Schema(description = "One of the sharing error codes in case the current sharing state type is \"error\". \n" +
            "* `NaturalPersonError`: The provided record contains natural person information.\n" +
            "* `BpnErrorNotFound`: The provided record can not be matched to a legal entity or an address.\n" +
            "* `BpnErrorTooManyOptions`: The provided record can not link to a clear legal entity.\n" +
            "* `MandatoryFieldValidationFailed`: The provided record does not fulfill mandatory validation rules.\n" +
            "* `BlacklistCountryPresent`: The provided record is part of a country that is not allowed to be processed by the GR process (example: Brazil).\n" +
            "* `UnknownSpecialCharacters`: The provided record contains unallowed special characters.")
    val sharingErrorCode: BusinessPartnerSharingErrorV7? = null,

    @get:Schema(description = "The error message in case the current sharing state type is \"error\".")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val sharingErrorMessage: String? = null,

    @get:Schema(description = "The date and time when the sharing process was started.")
    val sharingProcessStarted: LocalDateTime? = null,

    @get:Schema(description = "The orchestrator task identifier that was created")
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val taskId: String? = null,

    @get:Schema(description = "The time when the sharing state has been last updated")
    val updatedAt: Instant,

    @get:Schema(description = "The alternative refinement process this record belongs to. Absent means the golden record process.")
    val process: String? = null
)
