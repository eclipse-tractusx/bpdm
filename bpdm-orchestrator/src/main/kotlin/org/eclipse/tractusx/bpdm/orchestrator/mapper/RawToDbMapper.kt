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

package org.eclipse.tractusx.bpdm.orchestrator.mapper

import org.eclipse.tractusx.bpdm.common.model.toTimestamp
import org.eclipse.tractusx.bpdm.orchestrator.entity.*
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.*
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorRaw
import org.springframework.stereotype.Component

/**
 * Translates the task content of Raw models into the embeddables of the task entities.
 */
@Component
class RawToDbMapper {

    fun toBusinessPartner(businessPartner: BusinessPartnerRaw) =
        with(businessPartner) {
            GoldenRecordTaskDb.BusinessPartner(
                nameParts = toNameParts(businessPartner),
                identifiers = toIdentifiers(businessPartner),
                businessStates = toStates(businessPartner),
                confidences = toConfidences(businessPartner),
                addresses = toPostalAddresses(businessPartner),
                bpnReferences = toBpnReferences(businessPartner),
                legalName = legalEntity.legalName,
                legalShortName = legalEntity.legalShortName,
                siteExists = site != null,
                siteName = site?.siteName,
                legalForm = legalEntity.legalForm,
                isCatenaXMemberData = legalEntity.isParticipantData,
                owningCompany = owningCompany,
                legalEntityHasChanged = legalEntity.hasChanged,
                ownershipUltimate = legalEntity.ownershipUltimate,
                ultimateOwnerBpnl = legalEntity.ultimateOwnerBpnl,
                siteHasChanged = site?.hasChanged,
                legalEntityUpdatedAt = legalEntity.updatedAt?.toTimestamp(),
                siteUpdatedAt = site?.updatedAt?.toTimestamp(),
                legalEntityHeaderScriptVariants = toLegalEntityScriptVariants(businessPartner),
                siteHeaderScriptVariants = toSiteScriptVariants(businessPartner),
                addressScriptVariants = toAddressScriptVariants(businessPartner),
                uncategorizedScriptVariants = toUncategorizedScriptVariants(businessPartner),
                legalEntityGoldenRecordRelations = toLegalEntityGoldenRecordRelations(businessPartner),
                siteGoldenRecordRelations = toSiteGoldenRecordRelations(businessPartner),
                addressGoldenRecordRelations = toAddressGoldenRecordRelations(businessPartner),
                additionalSites = toAdditionalSites(businessPartner)
            )
        }

    fun toBusinessPartnerRelations(businessPartnerRelations: BusinessPartnerRelationsRaw) =
        with(businessPartnerRelations) {
            RelationsGoldenRecordTaskDb.BusinessPartnerRelations(
                relationType = when (relationType) {
                    RelationType.IsAlternativeHeadquarterFor -> RelationsGoldenRecordTaskDb.RelationType.IsAlternativeHeadquarterFor
                    RelationType.IsManagedBy -> RelationsGoldenRecordTaskDb.RelationType.IsManagedBy
                    RelationType.IsOwnedBy -> RelationsGoldenRecordTaskDb.RelationType.IsOwnedBy
                    RelationType.IsReplacedBy -> RelationsGoldenRecordTaskDb.RelationType.IsReplacedBy
                },
                businessPartnerSourceBpn = businessPartnerSourceBpn,
                businessPartnerTargetBpn = businessPartnerTargetBpn,
                validityPeriods = businessPartnerRelations.validityPeriods.map {
                    RelationValidityPeriod(
                        validFrom = it.validFrom,
                        validTo = it.validTo
                    )
                }.toMutableList(),
                reasonCode = reasonCode
            )
        }

    fun toTaskError(error: TaskErrorRaw) =
        TaskErrorDb(type = error.type, description = error.description)

    fun toRelationTaskError(error: RelationTaskErrorRaw) =
        RelationsTaskErrorDb(type = error.type, description = error.description)

    private fun toAdditionalSites(businessPartner: BusinessPartnerRaw) =
        businessPartner.additionalSites
            .map { AdditionalSiteDb(bpnReference = toBpnReference(it.bpnReference), siteName = it.siteName) }
            .toMutableList()

    private fun toNameParts(businessPartner: BusinessPartnerRaw) =
        mutableListOf(
            businessPartner.uncategorized.nameParts.map { NamePartDb(it, null) },
            businessPartner.nameParts.map { NamePartDb(it.name, it.type) }
        ).flatten().toMutableList()

    private fun toIdentifier(identifier: IdentifierRaw, scope: IdentifierDb.Scope) =
        with(identifier) {
            IdentifierDb(value, type, issuingBody, scope)
        }

