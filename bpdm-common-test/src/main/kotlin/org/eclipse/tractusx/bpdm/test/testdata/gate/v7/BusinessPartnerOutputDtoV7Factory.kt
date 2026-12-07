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

import org.eclipse.tractusx.bpdm.common.dto.AddressType
import org.eclipse.tractusx.bpdm.common.dto.GeoCoordinateDto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.GeoCoordinateV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.*
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.input.BusinessPartnerInputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output.*
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.AlternativePostalAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.LogisticAddressInvariantVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.LogisticAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.LogisticAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.PhysicalPostalAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.address.PostalAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity.LegalEntityHeaderVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity.LegalEntityScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.legalentity.LegalEntityWithLegalAddressVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteRelationTypeV7
import org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteVerboseV7Dto
import org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteWithMainAddressVerboseV7Dto
import java.time.Instant

class BusinessPartnerOutputDtoV7Factory {

    /** Builds a provider request without BPNs or confidence criteria. */
    fun alternativeRequest(input: BusinessPartnerInputV7Dto, process: String, seed: String = input.externalId) =
        BusinessPartnerOutputV7Request(
            externalId = input.externalId,
            process = process,
            nameParts = listOf(seed),
            legalEntity = LegalEntityRepresentationOutputV7Request(legalName = seed),
            site = SiteRepresentationOutputV7Request(name = "$seed site"),
            address = AddressComponentOutputV7Request(name = "$seed address")
        )

    /** Builds the expected response to [request]; persistence timestamps are compared separately. */
    fun fromAlternativeRequest(request: BusinessPartnerOutputV7Request) =
        BusinessPartnerOutputV7Dto(
            externalId = request.externalId,
            process = request.process,
            nameParts = request.nameParts,
            identifiers = request.identifiers,
            states = request.states,
            roles = request.roles,
            isOwnCompanyData = request.isOwnCompanyData,
            legalEntity = with(request.legalEntity) {
                LegalEntityRepresentationOutputV7Dto(
                    legalEntityBpn = legalEntityBpn, legalName = legalName, shortName = shortName, legalForm = legalForm,
                    confidenceCriteria = confidenceCriteria, ownershipUltimate = ownershipUltimate, ultimateOwnerBpnl = ultimateOwnerBpnl,
                    states = states, updatedAt = updatedAt ?: Instant.EPOCH
                )
            },
            site = request.site?.let {
                SiteRepresentationOutputV7Dto(it.siteBpn, it.name, it.confidenceCriteria, it.states, updatedAt = it.updatedAt ?: Instant.EPOCH)
            },
            address = with(request.address) {
                AddressComponentOutputV7Dto(
                    addressBpn = addressBpn, name = name, addressType = addressType, physicalPostalAddress = physicalPostalAddress,
                    alternativePostalAddress = alternativePostalAddress ?: AlternativePostalAddressV7Dto(),
                    confidenceCriteria = confidenceCriteria, states = states, identifiers = identifiers, updatedAt = updatedAt ?: Instant.EPOCH
                )
            },
            externalSequenceTimestamp = request.externalSequenceTimestamp,
            scriptVariants = request.scriptVariants,
            additionalSites = request.additionalSites,
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )

    fun fromLegalEntity(input: BusinessPartnerInputV7Dto, legalEntity: LegalEntityWithLegalAddressVerboseV7Dto): BusinessPartnerOutputV7Dto{
        return BusinessPartnerOutputV7Dto(
            externalId = input.externalId,
            nameParts = input.nameParts,
            identifiers = legalEntity.header.identifiers.map { BusinessPartnerIdentifierV7Dto(it.type, it.value, it.issuingBody) },
            states = legalEntity.header.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            roles = input.roles,
            isOwnCompanyData = input.isOwnCompanyData,
            legalEntity = buildLegalEntityRepresentation(legalEntity.header),
            site = null,
            address = buildAddressRepresentation(legalEntity.legalAddress, AddressType.LegalAddress),
            externalSequenceTimestamp = null,
            scriptVariants = run {
                val leByCode = legalEntity.scriptVariants.associateBy { it.scriptCode }
                (leByCode.keys + input.scriptVariants.map { it.scriptCode }).map { code -> buildLegalEntityScriptVariant(code, leByCode[code], nameParts = input.namePartsOf(code)) }
            },
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )
    }

