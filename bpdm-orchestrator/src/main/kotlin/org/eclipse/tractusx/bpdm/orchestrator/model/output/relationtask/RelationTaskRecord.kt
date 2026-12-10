/*******************************************************************************
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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

package org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask

import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ResultState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.StepState
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep
import java.time.Instant
import java.util.UUID

data class RelationTaskRecord(
    val taskId: UUID,
    val privateRecordId: UUID,
    val businessPartnerRelations: BusinessPartnerRelationsRaw,
    val processingState: RelationTaskProcessingStateRecord
)

data class RelationTaskProcessingStateRecord(
    val resultState: ResultState,
    val step: TaskStep,
    val stepState: StepState,
    val errors: List<RelationTaskErrorRaw>,
    val createdAt: Instant,
    val modifiedAt: Instant,
    val timeout: Instant
)