    private fun toIdentifiers(businessPartner: BusinessPartnerRaw) =
        IdentifierDb.Scope.entries.mapNotNull { scope ->
            when (scope) {
                IdentifierDb.Scope.LegalEntity -> businessPartner.legalEntity.identifiers
                IdentifierDb.Scope.LegalAddress -> businessPartner.legalEntity.legalAddress.identifiers
                IdentifierDb.Scope.SiteMainAddress -> businessPartner.site?.siteMainAddress?.identifiers
                IdentifierDb.Scope.AdditionalAddress -> businessPartner.additionalAddress?.postalProperties?.identifiers
                IdentifierDb.Scope.Uncategorized -> businessPartner.uncategorized.identifiers
                IdentifierDb.Scope.UncategorizedAddress -> businessPartner.uncategorized.address?.postalProperties?.identifiers
            }?.map { toIdentifier(it, scope) }
        }.flatten().toMutableList()

    private fun toState(state: BusinessStateRaw, scope: BusinessStateDb.Scope) =
        with(state) {
            BusinessStateDb(validFrom?.toTimestamp(), validTo?.toTimestamp(), type, scope)
        }

    private fun toStates(businessPartner: BusinessPartnerRaw) =
        BusinessStateDb.Scope.entries.mapNotNull { scope ->
            when (scope) {
                BusinessStateDb.Scope.LegalEntity -> businessPartner.legalEntity.states
                BusinessStateDb.Scope.Site -> businessPartner.site?.states
                BusinessStateDb.Scope.LegalAddress -> businessPartner.legalEntity.legalAddress.states
                BusinessStateDb.Scope.SiteMainAddress -> businessPartner.site?.siteMainAddress?.states
                BusinessStateDb.Scope.AdditionalAddress -> businessPartner.additionalAddress?.postalProperties?.states
                BusinessStateDb.Scope.Uncategorized -> businessPartner.uncategorized.states
                BusinessStateDb.Scope.UncategorizedAddress -> businessPartner.uncategorized.address?.postalProperties?.states
            }?.map { toState(it, scope) }
        }.flatten().toMutableList()

    private fun toConfidence(confidenceCriteria: ConfidenceCriteriaRaw) =
        with(confidenceCriteria) {
            ConfidenceCriteriaDb(
                sharedByOwner,
                checkedByExternalDataSource,
                numberOfSharingMembers,
                lastConfidenceCheckAt?.toTimestamp(),
                nextConfidenceCheckAt?.toTimestamp(),
                confidenceLevel
            )
        }

    private fun toConfidences(businessPartner: BusinessPartnerRaw) =
        ConfidenceCriteriaDb.Scope.entries.mapNotNull { scope ->
            when (scope) {
                ConfidenceCriteriaDb.Scope.LegalEntity -> businessPartner.legalEntity.confidenceCriteria
                ConfidenceCriteriaDb.Scope.Site -> businessPartner.site?.confidenceCriteria
                ConfidenceCriteriaDb.Scope.LegalAddress -> businessPartner.legalEntity.legalAddress.confidenceCriteria
                ConfidenceCriteriaDb.Scope.SiteMainAddress -> businessPartner.site?.siteMainAddress?.confidenceCriteria
                ConfidenceCriteriaDb.Scope.AdditionalAddress -> businessPartner.additionalAddress?.postalProperties?.confidenceCriteria
                ConfidenceCriteriaDb.Scope.UncategorizedAddress -> businessPartner.uncategorized.address?.postalProperties?.confidenceCriteria
            }?.let { scope to toConfidence(it) }
        }.toMap().toMutableMap()

    private fun toPostalAddress(postalAddress: PostalAddressRaw) =
        with(postalAddress) {
            PostalAddressDb(
                addressName = addressName,
                physicalAddress = toPhysicalAddress(physicalAddress),
                alternativeAddress = toAlternativeAddress(alternativeAddress),
                hasChanged = hasChanged,
                updatedAt = updatedAt?.toTimestamp()
            )
        }

    private fun toPostalAddresses(businessPartner: BusinessPartnerRaw) =
        PostalAddressDb.Scope.entries.mapNotNull { scope ->
            when (scope) {
                PostalAddressDb.Scope.LegalAddress -> businessPartner.legalEntity.legalAddress
                PostalAddressDb.Scope.SiteMainAddress -> businessPartner.site?.siteMainAddress
                PostalAddressDb.Scope.AdditionalAddress -> businessPartner.additionalAddress?.postalProperties
                PostalAddressDb.Scope.UncategorizedAddress -> businessPartner.uncategorized.address?.postalProperties
            }?.let { scope to toPostalAddress(it) }
        }.toMap().toMutableMap()

