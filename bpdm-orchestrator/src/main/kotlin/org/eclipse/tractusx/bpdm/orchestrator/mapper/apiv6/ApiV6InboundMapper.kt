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

package org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6

import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.NamePartType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessStateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.ConfidenceCriteriaRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.GeoCoordinateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskMode
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.IdentifierRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.NamePartRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PhysicalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressWithScriptVariantsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedPropertiesRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.AlternativeAddressV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BpnReferenceTypeV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BusinessPartnerV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BusinessStateV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.ConfidenceCriteriaV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.GeoCoordinateV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.IdentifierV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.LegalEntityV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.NamePartTypeV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.NamePartV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.PhysicalAddressV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.PostalAddressV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.SiteV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.StreetV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskCreateV6Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskModeV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationV6Request
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.TaskV6Mapper.toTaskStep
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepResultV6Request
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.TaskV6Mapper.toTaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskReserveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskResultStateSearchV6Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResultStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStateSearchEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStepResultRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStateV6Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.UncategorizedPropertiesV6Dto
import org.springframework.stereotype.Component

/**
 * Translates the requests of the v6 API into Raw models.
 */
@Component
class ApiV6InboundMapper {

    fun toTaskCreateRaw(request: TaskCreateV6Request): GoldenRecordTaskCreateRaw =
        GoldenRecordTaskCreateRaw(
            mode = when (request.mode) {
                TaskModeV6.UpdateFromSharingMember -> TaskMode.UpdateFromSharingMember
                TaskModeV6.UpdateFromPool -> TaskMode.UpdateFromPool
            },
            entries = request.requests.map { entry ->
                GoldenRecordTaskCreateEntryRaw(recordId = entry.recordId, businessPartner = toBusinessPartnerRaw(entry.businessPartner))
            }
        )

    fun toTaskReserveRaw(request: TaskStepReservationV6Request): GoldenRecordTaskReserveRaw =
        GoldenRecordTaskReserveRaw(step = request.step.toTaskStep(), amount = request.amount)

    fun toTaskResolveRaw(request: TaskStepResultV6Request): GoldenRecordTaskResolveRaw =
        GoldenRecordTaskResolveRaw(
            step = request.step.toTaskStep(),
            results = request.results.map { result ->
                GoldenRecordTaskStepResultRaw(
                    taskId = result.taskId,
                    businessPartner = toBusinessPartnerRaw(result.businessPartner),
                    errors = result.errors.map { TaskErrorRaw(type = it.type.toTaskErrorType(), description = it.description) }
                )
            }
        )

    fun toTaskStateSearchRaw(request: TaskStateV6Request): GoldenRecordTaskStateSearchRaw =
        GoldenRecordTaskStateSearchRaw(
            entries = request.entries.map { GoldenRecordTaskStateSearchEntryRaw(taskId = it.taskId, recordId = it.recordId) }
        )

    fun toTaskResultStateSearchRaw(request: TaskResultStateSearchV6Request): GoldenRecordTaskResultStateSearchRaw =
        GoldenRecordTaskResultStateSearchRaw(taskIds = request.taskIds)

    private fun toBusinessPartnerRaw(businessPartner: BusinessPartnerV6Dto): BusinessPartnerRaw =
        with(businessPartner) {
            BusinessPartnerRaw(
                nameParts = nameParts.map(::toNamePartRaw),
                owningCompany = owningCompany,
                uncategorized = toUncategorizedPropertiesRaw(uncategorized),
                legalEntity = toLegalEntityRaw(legalEntity),
                site = site?.let(::toSiteRaw),
                additionalAddress = additionalAddress?.let {
                    PostalAddressWithScriptVariantsRaw(
                        postalProperties = toPostalAddressRaw(it),
                        scriptVariants = emptyList()
                    )
                },
                additionalSites = emptyList()
            )
        }

    private fun toLegalEntityRaw(legalEntity: LegalEntityV6Dto): LegalEntityRaw =
        with(legalEntity) {
            LegalEntityRaw(
                bpnReference = toBpnReferenceRaw(bpnReference),
                legalName = legalName,
                legalShortName = legalShortName,
                legalForm = legalForm,
                identifiers = identifiers.map(::toIdentifierRaw),
                states = states.map(::toBusinessStateRaw),
                confidenceCriteria = toConfidenceCriteriaRaw(confidenceCriteria),
                isParticipantData = isCatenaXMemberData,
                hasChanged = hasChanged,
                ownershipUltimate = null,
                ultimateOwnerBpnl = null,
                legalAddress = toPostalAddressRaw(legalAddress),
                scriptVariants = emptyList(),
                goldenRecordRelations = emptyList(),
                updatedAt = null
            )
        }

    private fun toNamePartRaw(namePart: NamePartV6Dto) =
        NamePartRaw(
            name = namePart.name,
            type = when (namePart.type) {
                NamePartTypeV6.LegalName -> NamePartType.LegalName
                NamePartTypeV6.ShortName -> NamePartType.ShortName
                NamePartTypeV6.LegalForm -> NamePartType.LegalForm
                NamePartTypeV6.SiteName -> NamePartType.SiteName
                NamePartTypeV6.AddressName -> NamePartType.AddressName
            }
        )

    private fun toUncategorizedPropertiesRaw(uncategorized: UncategorizedPropertiesV6Dto) =
        UncategorizedPropertiesRaw(
            nameParts = uncategorized.nameParts,
            identifiers = uncategorized.identifiers.map(::toIdentifierRaw),
            states = uncategorized.states.map(::toBusinessStateRaw),
            address = uncategorized.address?.let {
                PostalAddressWithScriptVariantsRaw(
                    postalProperties = toPostalAddressRaw(it),
                    scriptVariants = emptyList()
                )
            },
            scriptVariants = emptyList()
        )

