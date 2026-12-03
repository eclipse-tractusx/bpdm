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

package org.eclipse.tractusx.bpdm.pool.api.v6.model.metadata

import org.eclipse.tractusx.bpdm.pool.api.v6.model.PoolConstraintsV6
import jakarta.validation.constraints.Size
import jakarta.validation.constraints.Pattern
import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.LegalFormDescription

@Schema(
    description = LegalFormDescription.header, deprecated = true,
    requiredProperties = ["technicalKey", "name", "isActive"]
)
data class LegalFormV6Dto(

    @get:Schema(description = LegalFormDescription.technicalKey)
    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val technicalKey: String,

    @get:Schema(description = LegalFormDescription.name)
    @get:Size(max = PoolConstraintsV6.LEGAL_FORM_NAME_MAX_LENGTH)
    val name: String,

    @get:Size(max = PoolConstraintsV6.LEGAL_FORM_NAME_MAX_LENGTH)
    val transliteratedName: String?,

    @get:Schema(description = LegalFormDescription.abbreviation)
    @get:Size(max = PoolConstraintsV6.LEGAL_FORM_ABBREVIATIONS_MAX_LENGTH)
    val abbreviation: String? = null,

    @get:Size(max = PoolConstraintsV6.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV6.COUNTRY_CODE_PATTERN)
    val country: String?,

    @get:Size(max = PoolConstraintsV6.LANGUAGE_CODE_MAX_LENGTH)
    val language: String?,

    @get:Size(max = PoolConstraintsV6.TEXT_MAX_LENGTH)
    val administrativeAreaLevel1: String?,

    @get:Size(max = PoolConstraintsV6.LEGAL_FORM_ABBREVIATIONS_MAX_LENGTH)
    val transliteratedAbbreviations: String?,

    @get:Schema(name = "isActive")
    val isActive: Boolean
)
