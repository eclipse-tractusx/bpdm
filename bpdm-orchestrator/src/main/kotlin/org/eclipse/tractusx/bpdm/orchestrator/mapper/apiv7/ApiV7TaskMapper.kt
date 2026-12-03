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

package org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7

import org.eclipse.tractusx.bpdm.common.exception.BpdmUpsertLimitException
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AdditionalSiteV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AlternativeAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.AlternativeAddressV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BpnReferenceV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessPartnerV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BusinessStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.ConfidenceCriteriaV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.GeoCoordinateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.IdentifierV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.LegalEntityScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.LegalEntityV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.NamePartV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PhysicalAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PhysicalAddressV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressScriptVariantWithScriptCodeV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.PostalAddressWithScriptVariantsV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.SiteScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.SiteV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.StreetScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.StreetV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.UncategorizedPropertiesV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.UncategorizedScriptVariantV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.AddressGoldenRecordRelationV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.LegalEntityGoldenRecordRelationV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.SiteGoldenRecordRelationV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.ResultStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.StepStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskClientStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskProcessingStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskResultStateSearchV7Response
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskResultStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationEntryV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepReservationV7Response
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmInvalidBusinessPartnerException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordIdNotValid
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmTaskNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskResolveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.FinishedTaskEventsV7Response
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.FinishedTaskEventRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskReservationRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ResultState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.StepState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.TaskProcessingStateRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskCreateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskReserveError
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.AlternativeAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessStateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.ConfidenceCriteriaRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.GeoCoordinateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.IdentifierRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PhysicalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressScriptVariantRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressWithScriptVariantsRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.StreetRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.UncategorizedPropertiesRaw
import org.springframework.data.domain.Page
import org.springframework.stereotype.Component
import java.util.UUID

private const val ADDITIONAL_SITES_WITHOUT_SITE_MESSAGE =
    "additional sites of its address are stated but no site of its own is, which they would be additional to"

/**
 * Translates golden record task Output models and rejections into the v7 API.
 */
@Component
class ApiV7TaskMapper {

    /**
     * Translates the task into the client state the v7 API answers with.
     */
    fun toClientState(task: GoldenRecordTaskRecord): TaskClientStateV7Dto =
        TaskClientStateV7Dto(
            taskId = task.taskId.toString(),
            recordId = task.recordId.toString(),
            businessPartnerResult = toBusinessPartner(task.businessPartner),
            processingState = toProcessingState(task.processingState)
        )

    /**
     * Translates the reservation into the response the v7 API answers with.
     */
    fun toReservationResponse(reservation: GoldenRecordTaskReservationRecord): TaskStepReservationV7Response =
        TaskStepReservationV7Response(
            reservedTasks = reservation.tasks.map { task ->
                TaskStepReservationEntryV7Dto(
                    taskId = task.taskId.toString(),
                    recordId = task.recordId.toString(),
                    businessPartner = toBusinessPartner(task.businessPartner)
                )
            },
            timeout = reservation.timeout
        )

    /**
     * Translates the rejection of a task reservation into the exception the v7 API answers with.
     */
    fun toReserveException(errors: List<GoldenRecordTaskReserveError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskReserveError.UpsertLimitExceeded -> BpdmUpsertLimitException(error.amount, error.limit)
        }

    /**
     * Translates the rejection of a task creation into the exception the v7 API answers with.
     */
    fun toCreateException(errors: List<GoldenRecordTaskCreateError>): RuntimeException =
        when (val error = errors.minBy(::toPrecedence)) {
            is GoldenRecordTaskCreateError.UpsertLimitExceeded ->
                BpdmUpsertLimitException(error.amount, error.limit)

            GoldenRecordTaskCreateError.AdditionalSitesWithoutSite ->
                BpdmInvalidBusinessPartnerException(ADDITIONAL_SITES_WITHOUT_SITE_MESSAGE)

            is GoldenRecordTaskCreateError.RecordIdInvalid ->
                BpdmRecordIdNotValid(error.recordId)

            is GoldenRecordTaskCreateError.RecordNotFound ->
                BpdmRecordNotFoundException(
                    errors.filterIsInstance<GoldenRecordTaskCreateError.RecordNotFound>().map { UUID.fromString(it.recordId) }
                )
        }

