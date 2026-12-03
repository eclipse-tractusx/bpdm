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
package org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7

import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.common.service.toPageDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordIdNotValid
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.model.output.sharingmemberrecord.SharingMemberRecordRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.SharingMemberRecordUpdateError
import org.springframework.data.domain.Page
import org.springframework.stereotype.Component

/**
 * Translates sharing member record Output models and rejections into the v7 API.
 */
@Component
class ApiV7SharingMemberRecordMapper {

    /**
     * Translates the page of sharing member records into the page the v7 search answers with, identifying each record
     * by its public id.
     */
    fun toSearchResponse(records: Page<SharingMemberRecordRecord>): PageDto<SharingMemberRecordV7Dto> =
        records.toPageDto { record ->
            SharingMemberRecordV7Dto(
                recordId = record.publicRecordId.toString(),
                isGoldenRecordCounted = record.isGoldenRecordCounted,
                createdAt = record.createdAt,
                updatedAt = record.updatedAt
            )
        }

    /**
     * Translates the updated sharing member record into the v7 update response, identifying the record by its private
     * id.
     */
    fun toUpdateResponse(record: SharingMemberRecordRecord): SharingMemberRecordV7Dto =
        SharingMemberRecordV7Dto(
            recordId = record.privateRecordId.toString(),
            isGoldenRecordCounted = record.isGoldenRecordCounted,
            createdAt = record.createdAt,
            updatedAt = record.updatedAt
        )

    /**
     * Translates the rejection of a sharing member record update into the exception the v7 API answers with.
     */
    fun toUpdateException(errors: List<SharingMemberRecordUpdateError>): RuntimeException =
        when (val error = errors.first()) {
            is SharingMemberRecordUpdateError.RecordIdInvalid -> BpdmRecordIdNotValid(error.recordId)
            is SharingMemberRecordUpdateError.RecordNotFound -> BpdmRecordNotFoundException(listOf(error.recordId))
        }
}
