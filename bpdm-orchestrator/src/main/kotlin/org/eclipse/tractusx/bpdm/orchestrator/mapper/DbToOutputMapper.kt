/*******************************************************************************
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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

import org.eclipse.tractusx.bpdm.orchestrator.entity.AddressGoldenRecordRelationDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.AlternativeAddressScriptVariantDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.BpnReferenceDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.BusinessStateDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.ConfidenceCriteriaDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.GoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.IdentifierDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.PhysicalAddressScriptVariantDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.PostalAddressDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.PostalAddressScriptVariantDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.SharingMemberRecordDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.StreetScriptVariantDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.TaskErrorDb
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskProcessingStateRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.RelationTaskReservationRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.relationtask.ReservedRelationTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.sharingmemberrecord.SharingMemberRecordRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.FinishedTaskEventRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskReservationRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ReservedGoldenRecordTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ResultState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.StepState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.TaskProcessingStateRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AddressGoldenRecordRelationRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AdditionalSiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessStateRaw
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
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedPropertiesRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.BusinessPartnerRelationsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.RelationValidityPeriodRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorRaw
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * Translates persisted golden record and relation tasks into Output models, presenting absent optional parts of the
 * business partner as empty.
 */
@Component
class DbToOutputMapper {

    /**
     * Translates the task into its client view, timing out at the given time.
     */
    fun toRecord(task: GoldenRecordTaskDb, timeout: Instant): GoldenRecordTaskRecord =
        GoldenRecordTaskRecord(
            taskId = task.uuid,
            recordId = task.gateRecord.privateId,
            businessPartner = toBusinessPartner(task.businessPartner),
            processingState = toProcessingState(task, timeout)
        )

    /**
     * Translates the relation task into its client view, timing out at the given time.
     */
    fun toRecord(task: RelationsGoldenRecordTaskDb, timeout: Instant): RelationTaskRecord =
        RelationTaskRecord(
            taskId = task.uuid,
            privateRecordId = task.gateRecord.privateId,
            businessPartnerRelations = toBusinessPartnerRelations(task.businessPartnerRelations),
            processingState = toProcessingState(task, timeout)
        )

    /**
     * Translates the reserved relation tasks into a reservation timing out at the given time.
     */
    fun toRelationReservationRecord(tasks: List<RelationsGoldenRecordTaskDb>, timeout: Instant): RelationTaskReservationRecord =
        RelationTaskReservationRecord(
            tasks = tasks.map { task ->
                ReservedRelationTaskRecord(
                    taskId = task.uuid,
                    publicRecordId = task.gateRecord.publicId,
                    businessPartnerRelations = toBusinessPartnerRelations(task.businessPartnerRelations)
                )
            },
            timeout = timeout
        )

    /**
     * Translates the task into its result state.
     */
    fun toResultState(task: GoldenRecordTaskDb): ResultState =
        toResultState(task.processingState.resultState)

    /**
     * Translates the relation task into its result state.
     */
    fun toResultState(task: RelationsGoldenRecordTaskDb): ResultState =
        toResultState(task.processingState.resultState)

    /**
     * Translates the finished task into the event of its finishing, dated at its last modification.
     */
    fun toFinishedTaskEventRecord(task: GoldenRecordTaskDb): FinishedTaskEventRecord =
        FinishedTaskEventRecord(
            timestamp = task.updatedAt.instant,
            resultState = toResultState(task.processingState.resultState),
            taskId = task.uuid
        )

    /**
     * Translates the finished relation task into the event of its finishing, dated at its last modification.
     */
    fun toFinishedTaskEventRecord(task: RelationsGoldenRecordTaskDb): FinishedTaskEventRecord =
        FinishedTaskEventRecord(
            timestamp = task.updatedAt.instant,
            resultState = toResultState(task.processingState.resultState),
            taskId = task.uuid
        )

    /**
     * Translates the sharing member record into its view identified by the public id.
     */
    fun toRecord(record: SharingMemberRecordDb): SharingMemberRecordRecord =
        SharingMemberRecordRecord(
            publicRecordId = record.publicId,
            privateRecordId = record.privateId,
            isGoldenRecordCounted = record.isGoldenRecordCounted,
            createdAt = record.createdAt.instant,
            updatedAt = record.updatedAt.instant
        )

