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

import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.repository.SharingMemberRecordRepository
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * Writes the sharing member records tasks are created for.
 */
@Service
class SharingMemberRecordOperationService(
    private val sharingMemberRecordRepository: SharingMemberRecordRepository
) {

    /**
     * Persists a new sharing member record with fresh public and private ids.
     */
    fun create(isGoldenRecordCounted: Boolean?): SharingMemberRecordDb =
        sharingMemberRecordRepository.save(
            SharingMemberRecordDb(publicId = UUID.randomUUID(), privateId = UUID.randomUUID(), isGoldenRecordCounted = isGoldenRecordCounted)
        )
}
