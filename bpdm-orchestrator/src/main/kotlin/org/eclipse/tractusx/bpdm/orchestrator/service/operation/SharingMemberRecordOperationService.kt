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

package org.eclipse.tractusx.bpdm.orchestrator.service.operation

import mu.KotlinLogging
import org.eclipse.tractusx.bpdm.common.logging.PersistedChangeLogger
import org.eclipse.tractusx.bpdm.common.logging.PersistedChangeType
import org.eclipse.tractusx.bpdm.common.model.DbTimestamp
import org.eclipse.tractusx.bpdm.common.model.toTimestamp
import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.sharingmemberrecord.SharingMemberRecordUpdateParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.sharingmemberrecord.SharingMemberRecordChangeRaw
import org.eclipse.tractusx.bpdm.orchestrator.repository.SharingMemberRecordRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

/**
 * Writes the sharing member records tasks are created for.
 */
@Service
class SharingMemberRecordOperationService(
    private val sharingMemberRecordRepository: SharingMemberRecordRepository,
    private val changeLogger: PersistedChangeLogger
) {

    private val logger = KotlinLogging.logger { }

    /**
     * Persists a new sharing member record with fresh public and private ids.
     */
    fun create(isGoldenRecordCounted: Boolean?): SharingMemberRecordDb =
        sharingMemberRecordRepository.save(
            SharingMemberRecordDb(publicId = UUID.randomUUID(), privateId = UUID.randomUUID(), isGoldenRecordCounted = isGoldenRecordCounted)
        ).also { changeLogger.log(SharingMemberRecordChangeRaw(PersistedChangeType.Created, it.publicId, aspect = null)) }

    /**
     * Sets whether the record counts as a golden record, persisting it only if that changes.
     */
    fun update(update: SharingMemberRecordUpdateParsed): SharingMemberRecordDb {
        val record = update.record
        if (record.isGoldenRecordCounted == update.isGoldenRecordCounted)
            return record

        record.isGoldenRecordCounted = update.isGoldenRecordCounted
        record.updatedAt = DbTimestamp.now()
        return sharingMemberRecordRepository.save(record)
            .also { changeLogger.log(SharingMemberRecordChangeRaw(PersistedChangeType.Updated, it.publicId, SharingMemberRecordChangeRaw.Aspect.GoldenRecordCounted)) }
    }

    /**
     * Returns the requested page of sharing member records updated after the given time, oldest update first.
     *
     * The ascending order is what makes the result usable as a timestamp cursor: a consumer resuming after the last
     * entry of a page only avoids skipping records when no unread record precedes it.
     */
    fun searchUpdated(updatedAfter: Instant, pageable: Pageable): Page<SharingMemberRecordDb> {
        logger.debug { "Search for sharing member records updated after $updatedAfter, page ${pageable.pageNumber} of size ${pageable.pageSize}" }
        val pageInUpdateOrder = PageRequest.of(pageable.pageNumber, pageable.pageSize, Sort.Direction.ASC, "updatedAt")

        return sharingMemberRecordRepository.findByUpdatedAtAfter(updatedAfter.toTimestamp(), pageInUpdateOrder)
    }
}
