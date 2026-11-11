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

package org.eclipse.tractusx.bpdm.orchestrator.service.application

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.orchestrator.mapper.DbToOutputMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskCreateResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.RelationTaskOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.RelationTaskCreateParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Creates relation tasks for the business partner relations of sharing member records.
 */
@Service
class RelationTaskCreateApplicationService(
    private val relationTaskCreateParser: RelationTaskCreateParser,
    private val relationTaskOperationService: RelationTaskOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Creates a relation task for every entry of [request] and returns them as stored, or every reason the batch is
     * rejected.
     */
    @Transactional
    fun create(request: RelationTaskCreateRaw): RelationTaskCreateResult =
        when (val parseResult = relationTaskCreateParser.parse(request)) {
            is ParseResult.Failure -> RelationTaskCreateResult.Rejected(parseResult.errors)
            is ParseResult.Success -> RelationTaskCreateResult.Created(
                relationTaskOperationService.create(parseResult.parsed).map { task -> dbToOutputMapper.toRecord(task, relationTaskOperationService.retentionEndFromCreation(task)) }
            )
        }
}
