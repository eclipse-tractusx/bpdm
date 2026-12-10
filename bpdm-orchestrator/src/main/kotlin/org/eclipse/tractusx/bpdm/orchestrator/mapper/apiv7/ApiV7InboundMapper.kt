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

package org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7

import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.BusinessPartnerRelationsV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskCreateRelationsV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskCreateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepResultV7Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskReserveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskReserveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskStepResultRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepResultV7Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResolveRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskResultStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStateSearchEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskStepResultRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toTaskStep
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.sharingmemberrecord.SharingMemberRecordUpdateRaw
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordUpdateV7Request
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationValidityPeriodRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.GoldenRecordTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toTaskMode
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskCreateEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskCreateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskStateSearchEntryRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskResultStateSearchRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AddressGoldenRecordRelationRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AdditionalSiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessStateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.ConfidenceCriteriaRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.GeoCoordinateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.IdentifierRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityGoldenRecordRelationRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.NamePartRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PhysicalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PhysicalAddressScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressScriptVariantWithScriptCodeRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressWithScriptVariantsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteGoldenRecordRelationRaw
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toBpnReferenceType
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toNamePartType
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toRelationType
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toRelationTaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toTaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedPropertiesRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedScriptVariantRaw
import org.springframework.stereotype.Component
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.AddressGoldenRecordRelationV7Dto as AddressGoldenRecordRelationDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AdditionalSiteV7Dto as AdditionalSiteDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AlternativeAddressV7Dto as AlternativeAddressDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AlternativeAddressScriptVariantV7Dto as AlternativeAddressScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessPartnerV7Dto as BusinessPartnerDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessStateV7Dto as BusinessStateDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BpnReferenceV7Dto as BpnReferenceDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto as ConfidenceCriteriaDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.GeoCoordinateV7Dto as GeoCoordinateDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.IdentifierV7Dto as IdentifierDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.LegalEntityV7Dto as LegalEntityDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.LegalEntityGoldenRecordRelationV7Dto as LegalEntityGoldenRecordRelationDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.LegalEntityScriptVariantV7Dto as LegalEntityScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.NamePartV7Dto as NamePartDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PhysicalAddressV7Dto as PhysicalAddressDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PhysicalAddressScriptVariantV7Dto as PhysicalAddressScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressV7Dto as PostalAddressDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressScriptVariantV7Dto as PostalAddressScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressScriptVariantWithScriptCodeV7Dto as PostalAddressScriptVariantWithScriptCodeDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressWithScriptVariantsV7Dto as PostalAddressWithScriptVariantsDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.SiteV7Dto as SiteDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.SiteGoldenRecordRelationV7Dto as SiteGoldenRecordRelationDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.SiteScriptVariantV7Dto as SiteScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.StreetV7Dto as StreetDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.StreetScriptVariantV7Dto as StreetScriptVariantDto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.UncategorizedPropertiesV7Dto as UncategorizedPropertiesDto

/**
 * Translates the requests of the v7 API into Raw models.
 */
@Component
class ApiV7InboundMapper {

    fun toTaskCreateRaw(request: TaskCreateV7Request): GoldenRecordTaskCreateRaw =
        GoldenRecordTaskCreateRaw(
            mode = request.mode.toTaskMode(),
            entries = request.requests.map { entry ->
                GoldenRecordTaskCreateEntryRaw(recordId = entry.recordId, businessPartner = toBusinessPartnerRaw(entry.businessPartner))
            }
        )

    fun toTaskReserveRaw(request: TaskStepReservationV7Request): GoldenRecordTaskReserveRaw =
        GoldenRecordTaskReserveRaw(step = request.step.toTaskStep(), amount = request.amount)

    fun toTaskResolveRaw(request: TaskStepResultV7Request): GoldenRecordTaskResolveRaw =
        GoldenRecordTaskResolveRaw(
            step = request.step.toTaskStep(),
            results = request.results.map { result ->
                GoldenRecordTaskStepResultRaw(
                    taskId = result.taskId,
                    businessPartner = toBusinessPartnerRaw(result.businessPartner),
                    errors = result.errors.map(::toTaskErrorRaw)
                )
            }
        )

    fun toTaskStateSearchRaw(request: TaskStateV7Request): GoldenRecordTaskStateSearchRaw =
        GoldenRecordTaskStateSearchRaw(
            entries = request.entries.map { GoldenRecordTaskStateSearchEntryRaw(taskId = it.taskId, recordId = it.recordId) }
        )