    /**
     * Translates the reserved tasks into a reservation timing out at the given time.
     */
    fun toReservationRecord(tasks: List<GoldenRecordTaskDb>, timeout: Instant): GoldenRecordTaskReservationRecord =
        GoldenRecordTaskReservationRecord(
            tasks = tasks.map { task ->
                ReservedGoldenRecordTaskRecord(
                    taskId = task.uuid,
                    recordId = task.gateRecord.publicId,
                    businessPartner = toBusinessPartner(task.businessPartner)
                )
            },
            timeout = timeout
        )

    private fun toProcessingState(task: GoldenRecordTaskDb, timeout: Instant) =
        with(task.processingState) {
            TaskProcessingStateRecord(
                resultState = toResultState(resultState),
                step = step,
                stepState = toStepState(stepState),
                errors = errors.map(::toTaskError),
                createdAt = task.createdAt.instant,
                modifiedAt = task.updatedAt.instant,
                timeout = timeout
            )
        }

    private fun toProcessingState(task: RelationsGoldenRecordTaskDb, timeout: Instant) =
        with(task.processingState) {
            RelationTaskProcessingStateRecord(
                resultState = toResultState(resultState),
                step = step,
                stepState = toStepState(stepState),
                errors = errors.map { RelationTaskErrorRaw(type = it.type, description = it.description) },
                createdAt = task.createdAt.instant,
                modifiedAt = task.updatedAt.instant,
                timeout = timeout
            )
        }

    private fun toBusinessPartnerRelations(businessPartnerRelations: RelationsGoldenRecordTaskDb.BusinessPartnerRelations) =
        with(businessPartnerRelations) {
            BusinessPartnerRelationsRaw(
                relationType = toRelationType(relationType),
                businessPartnerSourceBpn = businessPartnerSourceBpn,
                businessPartnerTargetBpn = businessPartnerTargetBpn,
                validityPeriods = validityPeriods.map { RelationValidityPeriodRaw(validFrom = it.validFrom, validTo = it.validTo) },
                reasonCode = reasonCode
            )
        }

    private fun toRelationType(relationType: RelationsGoldenRecordTaskDb.RelationType) =
        when (relationType) {
            RelationsGoldenRecordTaskDb.RelationType.IsAlternativeHeadquarterFor -> RelationType.IsAlternativeHeadquarterFor
            RelationsGoldenRecordTaskDb.RelationType.IsManagedBy -> RelationType.IsManagedBy
            RelationsGoldenRecordTaskDb.RelationType.IsOwnedBy -> RelationType.IsOwnedBy
            RelationsGoldenRecordTaskDb.RelationType.IsReplacedBy -> RelationType.IsReplacedBy
        }

    private fun toResultState(resultState: RelationsGoldenRecordTaskDb.ResultState) =
        when (resultState) {
            RelationsGoldenRecordTaskDb.ResultState.Pending -> ResultState.Pending
            RelationsGoldenRecordTaskDb.ResultState.Success -> ResultState.Success
            RelationsGoldenRecordTaskDb.ResultState.Error -> ResultState.Error
            RelationsGoldenRecordTaskDb.ResultState.Aborted -> ResultState.Aborted
        }

    private fun toStepState(stepState: RelationsGoldenRecordTaskDb.StepState) =
        when (stepState) {
            RelationsGoldenRecordTaskDb.StepState.Queued -> StepState.Queued
            RelationsGoldenRecordTaskDb.StepState.Reserved -> StepState.Reserved
            RelationsGoldenRecordTaskDb.StepState.Success -> StepState.Success
            RelationsGoldenRecordTaskDb.StepState.Error -> StepState.Error
            RelationsGoldenRecordTaskDb.StepState.Aborted -> StepState.Aborted
        }

    private fun toResultState(resultState: GoldenRecordTaskDb.ResultState) =
        when (resultState) {
            GoldenRecordTaskDb.ResultState.Pending -> ResultState.Pending
            GoldenRecordTaskDb.ResultState.Success -> ResultState.Success
            GoldenRecordTaskDb.ResultState.Error -> ResultState.Error
            GoldenRecordTaskDb.ResultState.Aborted -> ResultState.Aborted
        }

    private fun toStepState(stepState: GoldenRecordTaskDb.StepState) =
        when (stepState) {
            GoldenRecordTaskDb.StepState.Queued -> StepState.Queued
            GoldenRecordTaskDb.StepState.Reserved -> StepState.Reserved
            GoldenRecordTaskDb.StepState.Success -> StepState.Success
            GoldenRecordTaskDb.StepState.Error -> StepState.Error
            GoldenRecordTaskDb.StepState.Aborted -> StepState.Aborted
        }

