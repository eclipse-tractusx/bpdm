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

package org.eclipse.tractusx.bpdm.orchestrator.service.operation

import org.eclipse.tractusx.bpdm.common.model.DbTimestamp
import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordIdNotValid
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.repository.SharingMemberRecordRepository
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordUpdateV7Request
import org.springframework.stereotype.Service
import java.util.*

@Service
class SharingMemberRecordOperation(
    private val sharingMemberRecordRepository: SharingMemberRecordRepository
) {

    fun updateRecord(request: SharingMemberRecordUpdateV7Request): SharingMemberRecordV7Dto {
        val uuid = toUUID(request.recordId)
        val sharingMemberRecord = sharingMemberRecordRepository.findByPrivateIdIn(setOf(uuid))
            .firstOrNull() ?: throw BpdmRecordNotFoundException(listOf(uuid))

        val hasChanges = sharingMemberRecord.isGoldenRecordCounted != request.isGoldenRecordCounted
        if (hasChanges) {
            sharingMemberRecord.isGoldenRecordCounted = request.isGoldenRecordCounted
            sharingMemberRecord.updatedAt = DbTimestamp.now()
            sharingMemberRecordRepository.save(sharingMemberRecord)
        }

        return toPrivateDto(sharingMemberRecord)
    }

    private fun toUUID(uuidString: String) =
        try {
            UUID.fromString(uuidString)
        } catch (e: IllegalArgumentException) {
            throw BpdmRecordIdNotValid(uuidString)
        }

    private fun toPrivateDto(entity: SharingMemberRecordDb): SharingMemberRecordV7Dto {
        return toDto(entity, entity.privateId.toString())
    }

    private fun toDto(entity: SharingMemberRecordDb, recordId: String): SharingMemberRecordV7Dto {
        return SharingMemberRecordV7Dto(
            recordId,
            entity.isGoldenRecordCounted,
            entity.createdAt.instant,
            entity.updatedAt.instant
        )
    }
}
