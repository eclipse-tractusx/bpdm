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
import org.eclipse.tractusx.bpdm.orchestrator.config.ApiConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskReserveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskReserveParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskReserveRaw
import org.springframework.stereotype.Service

/**
 * Validates a request to reserve golden record tasks.
 */
@Service
class GoldenRecordTaskReserveParser(
    private val apiConfigProperties: ApiConfigProperties
) {

    /**
     * Parses the request, which is rejected if it asks for more tasks than the upsert limit allows.
     */
    fun parse(request: GoldenRecordTaskReserveRaw): ParseResult<GoldenRecordTaskReserveParsed, GoldenRecordTaskReserveError> {
        val limit = apiConfigProperties.upsertLimit
        if (request.amount > limit)
            return ParseResult.ofSingleFailure(GoldenRecordTaskReserveError.UpsertLimitExceeded(limit, request.amount))

        return ParseResult.Success(GoldenRecordTaskReserveParsed(step = request.step, amount = request.amount))
    }
}