    fun toTaskResultStateSearchRaw(request: TaskResultStateSearchV7Request): GoldenRecordTaskResultStateSearchRaw =
        GoldenRecordTaskResultStateSearchRaw(taskIds = request.taskIds)

    fun toRelationTaskStateSearchRaw(request: TaskStateV7Request): RelationTaskStateSearchRaw =
        RelationTaskStateSearchRaw(
            entries = request.entries.map { RelationTaskStateSearchEntryRaw(taskId = it.taskId, recordId = it.recordId) }
        )

    fun toRelationTaskResultStateSearchRaw(request: TaskResultStateSearchV7Request): RelationTaskResultStateSearchRaw =
        RelationTaskResultStateSearchRaw(taskIds = request.taskIds)

    fun toRelationTaskReserveRaw(request: TaskStepReservationV7Request): RelationTaskReserveRaw =
        RelationTaskReserveRaw(step = request.step.toTaskStep(), amount = request.amount)

    fun toRelationTaskResolveRaw(request: TaskRelationsStepResultV7Request): RelationTaskResolveRaw =
        RelationTaskResolveRaw(
            step = request.step.toTaskStep(),
            results = request.results.map { result ->
                RelationTaskStepResultRaw(
                    taskId = result.taskId,
                    businessPartnerRelations = toBusinessPartnerRelationsRaw(result.businessPartnerRelations),
                    errors = result.errors.map(::toRelationTaskErrorRaw)
                )
            }
        )

    fun toRelationTaskCreateRaw(request: TaskCreateRelationsV7Request): RelationTaskCreateRaw =
        RelationTaskCreateRaw(
            mode = request.mode.toTaskMode(),
            entries = request.requests.map { entry ->
                RelationTaskCreateEntryRaw(
                    recordId = entry.recordId,
                    businessPartnerRelations = toBusinessPartnerRelationsRaw(entry.businessPartnerRelations)
                )
            }
        )

    fun toSharingMemberRecordUpdateRaw(request: SharingMemberRecordUpdateV7Request): SharingMemberRecordUpdateRaw =
        SharingMemberRecordUpdateRaw(recordId = request.recordId, isGoldenRecordCounted = request.isGoldenRecordCounted)

    fun toBusinessPartnerRelationsRaw(businessPartnerRelations: BusinessPartnerRelationsV7Dto): BusinessPartnerRelationsRaw =
        with(businessPartnerRelations) {
            BusinessPartnerRelationsRaw(
                relationType = when (relationType) {
                    RelationTypeV7.IsAlternativeHeadquarterFor -> RelationType.IsAlternativeHeadquarterFor
                    RelationTypeV7.IsManagedBy -> RelationType.IsManagedBy
                    RelationTypeV7.IsOwnedBy -> RelationType.IsOwnedBy
                    RelationTypeV7.IsReplacedBy -> RelationType.IsReplacedBy
                },
                businessPartnerSourceBpn = businessPartnerSourceBpn,
                businessPartnerTargetBpn = businessPartnerTargetBpn,
                validityPeriods = validityPeriods.map { validityPeriod ->
                    RelationValidityPeriodRaw(
                        validFrom = validityPeriod.validFrom,
                        validTo = validityPeriod.validTo
                    )
                },
                reasonCode = reasonCode
            )
        }

    fun toTaskErrorRaw(error: TaskErrorV7Dto) =
        TaskErrorRaw(type = error.type.toTaskErrorType(), description = error.description)

    fun toRelationTaskErrorRaw(error: TaskRelationsErrorV7Dto) =
        RelationTaskErrorRaw(type = error.type.toRelationTaskErrorType(), description = error.description)

    fun toBusinessPartnerRaw(businessPartner: BusinessPartnerDto) =
        BusinessPartnerRaw(
            nameParts = businessPartner.nameParts.map(::toNamePartRaw),
            owningCompany = businessPartner.owningCompany,
            uncategorized = toUncategorizedPropertiesRaw(businessPartner.uncategorized),
            legalEntity = toLegalEntityRaw(businessPartner.legalEntity),
            site = businessPartner.site?.let(::toSiteRaw),
            additionalAddress = businessPartner.additionalAddress?.let(::toPostalAddressWithScriptVariantsRaw),
            additionalSites = businessPartner.additionalSites.map(::toAdditionalSiteRaw)
        )

    fun toNamePartRaw(namePart: NamePartDto) =
        NamePartRaw(
            name = namePart.name,
            type = namePart.type.toNamePartType()
        )

    fun toIdentifierRaw(identifier: IdentifierDto) =
        IdentifierRaw(
            value = identifier.value,
            type = identifier.type,
            issuingBody = identifier.issuingBody
        )