    fun fromLegalEntityOnSite(input: BusinessPartnerInputV7Dto, legalEntity: LegalEntityWithLegalAddressVerboseV7Dto, site: SiteWithMainAddressVerboseV7Dto): BusinessPartnerOutputV7Dto{
        return BusinessPartnerOutputV7Dto(
            externalId = input.externalId,
            nameParts = input.nameParts,
            identifiers = legalEntity.header.identifiers.map { BusinessPartnerIdentifierV7Dto(it.type, it.value, it.issuingBody) },
            states = legalEntity.header.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            roles = input.roles,
            isOwnCompanyData = input.isOwnCompanyData,
            legalEntity = buildLegalEntityRepresentation(legalEntity.header),
            site = buildSiteRepresentation(site.site),
            address = buildAddressRepresentation(legalEntity.legalAddress, AddressType.LegalAndSiteMainAddress),
            externalSequenceTimestamp = null,
            scriptVariants = run {
                val leByCode = legalEntity.scriptVariants.associateBy { it.scriptCode }
                val siteByCode = site.site.scriptVariants.associateBy { it.scriptCode }
                (leByCode.keys + siteByCode.keys + input.scriptVariants.map { it.scriptCode }).map { code -> buildLegalEntityScriptVariant(code, leByCode[code], siteByCode[code], input.namePartsOf(code)) }
            },
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )
    }

    fun fromSite(input: BusinessPartnerInputV7Dto, legalEntity: LegalEntityWithLegalAddressVerboseV7Dto, site: SiteWithMainAddressVerboseV7Dto): BusinessPartnerOutputV7Dto{
        return BusinessPartnerOutputV7Dto(
            externalId = input.externalId,
            nameParts = input.nameParts,
            identifiers = emptyList(),
            states = site.site.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            roles = input.roles,
            isOwnCompanyData = input.isOwnCompanyData,
            legalEntity = buildLegalEntityRepresentation(legalEntity.header),
            site = buildSiteRepresentation(site.site),
            address = buildAddressRepresentation(site.mainAddress, AddressType.SiteMainAddress),
            externalSequenceTimestamp = null,
            scriptVariants = run {
                val leByCode = legalEntity.scriptVariants.associateBy { it.scriptCode }
                val siteByCode = site.site.scriptVariants.associateBy { it.scriptCode }
                (leByCode.keys + siteByCode.keys + input.scriptVariants.map { it.scriptCode }).map { code -> buildSiteScriptVariant(code, leByCode[code], siteByCode[code], input.namePartsOf(code)) }
            },
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )
    }

    fun fromAdditionalAddressOnLegalEntity(
        input: BusinessPartnerInputV7Dto,
        legalEntity: LegalEntityWithLegalAddressVerboseV7Dto,
        additionalAddress: LogisticAddressVerboseV7Dto
    ): BusinessPartnerOutputV7Dto {
        return BusinessPartnerOutputV7Dto(
            externalId = input.externalId,
            nameParts = input.nameParts,
            identifiers = additionalAddress.address.identifiers.map { BusinessPartnerIdentifierV7Dto(it.type, it.value, null) },
            states = additionalAddress.address.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            roles = input.roles,
            isOwnCompanyData = input.isOwnCompanyData,
            legalEntity = buildLegalEntityRepresentation(legalEntity.header),
            site = null,
            address = buildAddressRepresentation(additionalAddress.address, AddressType.AdditionalAddress),
            externalSequenceTimestamp = null,
            scriptVariants = run {
                val leByCode = legalEntity.scriptVariants.associateBy { it.scriptCode }
                val addByCode = additionalAddress.scriptVariants.associateBy { it.scriptCode }
                (leByCode.keys + addByCode.keys + input.scriptVariants.map { it.scriptCode }).map { code -> buildAdditionalAddressScriptVariant(code, leByCode[code], addByCode[code], nameParts = input.namePartsOf(code)) }
            },
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )
    }