    /**
     * Translates the rejection of a step result resolution into the exception the v7 API answers with.
     */
    fun toResolveException(errors: List<GoldenRecordTaskResolveError>): RuntimeException =
        when (val error = errors.minBy(::toPrecedence)) {
            is GoldenRecordTaskResolveError.UpsertLimitExceeded ->
                BpdmUpsertLimitException(error.amount, error.limit)

            is GoldenRecordTaskResolveError.AdditionalSitesWithoutSite ->
                BpdmInvalidBusinessPartnerException(ADDITIONAL_SITES_WITHOUT_SITE_MESSAGE)

            is GoldenRecordTaskResolveError.TaskNotFound ->
                BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the rejection of a task state search into the exception the v7 API answers with.
     */
    fun toStateSearchException(errors: List<GoldenRecordTaskStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the result states into the v7 response, keeping their order and their absences.
     */
    fun toResultStateSearchResponse(resultStates: List<ResultState?>): TaskResultStateSearchV7Response =
        TaskResultStateSearchV7Response(resultStates.map { it?.let(::toResultState) })

    /**
     * Translates the rejection of a task result state search into the exception the v7 API answers with.
     */
    fun toResultStateSearchException(errors: List<GoldenRecordTaskResultStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskResultStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the page of finished task events into the response the v7 API answers with.
     */
    fun toFinishedTaskEventsResponse(events: Page<FinishedTaskEventRecord>): FinishedTaskEventsV7Response =
        FinishedTaskEventsV7Response(
            totalElements = events.totalElements,
            totalPages = events.totalPages,
            page = events.number,
            contentSize = events.content.size,
            content = events.content.map { event ->
                FinishedTaskEventsV7Response.Event(
                    timestamp = event.timestamp,
                    resultState = toResultState(event.resultState),
                    taskId = event.taskId.toString()
                )
            }
        )

    private fun toPrecedence(error: GoldenRecordTaskCreateError): Int =
        when (error) {
            is GoldenRecordTaskCreateError.UpsertLimitExceeded -> 0
            GoldenRecordTaskCreateError.AdditionalSitesWithoutSite -> 1
            is GoldenRecordTaskCreateError.RecordIdInvalid -> 2
            is GoldenRecordTaskCreateError.RecordNotFound -> 3
        }

    private fun toPrecedence(error: GoldenRecordTaskResolveError): Int =
        when (error) {
            is GoldenRecordTaskResolveError.UpsertLimitExceeded -> 0
            is GoldenRecordTaskResolveError.AdditionalSitesWithoutSite -> 1
            is GoldenRecordTaskResolveError.TaskNotFound -> 2
        }

    private fun toProcessingState(processingState: TaskProcessingStateRecord) =
        with(processingState) {
            TaskProcessingStateV7Dto(
                resultState = toResultState(resultState),
                step = step.toV7(),
                stepState = toStepState(stepState),
                errors = errors.map { TaskErrorV7Dto(type = it.type.toV7(), description = it.description) },
                createdAt = createdAt,
                modifiedAt = modifiedAt,
                timeout = timeout
            )
        }

    private fun toResultState(resultState: ResultState) =
        when (resultState) {
            ResultState.Pending -> ResultStateV7.Pending
            ResultState.Success -> ResultStateV7.Success
            ResultState.Error -> ResultStateV7.Error
            ResultState.Aborted -> ResultStateV7.Error
        }

    private fun toStepState(stepState: StepState) =
        when (stepState) {
            StepState.Queued -> StepStateV7.Queued
            StepState.Reserved -> StepStateV7.Reserved
            StepState.Success -> StepStateV7.Success
            StepState.Error -> StepStateV7.Error
            StepState.Aborted -> StepStateV7.Error
        }

    private fun toBusinessPartner(businessPartner: BusinessPartnerRaw) =
        with(businessPartner) {
            BusinessPartnerV7Dto(
                nameParts = nameParts.map { NamePartV7Dto(it.name, it.type.toV7()) },
                owningCompany = owningCompany,
                uncategorized = toUncategorizedProperties(uncategorized),
                legalEntity = toLegalEntity(legalEntity),
                site = site?.let(::toSite),
                additionalAddress = additionalAddress?.let(::toAddressWithScriptVariants),
                additionalSites = additionalSites.map { AdditionalSiteV7Dto(bpnReference = toBpnReference(it.bpnReference), siteName = it.siteName) }
            )
        }

    private fun toUncategorizedProperties(uncategorized: UncategorizedPropertiesRaw) =
        UncategorizedPropertiesV7Dto(
            nameParts = uncategorized.nameParts,
            identifiers = uncategorized.identifiers.map(::toIdentifier),
            states = uncategorized.states.map(::toState),
            address = uncategorized.address?.let(::toAddressWithScriptVariants),
            scriptVariants = uncategorized.scriptVariants.map { UncategorizedScriptVariantV7Dto(it.scriptCode, it.nameParts) }
        )

    private fun toLegalEntity(legalEntity: LegalEntityRaw) =
        with(legalEntity) {
            LegalEntityV7Dto(
                bpnReference = toBpnReference(bpnReference),
                legalName = legalName,
                legalShortName = legalShortName,
                legalForm = legalForm,
                identifiers = identifiers.map(::toIdentifier),
                states = states.map(::toState),
                confidenceCriteria = toConfidence(confidenceCriteria),
                isParticipantData = isParticipantData,
                hasChanged = hasChanged,
                ownershipUltimate = ownershipUltimate,
                ultimateOwnerBpnl = ultimateOwnerBpnl,
                legalAddress = toPostalAddress(legalAddress),
                scriptVariants = scriptVariants.map {
                    LegalEntityScriptVariantV7Dto(it.scriptCode, it.legalName, it.legalShortName, toPostalAddressScriptVariant(it.legalAddress))
                },
                goldenRecordRelations = goldenRecordRelations.map {
                    LegalEntityGoldenRecordRelationV7Dto(it.relationType.toV7(), it.sourceBpn, it.targetBpn)
                },
                updatedAt = updatedAt
            )
        }

    private fun toSite(site: SiteRaw) =
        with(site) {
            SiteV7Dto(
                bpnReference = toBpnReference(bpnReference),
                siteName = siteName,
                states = states.map(::toState),
                confidenceCriteria = toConfidence(confidenceCriteria),
                hasChanged = hasChanged,
                siteMainAddress = siteMainAddress?.let(::toPostalAddress),
                scriptVariants = scriptVariants.map {
                    SiteScriptVariantV7Dto(it.scriptCode, it.siteName, toPostalAddressScriptVariant(it.mainAddress))
                },
                goldenRecordRelations = goldenRecordRelations.map {
                    SiteGoldenRecordRelationV7Dto(it.relationType.toV7(), it.sourceBpn, it.targetBpn)
                },
                updatedAt = updatedAt
            )
        }

    private fun toIdentifier(identifier: IdentifierRaw) =
        IdentifierV7Dto(identifier.value, identifier.type, identifier.issuingBody)

    private fun toState(state: BusinessStateRaw) =
        BusinessStateV7Dto(state.validFrom, state.validTo, state.type)

    private fun toConfidence(confidenceCriteria: ConfidenceCriteriaRaw) =
        with(confidenceCriteria) {
            ConfidenceCriteriaV7Dto(
                sharedByOwner = sharedByOwner,
                checkedByExternalDataSource = checkedByExternalDataSource,
                numberOfSharingMembers = numberOfSharingMembers,
                lastConfidenceCheckAt = lastConfidenceCheckAt,
                nextConfidenceCheckAt = nextConfidenceCheckAt,
                confidenceLevel = confidenceLevel
            )
        }

    private fun toBpnReference(bpnReference: BpnReferenceRaw) =
        with(bpnReference) {
            BpnReferenceV7Dto(referenceValue = referenceValue, desiredBpn = desiredBpn, referenceType = referenceType?.toV7())
        }

    private fun toAddressWithScriptVariants(address: PostalAddressWithScriptVariantsRaw) =
        PostalAddressWithScriptVariantsV7Dto(
            toPostalAddress(address.postalProperties),
            address.scriptVariants.map { PostalAddressScriptVariantWithScriptCodeV7Dto(it.scriptCode, toPostalAddressScriptVariant(it.postalProperties)) }
        )

    private fun toPostalAddress(postalAddress: PostalAddressRaw) =
        with(postalAddress) {
            PostalAddressV7Dto(
                bpnReference = toBpnReference(bpnReference),
                addressName = addressName,
                identifiers = identifiers.map(::toIdentifier),
                states = states.map(::toState),
                confidenceCriteria = toConfidence(confidenceCriteria),
                physicalAddress = toPhysicalAddress(physicalAddress),
                alternativeAddress = alternativeAddress?.let(::toAlternativeAddress),
                hasChanged = hasChanged,
                goldenRecordRelations = goldenRecordRelations.map {
                    AddressGoldenRecordRelationV7Dto(it.relationType.toV7(), it.sourceBpn, it.targetBpn)
                },
                updatedAt = updatedAt
            )
        }

    private fun toPhysicalAddress(physicalAddress: PhysicalAddressRaw) =
        with(physicalAddress) {
            PhysicalAddressV7Dto(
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

    private fun toAlternativeAddress(alternativeAddress: AlternativeAddressRaw) =
        with(alternativeAddress) {
            AlternativeAddressV7Dto(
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

    private fun toGeoCoordinate(geoCoordinate: GeoCoordinateRaw) =
        GeoCoordinateV7Dto(longitude = geoCoordinate.longitude, latitude = geoCoordinate.latitude, altitude = geoCoordinate.altitude)

    private fun toStreet(street: StreetRaw) =
        with(street) {
            StreetV7Dto(
                name, houseNumber,
                houseNumberSupplement = houseNumberSupplement,
                milestone = milestone,
                direction = direction,
                namePrefix = namePrefix,
                additionalNamePrefix = additionalNamePrefix,
                nameSuffix = nameSuffix,
                additionalNameSuffix = additionalNameSuffix
            )
        }

    private fun toPostalAddressScriptVariant(scriptVariant: PostalAddressScriptVariantRaw) =
        PostalAddressScriptVariantV7Dto(
            addressName = scriptVariant.addressName,
            physicalAddress = with(scriptVariant.physicalAddress) {
                PhysicalAddressScriptVariantV7Dto(
                    city = city,
                    district = district,
                    street = with(street) {
                        StreetScriptVariantV7Dto(
                            name = name,
                            direction = direction,
                            namePrefix = namePrefix,
                            additionalNamePrefix = additionalNamePrefix,
                            nameSuffix = nameSuffix,
                            additionalNameSuffix = additionalNameSuffix
                        )
                    },
                    industrialZone = industrialZone,
                    building = building,
                    floor = floor,
                    door = door
                )
            },
            alternativeAddress = scriptVariant.alternativeAddress?.let { AlternativeAddressScriptVariantV7Dto(city = it.city) }
        )
}
