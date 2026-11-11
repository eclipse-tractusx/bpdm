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

import org.eclipse.tractusx.bpdm.common.exception.BpdmUpsertLimitException
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.AlternativeAddressV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BpnReferenceTypeV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.BpnReferenceV6Dto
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
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.businesspartner.UncategorizedPropertiesV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.ResultStateV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.StepStateV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskClientStateV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskErrorV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskProcessingStateV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskResultStateSearchV6Response
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskResultStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationEntryV6Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepReservationV6Response
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmInvalidBusinessPartnerException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordIdNotValid
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmRecordNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.exception.BpdmTaskNotFoundException
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskResolveError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskStateSearchError
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.TaskV6Mapper.toV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.FinishedTaskEventsV6Response
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.FinishedTaskEventRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.GoldenRecordTaskReservationRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.ResultState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.StepState
import org.eclipse.tractusx.bpdm.orchestrator.model.output.task.TaskProcessingStateRecord
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskCreateError
import org.eclipse.tractusx.bpdm.orchestrator.model.parsed.error.GoldenRecordTaskReserveError
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessPartnerRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BusinessStateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.ConfidenceCriteriaRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.GeoCoordinateRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.IdentifierRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.LegalEntityRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.NamePartType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.PostalAddressRaw
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.SiteRaw
import org.springframework.data.domain.Page
import org.springframework.stereotype.Component
import java.util.UUID

private const val ADDITIONAL_SITES_WITHOUT_SITE_MESSAGE =
    "additional sites of its address are stated but no site of its own is, which they would be additional to"

/**
 * Translates golden record task Output models and rejections into the v6 API, dropping what v6 has no room for
 * (additional sites, ultimate owner, script variants, golden record relations).
 */
@Component
class ApiV6TaskMapper {

    /**
     * Translates the task into the client state the v6 API answers with.
     */
    fun toClientState(task: GoldenRecordTaskRecord): TaskClientStateV6Dto =
        TaskClientStateV6Dto(
            taskId = task.taskId.toString(),
            recordId = task.recordId.toString(),
            businessPartnerResult = toBusinessPartner(task.businessPartner),
            processingState = toProcessingState(task.processingState)
        )

    /**
     * Translates the reservation into the response the v6 API answers with.
     */
    fun toReservationResponse(reservation: GoldenRecordTaskReservationRecord): TaskStepReservationV6Response =
        TaskStepReservationV6Response(
            reservedTasks = reservation.tasks.map { task ->
                TaskStepReservationEntryV6Dto(
                    taskId = task.taskId.toString(),
                    recordId = task.recordId.toString(),
                    businessPartner = toBusinessPartner(task.businessPartner)
                )
            },
            timeout = reservation.timeout
        )

    /**
     * Translates the rejection of a task reservation into the exception the v6 API answers with.
     */
    fun toReserveException(errors: List<GoldenRecordTaskReserveError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskReserveError.UpsertLimitExceeded -> BpdmUpsertLimitException(error.amount, error.limit)
        }

    /**
     * Translates the rejection of a task creation into the exception the v6 API answers with.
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
     * Translates the rejection of a step result resolution into the exception the v6 API answers with.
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
     * Translates the rejection of a task state search into the exception the v6 API answers with.
     */
    fun toStateSearchException(errors: List<GoldenRecordTaskStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the result states into the v6 response, keeping their order and their absences.
     */
    fun toResultStateSearchResponse(resultStates: List<ResultState?>): TaskResultStateSearchV6Response =
        TaskResultStateSearchV6Response(resultStates.map { it?.let(::toResultState) })

    /**
     * Translates the rejection of a task result state search into the exception the v6 API answers with.
     */
    fun toResultStateSearchException(errors: List<GoldenRecordTaskResultStateSearchError>): RuntimeException =
        when (val error = errors.first()) {
            is GoldenRecordTaskResultStateSearchError.TaskIdMalformed -> BpdmTaskNotFoundException(error.taskId)
        }

    /**
     * Translates the page of finished task events into the response the v6 API answers with.
     */
    fun toFinishedTaskEventsResponse(events: Page<FinishedTaskEventRecord>): FinishedTaskEventsV6Response =
        FinishedTaskEventsV6Response(
            totalElements = events.totalElements,
            totalPages = events.totalPages,
            page = events.number,
            contentSize = events.content.size,
            content = events.content.map { event ->
                FinishedTaskEventsV6Response.Event(
                    timestamp = event.timestamp,
                    resultState = toResultState(event.resultState),
                    taskId = event.taskId.toString()
                )
            }
        )

    private fun toResultState(resultState: ResultState) =
        when (resultState) {
            ResultState.Pending -> ResultStateV6.Pending
            ResultState.Success -> ResultStateV6.Success
            ResultState.Error -> ResultStateV6.Error
            ResultState.Aborted -> ResultStateV6.Error
        }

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
            TaskProcessingStateV6Dto(
                resultState = toResultState(resultState),
                step = step.toV6(),
                stepState = when (stepState) {
                    StepState.Queued -> StepStateV6.Queued
                    StepState.Reserved -> StepStateV6.Reserved
                    StepState.Success -> StepStateV6.Success
                    StepState.Error -> StepStateV6.Error
                    StepState.Aborted -> StepStateV6.Error
                },
                errors = errors.map { TaskErrorV6Dto(type = it.type.toV6(), description = it.description) },
                createdAt = createdAt,
                modifiedAt = modifiedAt,
                timeout = timeout
            )
        }