    fun fromAdditionalAddressOnSite(
        input: BusinessPartnerInputV7Dto,
        legalEntity: LegalEntityWithLegalAddressVerboseV7Dto,
        site: SiteWithMainAddressVerboseV7Dto,
        additionalAddress: LogisticAddressVerboseV7Dto,
        additionalSites: Collection<AdditionalSiteOutputV7Dto> = emptyList()
    ): BusinessPartnerOutputV7Dto{
        return BusinessPartnerOutputV7Dto(
            externalId = input.externalId,
            nameParts = input.nameParts,
            identifiers = additionalAddress.address.identifiers.map { BusinessPartnerIdentifierV7Dto(it.type, it.value, null) },
            states = additionalAddress.address.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            roles = input.roles,
            isOwnCompanyData = input.isOwnCompanyData,
            legalEntity = buildLegalEntityRepresentation(legalEntity.header),
            site = buildSiteRepresentation(site.site),
            address = buildAddressRepresentation(additionalAddress.address, AddressType.AdditionalAddress),
            externalSequenceTimestamp = null,
            scriptVariants = run {
                val leByCode = legalEntity.scriptVariants.associateBy { it.scriptCode }
                val siteByCode = site.site.scriptVariants.associateBy { it.scriptCode }
                val addByCode = additionalAddress.scriptVariants.associateBy { it.scriptCode }
                (leByCode.keys + siteByCode.keys + addByCode.keys + input.scriptVariants.map { it.scriptCode }).map { code -> buildAdditionalAddressScriptVariant(code, leByCode[code], addByCode[code], siteByCode[code], input.namePartsOf(code)) }
            },
            additionalSites = additionalSites,
            createdAt = Instant.MIN,
            updatedAt = Instant.MIN
        )
    }

    private fun buildLegalEntityRepresentation(legalEntity: LegalEntityHeaderVerboseV7Dto): LegalEntityRepresentationOutputV7Dto{
        return LegalEntityRepresentationOutputV7Dto(
            legalEntityBpn = legalEntity.bpnl,
            legalName = legalEntity.legalName,
            shortName = legalEntity.legalShortName,
            legalForm = legalEntity.legalForm,
            confidenceCriteria = buildConfidence(legalEntity.confidenceCriteria),
            ownershipUltimate = legalEntity.ownershipUltimate,
            ultimateOwnerBpnl = legalEntity.ultimateOwnerBpnl,
            states = legalEntity.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            updatedAt = legalEntity.updatedAt
        )
    }

    private fun buildAddressRepresentation(logisticAddress: LogisticAddressInvariantVerboseV7Dto, addressType: AddressType): AddressComponentOutputV7Dto{
        return AddressComponentOutputV7Dto(
            addressBpn = logisticAddress.bpna,
            name = logisticAddress.name,
            addressType = addressType,
            physicalPostalAddress = buildPhysicalAddress(logisticAddress.physicalPostalAddress),
            alternativePostalAddress = logisticAddress.alternativePostalAddress?.let { buildAlternativeAddress(it) },
            confidenceCriteria = buildConfidence(logisticAddress.confidenceCriteria),
            states = logisticAddress.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            identifiers = logisticAddress.identifiers.map { AddressIdentifierV7Dto(value = it.value, type = it.type) },
            updatedAt = logisticAddress.updatedAt
        )
    }

