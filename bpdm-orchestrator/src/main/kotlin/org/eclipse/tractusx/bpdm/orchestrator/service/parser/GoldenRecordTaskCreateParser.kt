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

package org.eclipse.tractusx.bpdm.orchestrator.service.parser

import org.eclipse.tractusx.bpdm.common.model.ParseResult
import org.eclipse.tractusx.bpdm.common.model.zipParseResults
import org.eclipse.tractusx.bpdm.orchestrator.config.ApiConfigProperties
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskCreateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskCreateBatchParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.task.GoldenRecordTaskCreateParsed
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.service.SharingMemberRecordResolutionService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Validates a batch of golden record tasks to create and resolves the sharing member records they are created for.
 */
@Service
@Transactional(readOnly = true)
class GoldenRecordTaskCreateParser(
    private val apiConfigProperties: ApiConfigProperties,
    private val sharingMemberRecordResolutionService: SharingMemberRecordResolutionService
) {

    /**
     * Parses the whole batch, which is rejected with the errors of every entry if any entry is invalid.
     */
    fun parse(request: GoldenRecordTaskCreateRaw): ParseResult<GoldenRecordTaskCreateBatchParsed, GoldenRecordTaskCreateError> {
        val limit = apiConfigProperties.upsertLimit
        if (request.entries.size > limit)
            return ParseResult.ofSingleFailure(GoldenRecordTaskCreateError.UpsertLimitExceeded(limit, request.entries.size))

        val entryResults = parseEntries(request.entries)
        val errors = entryResults.filterIsInstance<ParseResult.Failure<GoldenRecordTaskCreateError>>().flatMap { it.errors }
        if (errors.isNotEmpty())
            return ParseResult.Failure(errors)

        val entries = entryResults.filterIsInstance<ParseResult.Success<GoldenRecordTaskCreateParsed>>().map { it.parsed }
        return ParseResult.Success(GoldenRecordTaskCreateBatchParsed(request.mode, entries))
    }

    private fun parseEntries(entries: List<GoldenRecordTaskCreateEntryRaw>): List<ParseResult<GoldenRecordTaskCreateParsed, GoldenRecordTaskCreateError>> {
        val businessPartnerResults = entries.map { validateBusinessPartner(it.businessPartner) }
        val gateRecordResults = sharingMemberRecordResolutionService.resolveGateRecords(
            entries.map { it.recordId },
            { GoldenRecordTaskCreateError.RecordIdInvalid(it) },
            { GoldenRecordTaskCreateError.RecordNotFound(it) }
        )

        return zipParseResults(businessPartnerResults, gateRecordResults) { businessPartner, gateRecord ->
            GoldenRecordTaskCreateParsed(existingGateRecord = gateRecord, businessPartner = businessPartner)
        }
    }

    private fun validateBusinessPartner(businessPartner: BusinessPartnerRaw): ParseResult<BusinessPartnerRaw, GoldenRecordTaskCreateError> =
        if (businessPartner.additionalSites.isNotEmpty() && businessPartner.site == null)
            ParseResult.ofSingleFailure(GoldenRecordTaskCreateError.AdditionalSitesWithoutSite)
        else
            ParseResult.Success(businessPartner)
}