    private fun toTaskError(taskError: TaskErrorDb) =
        TaskErrorRaw(type = taskError.type, description = taskError.description)

    private fun toBusinessPartner(businessPartner: GoldenRecordTaskDb.BusinessPartner) =
        with(businessPartner) {
            BusinessPartnerRaw(
                nameParts = nameParts.mapNotNull { namePart -> namePart.type?.let { NamePartRaw(namePart.name, it) } },
                owningCompany = owningCompany,
                uncategorized = toUncategorizedProperties(businessPartner),
                legalEntity = toLegalEntity(businessPartner),
                site = toSite(businessPartner),
                additionalAddress = toAddressWithScriptVariants(businessPartner, PostalAddressDb.Scope.AdditionalAddress),
                additionalSites = additionalSites.map { AdditionalSiteRaw(bpnReference = toBpnReference(it.bpnReference), siteName = it.siteName) }
            )
        }

    private fun toUncategorizedProperties(businessPartner: GoldenRecordTaskDb.BusinessPartner) =
        UncategorizedPropertiesRaw(
            nameParts = businessPartner.nameParts.filter { it.type == null }.map { it.name },
            identifiers = toIdentifiers(businessPartner, IdentifierDb.Scope.Uncategorized),
            states = toStates(businessPartner, BusinessStateDb.Scope.Uncategorized),
            address = toAddressWithScriptVariants(businessPartner, PostalAddressDb.Scope.UncategorizedAddress),
            scriptVariants = businessPartner.uncategorizedScriptVariants
                .groupBy({ it.scriptCode }, { it.name })
                .map { (scriptCode, nameParts) -> UncategorizedScriptVariantRaw(scriptCode, nameParts) }
        )

    private fun toLegalEntity(businessPartner: GoldenRecordTaskDb.BusinessPartner) =
        with(businessPartner) {
            LegalEntityRaw(
                bpnReference = toBpnReference(businessPartner, BpnReferenceDb.Scope.LegalEntity),
                legalName = legalName,
                legalShortName = legalShortName,
                legalForm = legalForm,
                identifiers = toIdentifiers(businessPartner, IdentifierDb.Scope.LegalEntity),
                states = toStates(businessPartner, BusinessStateDb.Scope.LegalEntity),
                confidenceCriteria = toConfidence(businessPartner, ConfidenceCriteriaDb.Scope.LegalEntity),
                isParticipantData = isCatenaXMemberData,
                hasChanged = legalEntityHasChanged,
                ownershipUltimate = ownershipUltimate,
                ultimateOwnerBpnl = ultimateOwnerBpnl,
                legalAddress = toPostalAddress(businessPartner, PostalAddressDb.Scope.LegalAddress)!!,
                scriptVariants = toLegalEntityScriptVariants(businessPartner),
                goldenRecordRelations = legalEntityGoldenRecordRelations.map {
                    LegalEntityGoldenRecordRelationRaw(it.relationType, it.sourceBpn, it.targetBpn)
                },
                updatedAt = legalEntityUpdatedAt?.instant
            )
        }

    private fun toSite(businessPartner: GoldenRecordTaskDb.BusinessPartner) =
        businessPartner.takeIf { it.siteExists }?.let {
            with(businessPartner) {
                SiteRaw(
                    bpnReference = toBpnReference(businessPartner, BpnReferenceDb.Scope.Site),
                    siteName = siteName,
                    states = toStates(businessPartner, BusinessStateDb.Scope.Site),
                    confidenceCriteria = toConfidence(businessPartner, ConfidenceCriteriaDb.Scope.Site),
                    hasChanged = siteHasChanged,
                    siteMainAddress = toPostalAddress(businessPartner, PostalAddressDb.Scope.SiteMainAddress),
                    scriptVariants = toSiteScriptVariants(businessPartner),
                    goldenRecordRelations = siteGoldenRecordRelations.map {
                        SiteGoldenRecordRelationRaw(it.relationType, it.sourceBpn, it.targetBpn)
                    },
                    updatedAt = siteUpdatedAt?.instant
                )
            }
        }

    private fun toIdentifiers(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: IdentifierDb.Scope) =
        businessPartner.identifiers.filter { it.scope == scope }.map { IdentifierRaw(it.value, it.type, it.issuingBody) }

