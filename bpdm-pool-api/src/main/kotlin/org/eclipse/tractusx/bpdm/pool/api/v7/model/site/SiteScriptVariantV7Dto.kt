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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.site

import io.swagger.v3.oas.annotations.media.Schema
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.PostalAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

@Schema(requiredProperties = ["scriptCode", "name", "mainAddress"])
data class SiteScriptVariantV7Dto(
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val scriptCode: String,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val name: String,
    val mainAddress: PostalAddressScriptVariantV7Dto
){
    fun toHeader(): SiteHeaderScriptVariantV7Dto{
        return SiteHeaderScriptVariantV7Dto(
            scriptCode,
            name
        )
    }
}
