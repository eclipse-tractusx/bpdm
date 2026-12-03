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

package org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask

import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep

/**
 * The batch stays within the upsert limit, and no entry belongs to an aborted task.
 */
data class RelationTaskResolveBatchParsed(
    val step: TaskStep,
    val entries: List<RelationTaskStepResultParsed>
)

sealed interface RelationTaskStepResultParsed {
    val task: RelationsGoldenRecordTaskDb

    /**
     * The business partner relations name a source and a target BPN.
     */
    data class Succeeded(
        override val task: RelationsGoldenRecordTaskDb,
        val businessPartnerRelations: BusinessPartnerRelationsRaw
    ) : RelationTaskStepResultParsed

    data class Failed(
        override val task: RelationsGoldenRecordTaskDb,
        val errors: List<RelationTaskErrorRaw>
    ) : RelationTaskStepResultParsed
}