    private fun buildPhysicalAddress(physicalAddress: PhysicalPostalAddressVerboseV7Dto): PhysicalPostalAddressV7Dto{
        return PhysicalPostalAddressV7Dto(
            geographicCoordinates = physicalAddress.geographicCoordinates?.let { buildGeoCoordinate(it) },
            country = physicalAddress.country,
            administrativeAreaLevel1 = physicalAddress.administrativeAreaLevel1,
            administrativeAreaLevel2 = physicalAddress.administrativeAreaLevel2,
            administrativeAreaLevel3 = physicalAddress.administrativeAreaLevel3,
            postalCode = physicalAddress.postalCode,
            city = physicalAddress.city,
            district = physicalAddress.district,
            street = physicalAddress.street?.let { buildStreet(it) },
            companyPostalCode = physicalAddress.companyPostalCode,
            industrialZone = physicalAddress.industrialZone,
            building = physicalAddress.building,
            floor = physicalAddress.floor,
            door = physicalAddress.door,
            taxJurisdictionCode = physicalAddress.taxJurisdictionCode
        )
    }

    private fun buildAlternativeAddress(alternativeAddress: AlternativePostalAddressVerboseV7Dto): AlternativePostalAddressV7Dto{
        return AlternativePostalAddressV7Dto(
            geographicCoordinates = alternativeAddress.geographicCoordinates?.let { buildGeoCoordinate(it) },
            country = alternativeAddress.country,
            administrativeAreaLevel1 = alternativeAddress.administrativeAreaLevel1,
            postalCode = alternativeAddress.postalCode,
            city = alternativeAddress.city,
            deliveryServiceType = alternativeAddress.deliveryServiceType,
            deliveryServiceQualifier = alternativeAddress.deliveryServiceQualifier,
            deliveryServiceNumber = alternativeAddress.deliveryServiceNumber
        )
    }

    private fun buildGeoCoordinate(coordinate: GeoCoordinateV7Dto): GeoCoordinateDto =
        GeoCoordinateDto(longitude = coordinate.longitude, latitude = coordinate.latitude, altitude = coordinate.altitude)

