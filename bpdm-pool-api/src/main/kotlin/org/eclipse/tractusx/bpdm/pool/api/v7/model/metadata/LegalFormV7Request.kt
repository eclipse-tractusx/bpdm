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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    name = "LegalFormV7Request", description = "New legal form record to be referenced by business partners",
    requiredProperties = ["technicalKey", "name", "isActive"]
)
data class LegalFormV7Request(
    @Schema(description = "Unique key to be used for reference")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val technicalKey: String,

    @Schema(description = "Full name of the legal form")
    @get:Size(max = PoolConstraintsV7.LEGAL_FORM_NAME_MAX_LENGTH)
    val name: String,

    @Schema(description = "Transliterated name of the legal form")
    @get:Size(max = PoolConstraintsV7.LEGAL_FORM_NAME_MAX_LENGTH)
    val transliteratedName: String?,

    @Schema(description = "Comma separed list of abbreviations of the legal form name")
    @get:Size(max = PoolConstraintsV7.LEGAL_FORM_ABBREVIATIONS_MAX_LENGTH)
    val abbreviations: String?,

    @Schema(description = "Transliterated abbreviations of the legal form abbreviations")
    @get:Size(max = PoolConstraintsV7.LEGAL_FORM_ABBREVIATIONS_MAX_LENGTH)
    val transliteratedAbbreviations: String?,

    @Schema(description = "The country to which this legal form belongs to")
    @get:Size(max = PoolConstraintsV7.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV7.COUNTRY_CODE_PATTERN)
    val country: String?,

    @Schema(description = "The language of the legal form's name")
    @get:Size(max = PoolConstraintsV7.LANGUAGE_CODE_MAX_LENGTH)
    val language: String?,

    @Schema(description = "The administrative area level 1 this legal form belongs to")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val administrativeAreaLevel1: String?,

    @get:Schema(description = "Whether this legal form is considered as active according to GLEIF", name = "isActive")
    val isActive: Boolean
)
