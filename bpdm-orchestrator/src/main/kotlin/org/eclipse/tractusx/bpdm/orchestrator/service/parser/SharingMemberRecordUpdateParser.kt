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
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.SharingMemberRecordUpdateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.sharingmemberrecord.SharingMemberRecordUpdateParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.sharingmemberrecord.SharingMemberRecordUpdateRaw
import org.eclipse.tractusx.bpdm.orchestrator.repository.SharingMemberRecordRepository
import org.eclipse.tractusx.bpdm.orchestrator.util.toUuidOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Validates a sharing member record update and resolves the record it names by its private id.
 */
@Service
@Transactional(readOnly = true)
class SharingMemberRecordUpdateParser(
    private val sharingMemberRecordRepository: SharingMemberRecordRepository
) {

    /**
     * Parses the update, failing if the record id is not a UUID or names no record.
     */
    fun parse(request: SharingMemberRecordUpdateRaw): ParseResult<SharingMemberRecordUpdateParsed, SharingMemberRecordUpdateError> {
        val privateId = toUuidOrNull(request.recordId)
            ?: return ParseResult.ofSingleFailure(SharingMemberRecordUpdateError.RecordIdInvalid(request.recordId))
        val record = sharingMemberRecordRepository.findByPrivateIdIn(setOf(privateId)).firstOrNull()
            ?: return ParseResult.ofSingleFailure(SharingMemberRecordUpdateError.RecordNotFound(privateId))

        return ParseResult.Success(SharingMemberRecordUpdateParsed(record, request.isGoldenRecordCounted))
    }
}