    private fun toBpnReference(bpnReference: BpnReferenceRaw) =
        with(bpnReference) {
            BpnReferenceDb(
                referenceValue = referenceValue,
                desiredBpn = desiredBpn,
                referenceType = referenceType
            )
        }

    private fun toBpnReferences(businessPartner: BusinessPartnerRaw) =
        BpnReferenceDb.Scope.entries.mapNotNull { scope ->
            when (scope) {
                BpnReferenceDb.Scope.LegalEntity -> businessPartner.legalEntity.bpnReference
                BpnReferenceDb.Scope.Site -> businessPartner.site?.bpnReference
                BpnReferenceDb.Scope.LegalAddress -> businessPartner.legalEntity.legalAddress.bpnReference
                BpnReferenceDb.Scope.SiteMainAddress -> businessPartner.site?.siteMainAddress?.bpnReference
                BpnReferenceDb.Scope.AdditionalAddress -> businessPartner.additionalAddress?.postalProperties?.bpnReference
                BpnReferenceDb.Scope.UncategorizedAddress -> businessPartner.uncategorized.address?.postalProperties?.bpnReference
            }?.let { scope to toBpnReference(it) }
        }.toMap().toMutableMap()

    private fun toPhysicalAddress(physicalAddress: PhysicalAddressRaw) =
        with(physicalAddress) {
            PostalAddressDb.PhysicalAddressDb(
                geographicCoordinates = toGeoCoordinate(geographicCoordinates),
                country = country,
                administrativeAreaLevel1 = administrativeAreaLevel1,
                administrativeAreaLevel2 = administrativeAreaLevel2,
                administrativeAreaLevel3 = administrativeAreaLevel3,
                postalCode = postalCode,
                city = city,
                district = district,
                street = toStreet(street),
                companyPostalCode = companyPostalCode,
                industrialZone = industrialZone,
                building = building,
                floor = floor,
                door = door,
                taxJurisdictionCode = taxJurisdictionCode
            )
        }

    private fun toAlternativeAddress(alternativeAddress: AlternativeAddressRaw?) =
        alternativeAddress?.let {
            with(alternativeAddress) {
                PostalAddressDb.AlternativeAddress(
                    exists = true,
                    geographicCoordinates = toGeoCoordinate(geographicCoordinates),
                    country = country,
                    administrativeAreaLevel1 = administrativeAreaLevel1,
                    postalCode = postalCode,
                    city = city,
                    deliveryServiceType = deliveryServiceType,
                    deliveryServiceQualifier = deliveryServiceQualifier,
                    deliveryServiceNumber = deliveryServiceNumber
                )
            }
        } ?: PostalAddressDb.AlternativeAddress(
            exists = false,
            geographicCoordinates = PostalAddressDb.GeoCoordinate(
                longitude = null,
                latitude = null,
                altitude = null
            ),
            country = null,
            administrativeAreaLevel1 = null,
            postalCode = null,
            city = null,
            deliveryServiceType = null,
            deliveryServiceQualifier = null,
            deliveryServiceNumber = null
        )

    private fun toGeoCoordinate(geoCoordinate: GeoCoordinateRaw) =
        with(geoCoordinate) {
            PostalAddressDb.GeoCoordinate(longitude, latitude, altitude)
        }

    private fun toStreet(street: StreetRaw) =
        with(street) {
            PostalAddressDb.Street(
                name,
                houseNumber,
                houseNumberSupplement,
                milestone,
                direction,
                namePrefix,
                additionalNamePrefix,
                nameSuffix,
                additionalNameSuffix
            )
        }

    private fun toLegalEntityScriptVariants(businessPartner: BusinessPartnerRaw): MutableList<LegalEntityHeaderScriptVariantDb> {
        return businessPartner.legalEntity.scriptVariants
            .map { LegalEntityHeaderScriptVariantDb(it.scriptCode, it.legalName, it.legalShortName) }
            .toMutableList()
    }

    private fun toSiteScriptVariants(businessPartner: BusinessPartnerRaw): MutableList<SiteHeaderScriptVariantDb> {
        return businessPartner.site?.scriptVariants
            ?.map { SiteHeaderScriptVariantDb(it.scriptCode, it.siteName) }
            ?.toMutableList()
            ?: mutableListOf()
    }

