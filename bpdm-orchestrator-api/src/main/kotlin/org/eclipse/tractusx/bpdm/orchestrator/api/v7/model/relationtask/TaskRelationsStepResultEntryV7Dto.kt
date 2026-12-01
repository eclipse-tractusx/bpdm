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

package org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.BusinessPartnerRelationsV7Dto

@Schema(
    description = "A step result for a relations golden record task",
    requiredProperties = ["taskId", "businessPartnerRelations"]
)
data class TaskRelationsStepResultEntryV7Dto(

    @get:Schema(format = OrchestratorConstraintsV7.UUID_FORMAT, description = "The identifier of the task for which this is a result")
    val taskId: String,

    @get:Schema(description = "The actual result in form of business partner relations data. Maybe null if an error occurred during processing of this task.")
    val businessPartnerRelations: BusinessPartnerRelationsV7Dto,

    @get:ArraySchema(arraySchema = Schema(description = "Errors that occurred during processing of this task"))
    val errors: List<TaskRelationsErrorV7Dto> = emptyList()
)
