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
import org.eclipse.tractusx.bpdm.common.model.errorsOrEmpty
import org.eclipse.tractusx.bpdm.common.model.parsedOrNull
import org.eclipse.tractusx.bpdm.orchestrator.config.ApiConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.RelationTaskCreateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskCreateBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.relationtask.RelationTaskCreateParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.SharingMemberRecordResolutionService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Validates a batch of relation tasks to create and resolves the sharing member records they are created for.
 */
@Service
@Transactional(readOnly = true)
class RelationTaskCreateParser(
    private val apiConfigProperties: ApiConfigProperties,
    private val sharingMemberRecordResolutionService: SharingMemberRecordResolutionService
) {

    /**
     * Parses the whole batch, which is rejected with the errors of every entry if any entry is invalid.
     */
    fun parse(request: RelationTaskCreateRaw): ParseResult<RelationTaskCreateBatchParsed, RelationTaskCreateError> {
        val limit = apiConfigProperties.upsertLimit
        if (request.entries.size > limit)
            return ParseResult.ofSingleFailure(RelationTaskCreateError.UpsertLimitExceeded(limit, request.entries.size))

        val gateRecordResults = sharingMemberRecordResolutionService.resolveGateRecords(
            request.entries.map { it.recordId },
            { RelationTaskCreateError.RecordIdInvalid(it) },
            { RelationTaskCreateError.RecordNotFound(it) }
        )
        val errors = gateRecordResults.flatMap { it.errorsOrEmpty() }
        if (errors.isNotEmpty())
            return ParseResult.Failure(errors)

        val entries = request.entries.zip(gateRecordResults) { entry, gateRecordResult ->
            RelationTaskCreateParsed(existingGateRecord = gateRecordResult.parsedOrNull(), businessPartnerRelations = entry.businessPartnerRelations)
        }
        return ParseResult.Success(RelationTaskCreateBatchParsed(request.mode, entries))
    }
}