    private fun toStates(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: BusinessStateDb.Scope) =
        businessPartner.businessStates.filter { it.scope == scope }.map { BusinessStateRaw(it.validFrom?.instant, it.validTo?.instant, it.type) }

    private fun toConfidence(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: ConfidenceCriteriaDb.Scope) =
        businessPartner.confidences[scope]?.let { confidenceCriteria ->
            with(confidenceCriteria) {
                ConfidenceCriteriaRaw(
                    sharedByOwner = sharedByOwner,
                    checkedByExternalDataSource = checkedByExternalDataSource,
                    numberOfSharingMembers = numberOfSharingMembers,
                    lastConfidenceCheckAt = lastConfidenceCheckAt?.instant,
                    nextConfidenceCheckAt = nextConfidenceCheckAt?.instant,
                    confidenceLevel = confidenceLevel
                )
            }
        } ?: emptyConfidenceCriteria

    private fun toBpnReference(bpnReference: BpnReferenceDb) =
        with(bpnReference) {
            BpnReferenceRaw(referenceValue = referenceValue, desiredBpn = desiredBpn, referenceType = referenceType)
        }

    private fun toBpnReference(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: BpnReferenceDb.Scope) =
        businessPartner.bpnReferences[scope]?.let(::toBpnReference) ?: emptyBpnReference

    private fun toAddressWithScriptVariants(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: PostalAddressDb.Scope) =
        toPostalAddress(businessPartner, scope)?.let { postalAddress ->
            PostalAddressWithScriptVariantsRaw(
                postalProperties = postalAddress,
                scriptVariants = businessPartner.addressScriptVariants
                    .filter { it.scope == scope }
                    .map { PostalAddressScriptVariantWithScriptCodeRaw(it.scriptCode, toPostalAddressScriptVariant(it)) }
            )
        }

    private fun toPostalAddress(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: PostalAddressDb.Scope) =
        businessPartner.addresses[scope]?.let { postalAddress ->
            with(postalAddress) {
                PostalAddressRaw(
                    bpnReference = toBpnReference(businessPartner, scope.bpnReference),
                    addressName = addressName,
                    identifiers = toIdentifiers(businessPartner, scope.identifier),
                    states = toStates(businessPartner, scope.state),
                    confidenceCriteria = toConfidence(businessPartner, scope.confidence),
                    physicalAddress = toPhysicalAddress(physicalAddress),
                    alternativeAddress = toAlternativeAddress(alternativeAddress),
                    hasChanged = hasChanged,
                    goldenRecordRelations = scope.addressGoldenRecordRelation?.let { toAddressGoldenRecordRelations(businessPartner, it) } ?: emptyList(),
                    updatedAt = updatedAt?.instant
                )
            }
        }

    private fun toPhysicalAddress(physicalAddress: PostalAddressDb.PhysicalAddressDb) =
        with(physicalAddress) {
            PhysicalAddressRaw(
                geographicCoordinates = toGeoCoordinate(geographicCoordinates),
                country = country,
                administrativeAreaLevel1 = administrativeAreaLevel1,
                administrativeAreaLevel2 = administrativeAreaLevel2,
                administrativeAreaLevel3 = administrativeAreaLevel3,
                postalCode = postalCode,
                city = city,
                district = district,
                street = with(street) {
                    StreetRaw(
                        name = name,
                        houseNumber = houseNumber,
                        houseNumberSupplement = houseNumberSupplement,
                        milestone = milestone,
                        direction = direction,
                        namePrefix = namePrefix,
                        additionalNamePrefix = additionalNamePrefix,
                        nameSuffix = nameSuffix,
                        additionalNameSuffix = additionalNameSuffix
                    )
                },
                companyPostalCode = companyPostalCode,
                industrialZone = industrialZone,
                building = building,
                floor = floor,
                door = door,
                taxJurisdictionCode = taxJurisdictionCode
            )
        }

