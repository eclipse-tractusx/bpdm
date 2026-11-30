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

package org.eclipse.tractusx.bpdm.gate.api.v6.model.changelog

import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.PositiveOrZero
import org.eclipse.tractusx.bpdm.gate.api.v6.exception.ChangeLogOutputErrorV6
import org.eclipse.tractusx.bpdm.gate.api.v6.model.error.ErrorInfoV6


@Schema(
    description = "Paginated collection of results",
    requiredProperties = ["totalElements", "totalPages", "page", "contentSize", "content", "invalidEntries", "errors"]
)
data class PageChangeLogV6Dto<T>(

    @get:Schema(description = "Total number of all results in all pages")
    @get:PositiveOrZero
    val totalElements: Long,

    @get:Schema(description = "Total number pages")
    @get:PositiveOrZero
    val totalPages: Int,

    @get:Schema(description = "Current page number")
    @get:PositiveOrZero
    val page: Int,

    @get:Schema(description = "Number of results in the page")
    @get:PositiveOrZero
    val contentSize: Int,

    @get:ArraySchema(arraySchema = Schema(description = "Collection of results in the page"))
    val content: Collection<T>,

    @get:Schema(
        description = "Deprecated: always 0, since unknown external IDs are ignored by the search.",
        deprecated = true
    )
    val invalidEntries: Int,

    @get:Schema(
        description = "Deprecated: always empty, since unknown external IDs are ignored by the search.",
        deprecated = true
    )
    val errors: Collection<ErrorInfoV6<ChangeLogOutputErrorV6>>,
)