    fun toBusinessStateRaw(state: BusinessStateDto) =
        BusinessStateRaw(
            validFrom = state.validFrom,
            validTo = state.validTo,
            type = state.type
        )

    fun toBpnReferenceRaw(bpnReference: BpnReferenceDto) =
        BpnReferenceRaw(
            referenceValue = bpnReference.referenceValue,
            desiredBpn = bpnReference.desiredBpn,
            referenceType = bpnReference.referenceType?.toBpnReferenceType()
        )

    fun toPostalAddressRaw(postalAddress: PostalAddressDto) =
        PostalAddressRaw(
            bpnReference = toBpnReferenceRaw(postalAddress.bpnReference),
            addressName = postalAddress.addressName,
            identifiers = postalAddress.identifiers.map(::toIdentifierRaw),
            states = postalAddress.states.map(::toBusinessStateRaw),
            confidenceCriteria = toConfidenceCriteriaRaw(postalAddress.confidenceCriteria),
            physicalAddress = toPhysicalAddressRaw(postalAddress.physicalAddress),
            alternativeAddress = postalAddress.alternativeAddress?.let(::toAlternativeAddressRaw),
            hasChanged = postalAddress.hasChanged,
            goldenRecordRelations = postalAddress.goldenRecordRelations.map(::toAddressGoldenRecordRelationRaw),
            updatedAt = postalAddress.updatedAt
        )

    fun toPhysicalAddressRaw(physicalAddress: PhysicalAddressDto) =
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

    fun toAlternativeAddressRaw(alternativeAddress: AlternativeAddressDto) =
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

    fun toGeoCoordinateRaw(geoCoordinate: GeoCoordinateDto) =
        GeoCoordinateRaw(
            longitude = geoCoordinate.longitude,
            latitude = geoCoordinate.latitude,
            altitude = geoCoordinate.altitude
        )

    fun toStreetRaw(street: StreetDto) =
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

    fun toConfidenceCriteriaRaw(confidenceCriteria: ConfidenceCriteriaDto) =
        ConfidenceCriteriaRaw(
            sharedByOwner = confidenceCriteria.sharedByOwner,
            checkedByExternalDataSource = confidenceCriteria.checkedByExternalDataSource,
            numberOfSharingMembers = confidenceCriteria.numberOfSharingMembers,
            lastConfidenceCheckAt = confidenceCriteria.lastConfidenceCheckAt,
            nextConfidenceCheckAt = confidenceCriteria.nextConfidenceCheckAt,
            confidenceLevel = confidenceCriteria.confidenceLevel
        )

    fun toPostalAddressWithScriptVariantsRaw(address: PostalAddressWithScriptVariantsDto) =
        PostalAddressWithScriptVariantsRaw(
            postalProperties = toPostalAddressRaw(address.postalProperties),
            scriptVariants = address.scriptVariants.map(::toPostalAddressScriptVariantWithScriptCodeRaw)
        )

    fun toLegalEntityRaw(legalEntity: LegalEntityDto) =
        LegalEntityRaw(
            bpnReference = toBpnReferenceRaw(legalEntity.bpnReference),
            legalName = legalEntity.legalName,
            legalShortName = legalEntity.legalShortName,
            legalForm = legalEntity.legalForm,
            identifiers = legalEntity.identifiers.map(::toIdentifierRaw),
            states = legalEntity.states.map(::toBusinessStateRaw),
            confidenceCriteria = toConfidenceCriteriaRaw(legalEntity.confidenceCriteria),
            isParticipantData = legalEntity.isParticipantData,
            hasChanged = legalEntity.hasChanged,
            ownershipUltimate = legalEntity.ownershipUltimate,
            ultimateOwnerBpnl = legalEntity.ultimateOwnerBpnl,
            legalAddress = toPostalAddressRaw(legalEntity.legalAddress),
            scriptVariants = legalEntity.scriptVariants.map(::toLegalEntityScriptVariantRaw),
            goldenRecordRelations = legalEntity.goldenRecordRelations.map(::toLegalEntityGoldenRecordRelationRaw),
            updatedAt = legalEntity.updatedAt
        )

    fun toSiteRaw(site: SiteDto) =
        SiteRaw(
            bpnReference = toBpnReferenceRaw(site.bpnReference),
            siteName = site.siteName,
            states = site.states.map(::toBusinessStateRaw),
            confidenceCriteria = toConfidenceCriteriaRaw(site.confidenceCriteria),
            hasChanged = site.hasChanged,
            siteMainAddress = site.siteMainAddress?.let(::toPostalAddressRaw),
            scriptVariants = site.scriptVariants.map(::toSiteScriptVariantRaw),
            goldenRecordRelations = site.goldenRecordRelations.map(::toSiteGoldenRecordRelationRaw),
            updatedAt = site.updatedAt
        )