    private fun buildStreet(street: org.eclipse.tractusx.bpdm.pool.api.v7.model.address.StreetV7Dto): StreetV7Dto{
        return StreetV7Dto(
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

    private fun buildScriptVariantStreet(street: org.eclipse.tractusx.bpdm.pool.api.v7.model.address.StreetScriptVariantV7Dto): StreetScriptVariantV7Dto{
        return StreetScriptVariantV7Dto(
            name = street.name,
            direction = street.direction,
            namePrefix = street.namePrefix,
            additionalNamePrefix = street.additionalNamePrefix,
            nameSuffix = street.nameSuffix,
            additionalNameSuffix = street.additionalNameSuffix
        )
    }

    private fun buildSiteRepresentation(site: SiteVerboseV7Dto): SiteRepresentationOutputV7Dto {
        return SiteRepresentationOutputV7Dto(
            siteBpn = site.bpns,
            name = site.name,
            confidenceCriteria = buildConfidence(site.confidenceCriteria),
            states = site.states.map { BusinessPartnerStateOutputV7Dto(it.validFrom, it.validTo, it.type) },
            goldenRecordRelations = site.relations.map {
                SiteGoldenRecordRelationV7Dto(
                    relationType = when (it.type) {
                        SiteRelationTypeV7.IsReplacedBy -> SiteGoldenRecordRelationTypeV7Dto.IsReplacedBy
                    },
                    sourceBpn = it.businessPartnerSourceBpns,
                    targetBpn = it.businessPartnerTargetBpns
                )
            },
            updatedAt = site.updatedAt
        )
    }

    private fun buildConfidence(confidence: org.eclipse.tractusx.bpdm.pool.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto): ConfidenceCriteriaV7Dto{
        return with(confidence){
            ConfidenceCriteriaV7Dto(
                sharedByOwner = sharedByOwner,
                checkedByExternalDataSource = checkedByExternalDataSource,
                numberOfSharingMembers = numberOfSharingMembers,
                lastConfidenceCheckAt = lastConfidenceCheckAt,
                nextConfidenceCheckAt = nextConfidenceCheckAt,
                confidenceLevel = confidenceLevel
            )
        }
    }

    private fun buildLegalEntityScriptVariant(scriptCode: String, legalEntityScriptVariant: LegalEntityScriptVariantV7Dto?, site: org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteScriptVariantV7Dto? = null, nameParts: List<String> = emptyList()): BusinessPartnerScriptVariantV7Dto{
        return BusinessPartnerScriptVariantV7Dto(
            scriptCode = scriptCode,
            nameParts = nameParts,
            legalEntity = buildScriptVariantLegalEntityComponent(legalEntityScriptVariant),
            site = site?.let { buildScriptVariantSiteComponent(it) } ?: SiteScriptVariantV7Dto(),
            address = buildScriptVariantAddressComponent(legalEntityScriptVariant?.legalAddress)
        )
    }

    private fun buildSiteScriptVariant(scriptCode: String, legalEntityScriptVariant: LegalEntityScriptVariantV7Dto?, siteScriptVariant: org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteScriptVariantV7Dto?, nameParts: List<String> = emptyList()): BusinessPartnerScriptVariantV7Dto{
        return BusinessPartnerScriptVariantV7Dto(
            scriptCode = scriptCode,
            nameParts = nameParts,
            legalEntity = buildScriptVariantLegalEntityComponent(legalEntityScriptVariant),
            site = siteScriptVariant?.let { buildScriptVariantSiteComponent(it) } ?: SiteScriptVariantV7Dto(),
            address = buildScriptVariantAddressComponent(siteScriptVariant?.mainAddress)
        )
    }

    private fun buildAdditionalAddressScriptVariant(scriptCode: String, legalEntityScriptVariant: LegalEntityScriptVariantV7Dto?, addressScriptVariant: LogisticAddressScriptVariantV7Dto?, site: org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteScriptVariantV7Dto? = null, nameParts: List<String> = emptyList()): BusinessPartnerScriptVariantV7Dto{
        return BusinessPartnerScriptVariantV7Dto(
            scriptCode = scriptCode,
            nameParts = nameParts,
            legalEntity = buildScriptVariantLegalEntityComponent(legalEntityScriptVariant),
            site = site?.let { buildScriptVariantSiteComponent(it) } ?: SiteScriptVariantV7Dto(),
            address = buildScriptVariantAddressComponent(addressScriptVariant?.address)
        )
    }

    private fun buildScriptVariantLegalEntityComponent(legalEntityScriptVariant: LegalEntityScriptVariantV7Dto?): org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.LegalEntityScriptVariantV7Dto{
        return org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.LegalEntityScriptVariantV7Dto(
            legalName = legalEntityScriptVariant?.legalName,
            shortName = legalEntityScriptVariant?.shortName
        )
    }

    private fun buildScriptVariantSiteComponent(siteScriptVariant: org.eclipse.tractusx.bpdm.pool.api.v7.model.site.SiteScriptVariantV7Dto?): SiteScriptVariantV7Dto{
        return SiteScriptVariantV7Dto(siteScriptVariant?.name)
    }

    private fun buildScriptVariantAddressComponent(addressScriptVariant: PostalAddressScriptVariantV7Dto?): AddressScriptVariantV7Dto {
        return AddressScriptVariantV7Dto(
            name = addressScriptVariant?.addressName,
            physicalAddress = addressScriptVariant?.physicalAddress?.let { p ->
                PhysicalAddressScriptVariantV7Dto(
                    city = p.city,
                    district = p.district,
                    street = p.street?.let { buildScriptVariantStreet(it) } ?: StreetScriptVariantV7Dto(),
                    industrialZone = p.industrialZone,
                    building = p.building,
                    floor = p.floor,
                    door = p.door
                )
            } ?: PhysicalAddressScriptVariantV7Dto(),
            alternativeAddress = addressScriptVariant?.alternativeAddress?.let { a ->
                org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.AlternativeAddressScriptVariantV7Dto(
                    city = a.city
                )
            }
        )
    }

}

    private fun BusinessPartnerInputV7Dto.namePartsOf(scriptCode: String) =
        scriptVariants.find { it.scriptCode == scriptCode }?.nameParts.orEmpty()
