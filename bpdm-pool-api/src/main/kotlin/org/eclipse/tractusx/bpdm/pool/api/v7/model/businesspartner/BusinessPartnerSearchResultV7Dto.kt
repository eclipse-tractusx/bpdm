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

import io.swagger.v3.oas.annotations.media.Schema

@Schema(
    name = "BusinessPartnerSearchResultV7Dto", description = "Response of the business partner search result.",
    requiredProperties = ["identifiers", "states", "legalEntity", "address", "isParticipantData"]
)
data class BusinessPartnerSearchResultV7Dto(
    val identifiers: Collection<BusinessPartnerSearchIdentifierV7Dto> = emptyList(),
    val states: Collection<BusinessPartnerSearchStateV7Dto> = emptyList(),
    val legalEntity: BusinessPartnerSearchLegalEntityV7Dto,
    val site: BusinessPartnerSearchSiteV7Dto?,
    val address: BusinessPartnerSearchPostalAddressV7Dto,
    @get:Schema(description = "Indicates whether the legal entity the business partner belongs to is a data space participant or is managed by one.", name = "isParticipantData")
    val isParticipantData: Boolean
)
