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
 * SPDX-License-IdentifierV7Dto: Apache-2.0
 ******************************************************************************/

package org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner

import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.OrchestratorConstraintsV7

data class StreetScriptVariantV7Dto(
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val name: String?,
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val direction: String?,
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val namePrefix: String?,
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val additionalNamePrefix: String?,
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val nameSuffix: String?,
    @get:Size(max = OrchestratorConstraintsV7.TEXT_MAX_LENGTH)
    val additionalNameSuffix: String?
){
    companion object{
        val empty = StreetScriptVariantV7Dto(null, null, null, null, null, null)
    }
}
