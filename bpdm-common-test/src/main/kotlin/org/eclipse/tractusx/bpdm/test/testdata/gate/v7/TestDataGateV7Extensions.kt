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

package org.eclipse.tractusx.bpdm.test.testdata.gate.v7

import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.BusinessPartnerStateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.GeoCoordinateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.input.BusinessPartnerInputV7Request


fun BusinessPartnerInputV7Request.withoutAlternativeAddressScriptVariants() =
    copy(scriptVariants = scriptVariants.map { it.copy(address = it.address.copy(alternativeAddress = null)) })

fun BusinessPartnerInputV7Request.withLegalEntityStates(vararg states: BusinessPartnerStateV7Dto) =
    copy(legalEntity = legalEntity.copy(states = states.toList()))

fun BusinessPartnerInputV7Request.withGeographicCoordinates(coordinate: GeoCoordinateV7Dto?) =
    copy(
        address = address.copy(
            physicalPostalAddress = address.physicalPostalAddress.copy(geographicCoordinates = coordinate),
            alternativePostalAddress = address.alternativePostalAddress?.copy(geographicCoordinates = coordinate)
        )
    )
