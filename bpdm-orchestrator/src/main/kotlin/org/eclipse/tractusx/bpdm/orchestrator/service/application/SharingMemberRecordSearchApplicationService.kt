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

import org.eclipse.tractusx.bpdm.orchestrator.mapper.DbToOutputMapper
import org.eclipse.tractusx.bpdm.orchestrator.model.output.sharingmemberrecord.SharingMemberRecordRecord
import org.eclipse.tractusx.bpdm.orchestrator.service.operation.SharingMemberRecordOperationService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Searches the sharing member records by their last update.
 */
@Service
class SharingMemberRecordSearchApplicationService(
    private val sharingMemberRecordOperationService: SharingMemberRecordOperationService,
    private val dbToOutputMapper: DbToOutputMapper
) {

    /**
     * Returns the requested page of sharing member records updated after the given time, oldest update first.
     */
    @Transactional(readOnly = true)
    fun search(updatedAfter: Instant, pageable: Pageable): Page<SharingMemberRecordRecord> =
        sharingMemberRecordOperationService.searchUpdated(updatedAfter, pageable)
            .map { record -> dbToOutputMapper.toRecord(record) }
}