    private fun toAlternativeAddress(alternativeAddress: PostalAddressDb.AlternativeAddress) =
        alternativeAddress.takeIf { it.exists }?.let {
            with(alternativeAddress) {
                AlternativeAddressRaw(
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
        }

    private fun toGeoCoordinate(geoCoordinate: PostalAddressDb.GeoCoordinate) =
        GeoCoordinateRaw(longitude = geoCoordinate.longitude, latitude = geoCoordinate.latitude, altitude = geoCoordinate.altitude)

    private fun toPostalAddressScriptVariant(addressScriptVariant: PostalAddressScriptVariantDb) =
        PostalAddressScriptVariantRaw(
            addressName = addressScriptVariant.addressName,
            physicalAddress = toPhysicalAddressScriptVariant(addressScriptVariant.physicalAddress),
            alternativeAddress = addressScriptVariant.alternativeAddress?.let(::toAlternativeAddressScriptVariant)
        )

    private fun toPhysicalAddressScriptVariant(physicalAddressScriptVariant: PhysicalAddressScriptVariantDb) =
        with(physicalAddressScriptVariant) {
            PhysicalAddressScriptVariantRaw(
                city = city,
                district = district,
                street = toScriptVariantStreet(street),
                industrialZone = industrialZone,
                building = building,
                floor = floor,
                door = door
            )
        }

    private fun toAlternativeAddressScriptVariant(alternativeAddressScriptVariant: AlternativeAddressScriptVariantDb) =
        AlternativeAddressScriptVariantRaw(city = alternativeAddressScriptVariant.city)

    private fun toScriptVariantStreet(street: StreetScriptVariantDb) =
        with(street) {
            StreetScriptVariantRaw(
                name = name,
                direction = direction,
                namePrefix = namePrefix,
                additionalNamePrefix = additionalNamePrefix,
                nameSuffix = nameSuffix,
                additionalNameSuffix = additionalNameSuffix
            )
        }

    private fun toLegalEntityScriptVariants(businessPartner: GoldenRecordTaskDb.BusinessPartner): List<LegalEntityScriptVariantRaw> {
        val legalAddressVariantsByScriptCode = businessPartner.addressScriptVariants
            .filter { it.scope == PostalAddressDb.Scope.LegalAddress }
            .associateBy { it.scriptCode }

        return businessPartner.legalEntityHeaderScriptVariants.map { headerVariant ->
            LegalEntityScriptVariantRaw(
                scriptCode = headerVariant.scriptCode,
                legalName = headerVariant.legalName,
                legalShortName = headerVariant.legalShortName,
                legalAddress = legalAddressVariantsByScriptCode[headerVariant.scriptCode]?.let(::toPostalAddressScriptVariant)
                    ?: emptyPostalAddressScriptVariant
            )
        }
    }

    private fun toSiteScriptVariants(businessPartner: GoldenRecordTaskDb.BusinessPartner): List<SiteScriptVariantRaw> {
        val mainAddressVariantsByScriptCode = businessPartner.addressScriptVariants
            .filter { it.scope == PostalAddressDb.Scope.SiteMainAddress }
            .associateBy { it.scriptCode }

        return businessPartner.siteHeaderScriptVariants.map { headerVariant ->
            SiteScriptVariantRaw(
                scriptCode = headerVariant.scriptCode,
                siteName = headerVariant.siteName ?: "",
                mainAddress = mainAddressVariantsByScriptCode[headerVariant.scriptCode]?.let(::toPostalAddressScriptVariant)
                    ?: emptyPostalAddressScriptVariant
            )
        }
    }

    private fun toAddressGoldenRecordRelations(businessPartner: GoldenRecordTaskDb.BusinessPartner, scope: AddressGoldenRecordRelationDb.Scope) =
        businessPartner.addressGoldenRecordRelations
            .filter { it.scope == scope }
            .map { AddressGoldenRecordRelationRaw(it.relationType, it.sourceBpn, it.targetBpn) }

    private val emptyBpnReference = BpnReferenceRaw(referenceValue = null, desiredBpn = null, referenceType = null)

    private val emptyConfidenceCriteria = ConfidenceCriteriaRaw(
        sharedByOwner = null,
        checkedByExternalDataSource = null,
        numberOfSharingMembers = null,
        lastConfidenceCheckAt = null,
        nextConfidenceCheckAt = null,
        confidenceLevel = null
    )

    private val emptyPostalAddressScriptVariant = PostalAddressScriptVariantRaw(
        addressName = null,
        physicalAddress = PhysicalAddressScriptVariantRaw(
            city = null,
            district = null,
            street = StreetScriptVariantRaw(
                name = null,
                direction = null,
                namePrefix = null,
                additionalNamePrefix = null,
                nameSuffix = null,
                additionalNameSuffix = null
            ),
            industrialZone = null,
            building = null,
            floor = null,
            door = null
        ),
        alternativeAddress = null
    )
}
