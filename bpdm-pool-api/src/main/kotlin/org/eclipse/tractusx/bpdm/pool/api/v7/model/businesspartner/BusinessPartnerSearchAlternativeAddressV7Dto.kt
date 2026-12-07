/*******************************************************************************
 * Copyright (c) 2021,2024 Contributors to the Eclipse Foundation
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

package org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner

import org.eclipse.tractusx.bpdm.common.model.DeliveryServiceType
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.GeoCoordinateV7Dto
import jakarta.validation.constraints.Pattern
import org.eclipse.tractusx.bpdm.pool.api.v7.model.PoolConstraintsV7
import jakarta.validation.constraints.Size

data class BusinessPartnerSearchAlternativeAddressV7Dto(
    val geographicCoordinates: GeoCoordinateV7Dto? = null,
    @get:Size(max = PoolConstraintsV7.COUNTRY_CODE_MAX_LENGTH)
    @get:Pattern(regexp = PoolConstraintsV7.COUNTRY_CODE_PATTERN)
    val country: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val administrativeAreaLevel1: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val postalCode: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val city: String? = null,
    val deliveryServiceType: DeliveryServiceType? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val deliveryServiceQualifier: String? = null,
    @get:Size(max = PoolConstraintsV7.TEXT_MAX_LENGTH)
    val deliveryServiceNumber: String? = null
)
