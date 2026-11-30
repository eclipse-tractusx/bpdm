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
    name = "FieldQualityRuleV7Dto", description = "Rule for the quality level of an entity field ",
    requiredProperties = ["fieldPath", "schemaName", "country", "qualityLevel"]
)
data class FieldQualityRuleV7Dto(

    @get:Schema(description = "Path to the field")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val fieldPath: String,

    @get:Schema(description = "Schema name of the entity the field belongs to")
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val schemaName: String?,

    @get:Schema(description = "Maintained country code for which the rule is valid")
    @get:Size(max = PoolConstraintsV7.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV7.COUNTRY_CODE_PATTERN)
    val country: String,

    @get:Schema(description = "Quality level of the field")
    val qualityLevel: QualityLevelV7
)
