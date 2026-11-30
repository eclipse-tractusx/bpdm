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
import org.eclipse.tractusx.bpdm.common.dto.openapidescription.IdentifierTypeDescription
import java.util.*
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(
    description = IdentifierTypeDescription.header,
    requiredProperties = ["technicalKey", "businessPartnerType", "name", "categories"]
)
data class IdentifierTypeV7Dto(

    @get:Schema(description = IdentifierTypeDescription.technicalKey)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val technicalKey: String,

    @get:Schema(description = IdentifierTypeDescription.businessPartnerType)
    val businessPartnerType: IdentifierBusinessPartnerTypeV7,

    @get:Schema(description = IdentifierTypeDescription.name)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val name: String,

    @get:Schema(description = IdentifierTypeDescription.abbreviation)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val abbreviation: String?,

    @get:Schema(description = IdentifierTypeDescription.transliteratedName)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val transliteratedName: String?,

    @get:Schema(description = IdentifierTypeDescription.transliteratedAbbreviation)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val transliteratedAbbreviation: String?,

    @get:Schema(description = IdentifierTypeDescription.format)
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val format: String?,

    @get:Schema(description = IdentifierTypeDescription.categories)
    val categories: SortedSet<IdentifierTypeCategoryV7>,

    @get:Schema(description = IdentifierTypeDescription.details)
    val details: Collection<IdentifierTypeDetailV7Dto> = listOf()
)
