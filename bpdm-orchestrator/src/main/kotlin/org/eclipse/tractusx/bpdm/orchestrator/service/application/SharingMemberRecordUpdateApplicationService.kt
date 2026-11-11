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
import org.eclipse.tractusx.bpdm.orchestrator.model.output.sharingmemberrecord.SharingMemberRecordUpdateResult
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.sharingmemberrecord.SharingMemberRecordUpdateRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.SharingMemberRecordOperationService
import org.eclipse.tractusx.bpdm.orchestrator.service.parser.SharingMemberRecordUpdateParser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Updates whether a sharing member record counts towards the golden records of its sharing member.
 */
@Service
class SharingMemberRecordUpdateApplicationService(
    private val sharingMemberRecordUpdateParser: SharingMemberRecordUpdateParser,
    private val sharingMemberRecordOperationService: SharingMemberRecordOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Applies the update to the record it names and returns the record as it stands afterwards, or every reason the
     * update is rejected.
     */
    @Transactional
    fun update(request: SharingMemberRecordUpdateRaw): SharingMemberRecordUpdateResult =
        when (val parseResult = sharingMemberRecordUpdateParser.parse(request)) {
            is ParseResult.Failure -> SharingMemberRecordUpdateResult.Rejected(parseResult.errors)
            is ParseResult.Success -> SharingMemberRecordUpdateResult.Updated(
                dbToOutputMapper.toRecord(sharingMemberRecordOperationService.update(parseResult.parsed))
            )
        }
}