    fun toAdditionalSiteRaw(site: AdditionalSiteDto) =
        AdditionalSiteRaw(
            bpnReference = toBpnReferenceRaw(site.bpnReference),
            siteName = site.siteName
        )

    fun toUncategorizedPropertiesRaw(uncategorized: UncategorizedPropertiesDto) =
        UncategorizedPropertiesRaw(
            nameParts = uncategorized.nameParts,
            identifiers = uncategorized.identifiers.map(::toIdentifierRaw),
            states = uncategorized.states.map(::toBusinessStateRaw),
            address = uncategorized.address?.let(::toPostalAddressWithScriptVariantsRaw),
            scriptVariants = uncategorized.scriptVariants.map { UncategorizedScriptVariantRaw(it.scriptCode, it.nameParts) }
        )

    fun toLegalEntityScriptVariantRaw(scriptVariant: LegalEntityScriptVariantDto) =
        LegalEntityScriptVariantRaw(
            scriptCode = scriptVariant.scriptCode,
            legalName = scriptVariant.legalName,
            legalShortName = scriptVariant.legalShortName,
            legalAddress = toPostalAddressScriptVariantRaw(scriptVariant.legalAddress)
        )

    fun toSiteScriptVariantRaw(scriptVariant: SiteScriptVariantDto) =
        SiteScriptVariantRaw(
            scriptCode = scriptVariant.scriptCode,
            siteName = scriptVariant.siteName,
            mainAddress = toPostalAddressScriptVariantRaw(scriptVariant.mainAddress)
        )

    fun toPostalAddressScriptVariantWithScriptCodeRaw(scriptVariant: PostalAddressScriptVariantWithScriptCodeDto) =
        PostalAddressScriptVariantWithScriptCodeRaw(
            scriptCode = scriptVariant.scriptCode,
            postalProperties = toPostalAddressScriptVariantRaw(scriptVariant.postalProperties)
        )

    fun toPostalAddressScriptVariantRaw(scriptVariant: PostalAddressScriptVariantDto) =
        PostalAddressScriptVariantRaw(
            addressName = scriptVariant.addressName,
            physicalAddress = toPhysicalAddressScriptVariantRaw(scriptVariant.physicalAddress),
            alternativeAddress = scriptVariant.alternativeAddress?.let(::toAlternativeAddressScriptVariantRaw)
        )

    fun toPhysicalAddressScriptVariantRaw(scriptVariant: PhysicalAddressScriptVariantDto) =
        PhysicalAddressScriptVariantRaw(
            city = scriptVariant.city,
            district = scriptVariant.district,
            street = toStreetScriptVariantRaw(scriptVariant.street),
            industrialZone = scriptVariant.industrialZone,
            building = scriptVariant.building,
            floor = scriptVariant.floor,
            door = scriptVariant.door
        )

    fun toAlternativeAddressScriptVariantRaw(scriptVariant: AlternativeAddressScriptVariantDto) =
        AlternativeAddressScriptVariantRaw(
            city = scriptVariant.city
        )

    fun toStreetScriptVariantRaw(scriptVariant: StreetScriptVariantDto) =
        StreetScriptVariantRaw(
            name = scriptVariant.name,
            direction = scriptVariant.direction,
            namePrefix = scriptVariant.namePrefix,
            additionalNamePrefix = scriptVariant.additionalNamePrefix,
            nameSuffix = scriptVariant.nameSuffix,
            additionalNameSuffix = scriptVariant.additionalNameSuffix
        )

    fun toLegalEntityGoldenRecordRelationRaw(relation: LegalEntityGoldenRecordRelationDto) =
        LegalEntityGoldenRecordRelationRaw(
            relationType = relation.relationType.toRelationType(),
            sourceBpn = relation.sourceBpn,
            targetBpn = relation.targetBpn
        )

    fun toSiteGoldenRecordRelationRaw(relation: SiteGoldenRecordRelationDto) =
        SiteGoldenRecordRelationRaw(
            relationType = relation.relationType.toRelationType(),
            sourceBpn = relation.sourceBpn,
            targetBpn = relation.targetBpn
        )

    fun toAddressGoldenRecordRelationRaw(relation: AddressGoldenRecordRelationDto) =
        AddressGoldenRecordRelationRaw(
            relationType = relation.relationType.toRelationType(),
            sourceBpn = relation.sourceBpn,
            targetBpn = relation.targetBpn
        )
}