    private fun toBusinessPartner(businessPartner: BusinessPartnerRaw): BusinessPartnerV6Dto =
        with(businessPartner) {
            BusinessPartnerV6Dto(
                nameParts = nameParts.map {
                    NamePartV6Dto(
                        name = it.name,
                        type = when (it.type) {
                            NamePartType.LegalName -> NamePartTypeV6.LegalName
                            NamePartType.ShortName -> NamePartTypeV6.ShortName
                            NamePartType.LegalForm -> NamePartTypeV6.LegalForm
                            NamePartType.SiteName -> NamePartTypeV6.SiteName
                            NamePartType.AddressName -> NamePartTypeV6.AddressName
                        }
                    )
                },
                owningCompany = owningCompany,
                uncategorized = UncategorizedPropertiesV6Dto(
                    nameParts = uncategorized.nameParts,
                    identifiers = uncategorized.identifiers.map(::toIdentifier),
                    states = uncategorized.states.map(::toBusinessState),
                    address = uncategorized.address?.postalProperties?.let(::toPostalAddress)
                ),
                legalEntity = toLegalEntity(legalEntity),
                site = site?.let(::toSite),
                additionalAddress = additionalAddress?.postalProperties?.let(::toPostalAddress)
            )
        }

    private fun toLegalEntity(legalEntity: LegalEntityRaw): LegalEntityV6Dto =
        with(legalEntity) {
            LegalEntityV6Dto(
                bpnReference = toBpnReference(bpnReference),
                legalName = legalName,
                legalShortName = legalShortName,
                legalForm = legalForm,
                identifiers = identifiers.map(::toIdentifier),
                states = states.map(::toBusinessState),
                confidenceCriteria = toConfidenceCriteria(confidenceCriteria),
                isCatenaXMemberData = isParticipantData,
                hasChanged = hasChanged,
                legalAddress = toPostalAddress(legalAddress)
            )
        }

    private fun toSite(site: SiteRaw): SiteV6Dto =
        with(site) {
            SiteV6Dto(
                bpnReference = toBpnReference(bpnReference),
                siteName = siteName,
                states = states.map(::toBusinessState),
                confidenceCriteria = toConfidenceCriteria(confidenceCriteria),
                hasChanged = hasChanged,
                siteMainAddress = siteMainAddress?.let(::toPostalAddress)
            )
        }

    private fun toIdentifier(identifier: IdentifierRaw) =
        IdentifierV6Dto(identifier.value, identifier.type, identifier.issuingBody)

    private fun toBusinessState(state: BusinessStateRaw) =
        BusinessStateV6Dto(state.validFrom, state.validTo, state.type)

    private fun toConfidenceCriteria(confidenceCriteria: ConfidenceCriteriaRaw) =
        ConfidenceCriteriaV6Dto(
            confidenceCriteria.sharedByOwner,
            confidenceCriteria.checkedByExternalDataSource,
            confidenceCriteria.numberOfSharingMembers,
            confidenceCriteria.lastConfidenceCheckAt,
            confidenceCriteria.nextConfidenceCheckAt,
            confidenceCriteria.confidenceLevel
        )

    private fun toBpnReference(bpnReference: BpnReferenceRaw) =
        BpnReferenceV6Dto(
            bpnReference.referenceValue,
            bpnReference.desiredBpn,
            bpnReference.referenceType?.let {
                when (it) {
                    BpnReferenceType.Bpn -> BpnReferenceTypeV6.Bpn
                    BpnReferenceType.BpnRequestIdentifier -> BpnReferenceTypeV6.BpnRequestIdentifier
                }
            }
        )

    private fun toGeoCoordinate(geoCoordinate: GeoCoordinateRaw) =
        GeoCoordinateV6Dto(geoCoordinate.longitude, geoCoordinate.latitude, geoCoordinate.altitude)

    private fun toPostalAddress(postalAddress: PostalAddressRaw) =
        PostalAddressV6Dto(
            bpnReference = toBpnReference(postalAddress.bpnReference),
            addressName = postalAddress.addressName,
            identifiers = postalAddress.identifiers.map(::toIdentifier),
            states = postalAddress.states.map(::toBusinessState),
            confidenceCriteria = toConfidenceCriteria(postalAddress.confidenceCriteria),
            physicalAddress = with(postalAddress.physicalAddress) {
                PhysicalAddressV6Dto(
                    geographicCoordinates = toGeoCoordinate(geographicCoordinates),
                    country = country,
                    administrativeAreaLevel1 = administrativeAreaLevel1,
                    administrativeAreaLevel2 = administrativeAreaLevel2,
                    administrativeAreaLevel3 = administrativeAreaLevel3,
                    postalCode = postalCode,
                    city = city,
                    district = district,
                    street = StreetV6Dto(
                        street.name,
                        street.houseNumber,
                        street.houseNumberSupplement,
                        street.milestone,
                        street.direction,
                        street.namePrefix,
                        street.additionalNamePrefix,
                        street.nameSuffix,
                        street.additionalNameSuffix
                    ),
                    companyPostalCode = companyPostalCode,
                    industrialZone = industrialZone,
                    building = building,
                    floor = floor,
                    door = door,
                    taxJurisdictionCode = taxJurisdictionCode
                )
            },
            alternativeAddress = postalAddress.alternativeAddress?.let {
                AlternativeAddressV6Dto(
                    geographicCoordinates = toGeoCoordinate(it.geographicCoordinates),
                    country = it.country,
                    administrativeAreaLevel1 = it.administrativeAreaLevel1,
                    postalCode = it.postalCode,
                    city = it.city,
                    deliveryServiceType = it.deliveryServiceType,
                    deliveryServiceQualifier = it.deliveryServiceQualifier,
                    deliveryServiceNumber = it.deliveryServiceNumber
                )
            },
            hasChanged = postalAddress.hasChanged
        )
}