    private fun toAddressScriptVariants(businessPartner: BusinessPartnerRaw): MutableList<PostalAddressScriptVariantDb> {
        return listOfNotNull(
            businessPartner.legalEntity.scriptVariants.map { toPostalAddressScriptVariant(PostalAddressDb.Scope.LegalAddress, it.scriptCode, it.legalAddress) },
            businessPartner.site?.scriptVariants?.map { toPostalAddressScriptVariant(PostalAddressDb.Scope.SiteMainAddress, it.scriptCode, it.mainAddress) },
            businessPartner.additionalAddress?.scriptVariants?.map { toPostalAddressScriptVariant(PostalAddressDb.Scope.AdditionalAddress, it.scriptCode, it.postalProperties) },
            businessPartner.uncategorized.address?.scriptVariants?.map { toPostalAddressScriptVariant(PostalAddressDb.Scope.UncategorizedAddress, it.scriptCode, it.postalProperties) }
        ).flatten().toMutableList()
    }

    private fun toUncategorizedScriptVariants(businessPartner: BusinessPartnerRaw): MutableList<UncategorizedScriptVariantDb> {
        return businessPartner.uncategorized.scriptVariants
            .flatMap { variant -> variant.nameParts.map { UncategorizedScriptVariantDb(variant.scriptCode, it) } }
            .toMutableList()
    }

    private fun toPostalAddressScriptVariant(
        scope: PostalAddressDb.Scope,
        scriptCode: String,
        postalAddressScriptVariant: PostalAddressScriptVariantRaw
    ): PostalAddressScriptVariantDb {
        return with(postalAddressScriptVariant) {
            PostalAddressScriptVariantDb(
                scope = scope,
                scriptCode = scriptCode,
                addressName = addressName,
                physicalAddress = toPhysicalAddressScriptVariant(physicalAddress),
                alternativeAddress = alternativeAddress?.let { toAlternativeAddressScriptVariant(it) }
            )
        }
    }

    private fun toPhysicalAddressScriptVariant(physicalAddressScriptVariant: PhysicalAddressScriptVariantRaw): PhysicalAddressScriptVariantDb {
        return with(physicalAddressScriptVariant) {
            PhysicalAddressScriptVariantDb(
                city = city,
                district = district,
                street = toScriptVariantStreet(street),
                industrialZone = industrialZone,
                building = building,
                floor = floor,
                door = door
            )
        }
    }

    private fun toAlternativeAddressScriptVariant(alternativeAddressScriptVariant: AlternativeAddressScriptVariantRaw): AlternativeAddressScriptVariantDb {
        return with(alternativeAddressScriptVariant) {
            AlternativeAddressScriptVariantDb(
                city = city
            )
        }
    }

    private fun toScriptVariantStreet(street: StreetScriptVariantRaw): StreetScriptVariantDb {
        return with(street) {
            StreetScriptVariantDb(
                name = name,
                direction = direction,
                namePrefix = namePrefix,
                additionalNamePrefix = additionalNamePrefix,
                nameSuffix = nameSuffix,
                additionalNameSuffix = additionalNameSuffix
            )
        }
    }

    private fun toLegalEntityGoldenRecordRelations(businessPartner: BusinessPartnerRaw): MutableList<LegalEntityGoldenRecordRelationDb> =
        businessPartner.legalEntity.goldenRecordRelations
            .map { LegalEntityGoldenRecordRelationDb(it.relationType, it.sourceBpn, it.targetBpn) }
            .toMutableList()

    private fun toSiteGoldenRecordRelations(businessPartner: BusinessPartnerRaw): MutableList<SiteGoldenRecordRelationDb> =
        businessPartner.site?.goldenRecordRelations
            .orEmpty()
            .map { SiteGoldenRecordRelationDb(it.relationType, it.sourceBpn, it.targetBpn) }
            .toMutableList()

    private fun toAddressGoldenRecordRelations(businessPartner: BusinessPartnerRaw): MutableList<AddressGoldenRecordRelationDb> =
        listOfNotNull(
            businessPartner.legalEntity.legalAddress.goldenRecordRelations.map { toAddressGoldenRecordRelation(it, AddressGoldenRecordRelationDb.Scope.LegalAddress) },
            businessPartner.site?.siteMainAddress?.goldenRecordRelations?.map { toAddressGoldenRecordRelation(it, AddressGoldenRecordRelationDb.Scope.SiteMainAddress) },
            businessPartner.additionalAddress?.postalProperties?.goldenRecordRelations?.map { toAddressGoldenRecordRelation(it, AddressGoldenRecordRelationDb.Scope.AdditionalAddress) }
        ).flatten().toMutableList()

    private fun toAddressGoldenRecordRelation(relation: AddressGoldenRecordRelationRaw, scope: AddressGoldenRecordRelationDb.Scope) =
        AddressGoldenRecordRelationDb(
            relationType = relation.relationType,
            sourceBpn = relation.sourceBpn,
            targetBpn = relation.targetBpn,
            scope = scope
        )
}
