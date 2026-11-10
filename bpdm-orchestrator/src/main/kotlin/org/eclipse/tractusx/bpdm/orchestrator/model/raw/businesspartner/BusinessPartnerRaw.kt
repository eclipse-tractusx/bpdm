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

package org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner

import org.eclipse.tractusx.bpdm.common.model.BusinessStateType
import org.eclipse.tractusx.bpdm.common.model.DeliveryServiceType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.AddressGoldenRecordRelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.LegalEntityGoldenRecordRelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.SiteGoldenRecordRelationType
import java.time.Instant

data class BusinessPartnerRaw(
    val nameParts: List<NamePartRaw>,
    val owningCompany: String?,
    val uncategorized: UncategorizedPropertiesRaw,
    val legalEntity: LegalEntityRaw,
    val site: SiteRaw?,
    val additionalAddress: PostalAddressWithScriptVariantsRaw?,
    val additionalSites: List<AdditionalSiteRaw> = emptyList()
)

data class NamePartRaw(
    val name: String,
    val type: NamePartType
)

data class IdentifierRaw(
    val value: String?,
    val type: String?,
    val issuingBody: String?
)

data class BusinessStateRaw(
    val validFrom: Instant?,
    val validTo: Instant?,
    val type: BusinessStateType?
)

data class BpnReferenceRaw(
    val referenceValue: String?,
    val desiredBpn: String?,
    val referenceType: BpnReferenceType?
)

data class PostalAddressRaw(
    val bpnReference: BpnReferenceRaw,
    val addressName: String?,
    val identifiers: List<IdentifierRaw>,
    val states: List<BusinessStateRaw>,
    val confidenceCriteria: ConfidenceCriteriaRaw,
    val physicalAddress: PhysicalAddressRaw,
    val alternativeAddress: AlternativeAddressRaw?,
    val hasChanged: Boolean?,
    val goldenRecordRelations: List<AddressGoldenRecordRelationRaw> = emptyList(),
    val updatedAt: Instant? = null
)

data class PhysicalAddressRaw(
    val geographicCoordinates: GeoCoordinateRaw,
    val country: String?,
    val administrativeAreaLevel1: String?,
    val administrativeAreaLevel2: String?,
    val administrativeAreaLevel3: String?,
    val postalCode: String?,
    val city: String?,
    val district: String?,
    val street: StreetRaw,
    val companyPostalCode: String?,
    val industrialZone: String?,
    val building: String?,
    val floor: String?,
    val door: String?,
    val taxJurisdictionCode: String?
)

data class AlternativeAddressRaw(
    val geographicCoordinates: GeoCoordinateRaw,
    val country: String?,
    val administrativeAreaLevel1: String?,
    val postalCode: String?,
    val city: String?,
    val deliveryServiceType: DeliveryServiceType?,
    val deliveryServiceQualifier: String?,
    val deliveryServiceNumber: String?
)

data class GeoCoordinateRaw(
    val longitude: Double?,
    val latitude: Double?,
    val altitude: Double?
)

data class StreetRaw(
    val name: String?,
    val houseNumber: String?,
    val houseNumberSupplement: String?,
    val milestone: String?,
    val direction: String?,
    val namePrefix: String?,
    val additionalNamePrefix: String?,
    val nameSuffix: String?,
    val additionalNameSuffix: String?
)

data class ConfidenceCriteriaRaw(
    val sharedByOwner: Boolean?,
    val checkedByExternalDataSource: Boolean?,
    val numberOfSharingMembers: Int?,
    val lastConfidenceCheckAt: Instant?,
    val nextConfidenceCheckAt: Instant?,
    val confidenceLevel: Int?
)

data class PostalAddressWithScriptVariantsRaw(
    val postalProperties: PostalAddressRaw,
    val scriptVariants: List<PostalAddressScriptVariantWithScriptCodeRaw>
)

data class LegalEntityRaw(
    val bpnReference: BpnReferenceRaw,
    val legalName: String?,
    val legalShortName: String?,
    val legalForm: String?,
    val identifiers: List<IdentifierRaw>,
    val states: List<BusinessStateRaw>,
    val confidenceCriteria: ConfidenceCriteriaRaw,
    val isParticipantData: Boolean?,
    val hasChanged: Boolean?,
    val ownershipUltimate: Boolean? = null,
    val ultimateOwnerBpnl: String? = null,
    val legalAddress: PostalAddressRaw,
    val scriptVariants: List<LegalEntityScriptVariantRaw>,
    val goldenRecordRelations: List<LegalEntityGoldenRecordRelationRaw> = emptyList(),
    val updatedAt: Instant? = null
)

data class SiteRaw(
    val bpnReference: BpnReferenceRaw,
    val siteName: String?,
    val states: List<BusinessStateRaw>,
    val confidenceCriteria: ConfidenceCriteriaRaw,
    val hasChanged: Boolean?,
    val siteMainAddress: PostalAddressRaw?,
    val scriptVariants: List<SiteScriptVariantRaw>,
    val goldenRecordRelations: List<SiteGoldenRecordRelationRaw> = emptyList(),
    val updatedAt: Instant? = null
)

data class AdditionalSiteRaw(
    val bpnReference: BpnReferenceRaw,
    val siteName: String?
)

data class UncategorizedPropertiesRaw(
    val nameParts: List<String>,
    val identifiers: List<IdentifierRaw>,
    val states: List<BusinessStateRaw>,
    val address: PostalAddressWithScriptVariantsRaw?,
    val scriptVariants: List<UncategorizedScriptVariantRaw> = emptyList()
)

data class UncategorizedScriptVariantRaw(
    val scriptCode: String,
    val nameParts: List<String>
)

data class LegalEntityScriptVariantRaw(
    val scriptCode: String,
    val legalName: String?,
    val legalShortName: String?,
    val legalAddress: PostalAddressScriptVariantRaw
)

data class SiteScriptVariantRaw(
    val scriptCode: String,
    val siteName: String,
    val mainAddress: PostalAddressScriptVariantRaw
)

data class PostalAddressScriptVariantWithScriptCodeRaw(
    val scriptCode: String,
    val postalProperties: PostalAddressScriptVariantRaw
)

data class PostalAddressScriptVariantRaw(
    val addressName: String?,
    val physicalAddress: PhysicalAddressScriptVariantRaw,
    val alternativeAddress: AlternativeAddressScriptVariantRaw?
)

data class PhysicalAddressScriptVariantRaw(
    val city: String?,
    val district: String?,
    val street: StreetScriptVariantRaw,
    val industrialZone: String?,
    val building: String?,
    val floor: String?,
    val door: String?
)

data class AlternativeAddressScriptVariantRaw(
    val city: String?
)

data class StreetScriptVariantRaw(
    val name: String?,
    val direction: String?,
    val namePrefix: String?,
    val additionalNamePrefix: String?,
    val nameSuffix: String?,
    val additionalNameSuffix: String?
)

data class LegalEntityGoldenRecordRelationRaw(
    val relationType: LegalEntityGoldenRecordRelationType,
    val sourceBpn: String,
    val targetBpn: String
)

data class SiteGoldenRecordRelationRaw(
    val relationType: SiteGoldenRecordRelationType,
    val sourceBpn: String,
    val targetBpn: String
)

data class AddressGoldenRecordRelationRaw(
    val relationType: AddressGoldenRecordRelationType,
    val sourceBpn: String,
    val targetBpn: String
)