    private fun toSiteRaw(site: SiteV6Dto) =
        SiteRaw(
            bpnReference = toBpnReferenceRaw(site.bpnReference),
            siteName = site.siteName,
            states = site.states.map(::toBusinessStateRaw),
            confidenceCriteria = toConfidenceCriteriaRaw(site.confidenceCriteria),
            hasChanged = site.hasChanged,
            siteMainAddress = site.siteMainAddress?.let(::toPostalAddressRaw),
            scriptVariants = emptyList(),
            goldenRecordRelations = emptyList(),
            updatedAt = null
        )

    private fun toIdentifierRaw(identifier: IdentifierV6Dto) =
        IdentifierRaw(
            value = identifier.value,
            type = identifier.type,
            issuingBody = identifier.issuingBody
        )

    private fun toBusinessStateRaw(state: BusinessStateV6Dto) =
        BusinessStateRaw(
            validFrom = state.validFrom,
            validTo = state.validTo,
            type = state.type
        )

    private fun toConfidenceCriteriaRaw(confidenceCriteria: ConfidenceCriteriaV6Dto) =
        ConfidenceCriteriaRaw(
            sharedByOwner = confidenceCriteria.sharedByOwner,
            checkedByExternalDataSource = confidenceCriteria.checkedByExternalDataSource,
            numberOfSharingMembers = confidenceCriteria.numberOfSharingMembers,
            lastConfidenceCheckAt = confidenceCriteria.lastConfidenceCheckAt,
            nextConfidenceCheckAt = confidenceCriteria.nextConfidenceCheckAt,
            confidenceLevel = confidenceCriteria.confidenceLevel
        )

    private fun toBpnReferenceRaw(bpnReference: org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BpnReferenceV6Dto) =
        BpnReferenceRaw(
            referenceValue = bpnReference.referenceValue,
            desiredBpn = bpnReference.desiredBpn,
            referenceType = bpnReference.referenceType?.let {
                when (it) {
                    BpnReferenceTypeV6.Bpn -> BpnReferenceType.Bpn
                    BpnReferenceTypeV6.BpnRequestIdentifier -> BpnReferenceType.BpnRequestIdentifier
                }
            }
        )

    private fun toPostalAddressRaw(postalAddress: PostalAddressV6Dto) =
        PostalAddressRaw(
            bpnReference = toBpnReferenceRaw(postalAddress.bpnReference),
            addressName = postalAddress.addressName,
            identifiers = postalAddress.identifiers.map(::toIdentifierRaw),
            states = postalAddress.states.map(::toBusinessStateRaw),
            confidenceCriteria = toConfidenceCriteriaRaw(postalAddress.confidenceCriteria),
            physicalAddress = toPhysicalAddressRaw(postalAddress.physicalAddress),
            alternativeAddress = postalAddress.alternativeAddress?.let(::toAlternativeAddressRaw),
            hasChanged = postalAddress.hasChanged,
            goldenRecordRelations = emptyList(),
            updatedAt = null
        )

    private fun toPhysicalAddressRaw(physicalAddress: PhysicalAddressV6Dto) =
        PhysicalAddressRaw(
            geographicCoordinates = toGeoCoordinateRaw(physicalAddress.geographicCoordinates),
            country = physicalAddress.country,
            administrativeAreaLevel1 = physicalAddress.administrativeAreaLevel1,
            administrativeAreaLevel2 = physicalAddress.administrativeAreaLevel2,
            administrativeAreaLevel3 = physicalAddress.administrativeAreaLevel3,
            postalCode = physicalAddress.postalCode,
            city = physicalAddress.city,
            district = physicalAddress.district,
            street = toStreetRaw(physicalAddress.street),
            companyPostalCode = physicalAddress.companyPostalCode,
            industrialZone = physicalAddress.industrialZone,
            building = physicalAddress.building,
            floor = physicalAddress.floor,
            door = physicalAddress.door,
            taxJurisdictionCode = physicalAddress.taxJurisdictionCode
        )

    private fun toAlternativeAddressRaw(alternativeAddress: AlternativeAddressV6Dto) =
        AlternativeAddressRaw(
            geographicCoordinates = toGeoCoordinateRaw(alternativeAddress.geographicCoordinates),
            country = alternativeAddress.country,
            administrativeAreaLevel1 = alternativeAddress.administrativeAreaLevel1,
            postalCode = alternativeAddress.postalCode,
            city = alternativeAddress.city,
            deliveryServiceType = alternativeAddress.deliveryServiceType,
            deliveryServiceQualifier = alternativeAddress.deliveryServiceQualifier,
            deliveryServiceNumber = alternativeAddress.deliveryServiceNumber
        )

    private fun toGeoCoordinateRaw(geoCoordinate: GeoCoordinateV6Dto) =
        GeoCoordinateRaw(
            longitude = geoCoordinate.longitude,
            latitude = geoCoordinate.latitude,
            altitude = geoCoordinate.altitude
        )

    private fun toStreetRaw(street: StreetV6Dto) =
        StreetRaw(
            name = street.name,
            houseNumber = street.houseNumber,
            houseNumberSupplement = street.houseNumberSupplement,
            milestone = street.milestone,
            direction = street.direction,
            namePrefix = street.namePrefix,
            additionalNamePrefix = street.additionalNamePrefix,
            nameSuffix = street.nameSuffix,
            additionalNameSuffix = street.additionalNameSuffix
        )
}
