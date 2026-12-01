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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner

import jakarta.validation.constraints.Size
import org.eclipse.tractusx.bpdm.gate.api.v7.model.GateConstraintsV7

data class PhysicalAddressScriptVariantV7Dto(
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val city: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val district: String? = null,
    val street: StreetScriptVariantV7Dto = StreetScriptVariantV7Dto(),
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val industrialZone: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val building: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val floor: String? = null,
    @get:Size(max = GateConstraintsV7.TEXT_MAX_LENGTH)
    val door: String? = null,
)