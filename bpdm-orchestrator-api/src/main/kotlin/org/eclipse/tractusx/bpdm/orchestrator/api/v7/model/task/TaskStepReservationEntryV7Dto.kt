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

package org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task

import com.fasterxml.jackson.annotation.JsonIgnore
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.RequestWithKey
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessPartnerV7Dto

@Schema(
    description = "Task reservation entry",
    requiredProperties = ["taskId", "recordId", "businessPartner"]
)
data class TaskStepReservationEntryV7Dto(

    @get:Schema(format = OrchestratorConstraintsV7.UUID_FORMAT, description = "The identifier of the reserved task")
    val taskId: String,

    @get:Schema(format = OrchestratorConstraintsV7.UUID_FORMAT, description = "The identifier of the gate record for which this task has been created")
    val recordId: String,

    @get:Schema(description = "The business partner data to process")
    val businessPartner: BusinessPartnerV7Dto
) : RequestWithKey {
    @JsonIgnore
    override fun getRequestKey(): String {
        return taskId
    }
}
