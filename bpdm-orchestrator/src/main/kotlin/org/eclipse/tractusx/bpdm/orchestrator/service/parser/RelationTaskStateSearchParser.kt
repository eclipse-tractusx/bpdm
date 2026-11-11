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

package org.eclipse.tractusx.bpdm.orchestrator.service.parser

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskStateSearchEntryParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskStateSearchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.util.toUuidOrNull
import org.springframework.stereotype.Service

/**
 * Turns loose relation task state search criteria into the form the search queries with.
 */
@Service
class RelationTaskStateSearchParser {

    /**
     * Parses every task and record id as a UUID, failing with every task id that is not one.
     */
    fun parse(request: RelationTaskStateSearchRaw): ParseResult<RelationTaskStateSearchParsed, RelationTaskStateSearchError> {
        val entries = request.entries.map { entry ->
            toUuidOrNull(entry.taskId)?.let { taskId -> RelationTaskStateSearchEntryParsed(taskId, toUuidOrNull(entry.recordId)) }
        }

        val errors = request.entries.zip(entries)
            .filter { (_, parsed) -> parsed == null }
            .map { (entry, _) -> RelationTaskStateSearchError.TaskIdMalformed(entry.taskId) }

        return if (errors.isEmpty())
            ParseResult.Success(RelationTaskStateSearchParsed(entries.filterNotNull()))
        else
            ParseResult.Failure(errors)
    }
}
