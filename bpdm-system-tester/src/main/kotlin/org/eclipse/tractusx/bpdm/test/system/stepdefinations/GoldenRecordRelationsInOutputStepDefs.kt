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

package org.eclipse.tractusx.bpdm.test.system.stepdefinations

import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import mu.KotlinLogging
import org.assertj.core.api.Assertions.assertThat
import org.eclipse.tractusx.bpdm.common.dto.AddressType
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.gate.api.v7.model.businesspartner.output.BusinessPartnerOutputV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.RelationValidityPeriodV7Dto
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.input.RelationPutV7Request
import org.eclipse.tractusx.bpdm.gate.api.v7.model.relation.sharingstate.RelationSharingStateTypeV7
import org.eclipse.tractusx.bpdm.test.system.utils.*
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.*
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.client.OrchestratorV7Client
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.BusinessPartnerRelationsV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationValidityPeriodV7Dto as OrchestratorRelationValidityPeriodV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepResultEntryV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsStepResultV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepV7
import java.time.LocalDate
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationTypeV7 as OrchestratorRelationType

/**
 * Steps for the "Output Reflects Golden Record Relations" feature.
 *
 * The golden records the relation connects are set up by the reused "Given record reflects ..." steps. The
 * relation itself is shared as a Gate relation input and then "established" by the test acting as the
 * cleaning service: it resolves the relation golden record task with the two golden records' BPNs, choosing
 * the legal entity BPN for legal-entity relations and the address BPN for address relations. Validity is set
 * to currently valid for the types that require it (IsManagedBy must not start in the past; IsReplacedBy
 * must be currently valid). The Then steps then poll each record's output until it reflects the relation,
 * because the relation propagates into already-shared outputs asynchronously.
 */
class GoldenRecordRelationsInOutputStepDefs(
    private val sharingMemberGates: SharingMemberGates,
    private val orchestratorClient: OrchestratorV7Client,
    private val shareActions: BusinessPartnerShareActions,
    private val taskReservationWatcher: TaskReservationWatcher,
    private val testDataFactoryGate: TestDataFactoryGateV7,
    private val assertHelper: GoldenRecordRelationAssertHelper,
    private val apiCallEvidence: ApiCallEvidence
) : SpringTestRunConfiguration() {

    companion object {
        private val logger = KotlinLogging.logger { }

        private val ADDRESS_CAPABLE_RELATION_TYPES = setOf(RelationTypeV7.IsReplacedBy)

        // A relocated address that became the headquarter may be a plain legal address or, for a site-based
        // legal entity, the combined legal and site main address.
        private val LEGAL_ADDRESS_TYPES = setOf(AddressType.LegalAddress, AddressType.LegalAndSiteMainAddress)
    }

    private val context: ScenarioContext get() = ScenarioContext.current()!!

    private fun gateOf(recordId: String) = sharingMemberGates.of(context.memberOf(recordId))
    private val scenarioName: String get() = context.scenarioName

    // -------------------------------------------------------------------------
    // Given
    // -------------------------------------------------------------------------

    // The relation scenarios do not care about the records' master data, so these Given steps omit it and the
    // implementation derives a master data seed from the entity label. All records are shared as own company
    // data so their legal entities become dataspace participants (required by an IsManagedBy managing entity);
    // the "own company record" wording makes that explicit where a scenario relies on it.

    @Given("record {string} reflects legal entity {string}")
    fun `given record reflects legal entity`(recordId: String, legalEntityId: String) {
        logger.info { "[$scenarioName] Given: record '$recordId' reflects legal entity '$legalEntityId'" }
        shareAndRefineLegalEntity(recordId, legalEntityId)
    }

    @Given("own company record {string} reflects legal entity {string}")
    fun `given own company record reflects legal entity`(recordId: String, legalEntityId: String) {
        logger.info { "[$scenarioName] Given: own company record '$recordId' reflects legal entity '$legalEntityId'" }
        shareAndRefineLegalEntity(recordId, legalEntityId)
    }

    @Given("record {string} reflects additional address {string} of legal entity {string}")
    fun `given record reflects additional address of legal entity`(recordId: String, addressId: String, legalEntityId: String) {
        logger.info {
            "[$scenarioName] Given: record '$recordId' reflects additional address '$addressId' of legal entity '$legalEntityId'"
        }
        shareActions.upload(recordId, isOwnCompanyData = true)
        val addressWithParent = shareActions.refineAsAdditionalAddressOfLegalEntity(
            recordId,
            masterDataSeed = addressId,
            additionalAddressLabel = addressId,
            legalEntityLabel = legalEntityId
        )
        context.legalEntities[legalEntityId] = addressWithParent.legalEntity
        context.additionalLegalEntityAddresses[addressId] = addressWithParent
    }

    @Given("record {string} reflects additional address {string} of the existing legal entity {string}")
    fun `given record reflects additional address of existing legal entity`(recordId: String, addressId: String, legalEntityId: String) {
        logger.info {
            "[$scenarioName] Given: record '$recordId' reflects additional address '$addressId' of the existing " +
                "legal entity '$legalEntityId'"
        }
        // Attach the additional address to the legal entity golden record an earlier step already refined, so
        // both addresses share one legal entity - required for an IsReplacedBy relation between them.
        shareActions.upload(recordId, isOwnCompanyData = true)
        val addressWithParent = shareActions.refineAsAdditionalAddressOfExistingLegalEntity(
            recordId,
            masterDataSeed = addressId,
            additionalAddressLabel = addressId,
            parentLegalEntityLabel = legalEntityId,
            scriptCode = "CHINESE_SIMPLIFIED"
        )
        context.addressBpnByLabel[addressId] = addressWithParent.address.address.bpna
    }

    @Given("record {string} reflects site {string} of legal entity {string}")
    fun `given record reflects site of legal entity`(recordId: String, siteId: String, legalEntityId: String) {
        logger.info { "[$scenarioName] Given: record '$recordId' reflects site '$siteId' of legal entity '$legalEntityId'" }
        // Distinct site labels under one legal entity label land on two sites of the same Pool legal entity,
        // which an IsReplacedBy relation between sites requires.
        shareActions.upload(recordId, isOwnCompanyData = true)
        val siteWithParent = shareActions.refineAsSite(
            recordId,
            masterDataSeed = siteId,
            siteLabel = siteId,
            legalEntityLabel = legalEntityId
        )
        context.legalEntities[legalEntityId] = siteWithParent.legalEntity
        context.sites[siteId] = siteWithParent
    }

    @Given("record {string} reflects legal entity {string} with legal address {string}")
    fun `given record reflects legal entity with legal address`(recordId: String, legalEntityId: String, legalAddressId: String) {
        logger.info {
            "[$scenarioName] Given: record '$recordId' reflects legal entity '$legalEntityId' with legal address '$legalAddressId'"
        }
        // Like the plain legal entity Given, but the legal address is named so a later step can assert how its
        // role changes (e.g. a headquarter relocation turning it into an additional address).
        shareActions.upload(recordId, isOwnCompanyData = true)
        val legalEntity = shareActions.refineAsLegalEntity(recordId, masterDataSeed = legalEntityId, legalEntityLabel = legalEntityId)
        context.legalEntities[legalEntityId] = legalEntity
        context.addressBpnByLabel[legalAddressId] = legalEntity.legalAddress.bpna
    }

    private fun shareAndRefineLegalEntity(recordId: String, legalEntityId: String) {
        shareActions.upload(recordId, isOwnCompanyData = true)
        val legalEntity = shareActions.refineAsLegalEntity(recordId, masterDataSeed = legalEntityId, legalEntityLabel = legalEntityId)
        context.legalEntities[legalEntityId] = legalEntity
    }

    // -------------------------------------------------------------------------
    // When
    // -------------------------------------------------------------------------

    @When("the sharing member shares relation {string} of type {string} from {string} to {string}")
    fun `when shares relation`(relationId: String, relationType: String, sourceRecordId: String, targetRecordId: String) {
        logger.info {
            "[$scenarioName] When: the sharing member shares relation '$relationId' of type '$relationType' " +
                "from '$sourceRecordId' to '$targetRecordId'"
        }
        shareRelation(relationId, relationType, sourceRecordId, targetRecordId, currentlyValid = false)
    }

    @When("the sharing member shares relation {string} of type {string} from {string} to {string} with validity starting now and not in the past")
    fun `when shares relation valid from now`(relationId: String, relationType: String, sourceRecordId: String, targetRecordId: String) {
        logger.info {
            "[$scenarioName] When: the sharing member shares relation '$relationId' of type '$relationType' " +
                "from '$sourceRecordId' to '$targetRecordId' with validity starting now"
        }
        // IsManagedBy validity must not start in the past, so the relation is shared currently valid (today).
        shareRelation(relationId, relationType, sourceRecordId, targetRecordId, currentlyValid = true)
    }

    @When("the sharing member shares relation {string} of type {string} from {string} to {string} effective immediately")
    fun `when shares relation effective immediately`(relationId: String, relationType: String, sourceRecordId: String, targetRecordId: String) {
        logger.info {
            "[$scenarioName] When: the sharing member shares relation '$relationId' of type '$relationType' " +
                "from '$sourceRecordId' to '$targetRecordId' effective immediately"
        }
        // IsReplacedBy must be currently valid, and the ultimate owner resolution only follows currently valid
        // IsOwnedBy relations, so the relation is shared effective immediately (today).
        shareRelation(relationId, relationType, sourceRecordId, targetRecordId, currentlyValid = true)
    }

    @When("the sharing member shares relation {string} of type {string} from {string} to {string} valid from {string} to {string} and from {string} to {string}")
    fun `when shares relation with two validity periods`(
        relationId: String,
        relationType: String,
        sourceRecordId: String,
        targetRecordId: String,
        firstValidFrom: String,
        firstValidTo: String,
        secondValidFrom: String,
        secondValidTo: String
    ) {
        logger.info {
            "[$scenarioName] When: the sharing member shares relation '$relationId' of type '$relationType' from " +
                "'$sourceRecordId' to '$targetRecordId' valid from $firstValidFrom to $firstValidTo and from $secondValidFrom to $secondValidTo"
        }
        val validityPeriods = listOf(
            RelationValidityPeriodV7Dto(validFrom = LocalDate.parse(firstValidFrom), validTo = LocalDate.parse(firstValidTo)),
            RelationValidityPeriodV7Dto(validFrom = LocalDate.parse(secondValidFrom), validTo = LocalDate.parse(secondValidTo))
        )
        shareRelation(relationId, relationType, sourceRecordId, targetRecordId, validityPeriods)
    }

    private fun shareRelation(relationId: String, relationType: String, sourceRecordId: String, targetRecordId: String, currentlyValid: Boolean) {
        val validityPeriods = if (currentlyValid) listOf(RelationValidityPeriodV7Dto(validFrom = LocalDate.now(), validTo = null)) else null
        shareRelation(relationId, relationType, sourceRecordId, targetRecordId, validityPeriods)
    }

    // Without stated validity periods the relation keeps the ones its test data seed generates.
    private fun shareRelation(
        relationId: String,
        relationType: String,
        sourceRecordId: String,
        targetRecordId: String,
        validityPeriods: List<RelationValidityPeriodV7Dto>?
    ) {
        val baseEntry = testDataFactoryGate.relation.input.request
            .fromSeed("$relationId${context.scenarioSuffix}")
            .withExternalId(context.runId(relationId))
            .withRelationType(RelationTypeV7.valueOf(relationType))
            .withSource(context.runId(sourceRecordId))
            .withTarget(context.runId(targetRecordId))
        val entry = validityPeriods?.let { baseEntry.withValidityPeriods(it) } ?: baseEntry

        val request = RelationPutV7Request(listOf(entry))
        val response = gateOf(sourceRecordId).relation.put(true, request)
        apiCallEvidence.attach("PUT", "/v7/input/relations", request = request, response = response)
        context.relations[relationId] = RelationState(
            submittedEntry = entry,
            sourceRecordId = sourceRecordId,
            targetRecordId = targetRecordId
        )
    }

    @When("the golden record process establishes relation {string}")
    fun `when establishes relation`(relationId: String) {
        logger.info { "[$scenarioName] When: the golden record process establishes relation '$relationId'" }
        val relationState = context.relations[relationId]!!
        val runId = context.runId(relationId)

        val gate = gateOf(relationState.sourceRecordId)
        gate.sharingStates.waitForRelationTaskId(relationId)
        val relationSharingStatePage = gate.relationSharingState.get(
            externalIds = listOf(runId), sharingStateTypes = null, updatedAfter = null, paginationRequest = PaginationRequest()
        )
        apiCallEvidence.attach("GET", "/v7/relations/sharing-state", request = mapOf("externalIds" to listOf(runId)), response = relationSharingStatePage)
        val taskId = relationSharingStatePage.content.single().taskId!!
        taskReservationWatcher.waitForReservedRelationTask(taskId)

        val sourceOutput = goldenRecordOutputOf(relationState.sourceRecordId)
        val targetOutput = goldenRecordOutputOf(relationState.targetRecordId)
        val (sourceBpn, targetBpn) = goldenRecordBpnsOf(relationState.submittedEntry.relationType, sourceOutput, targetOutput)

        orchestratorClient.relationsGoldenRecordTasks.resolveStepResults(
            TaskRelationsStepResultV7Request(TaskStepV7.CleanAndSync, listOf(
                TaskRelationsStepResultEntryV7Dto(taskId, BusinessPartnerRelationsV7Dto(
                    relationType = OrchestratorRelationType.valueOf(relationState.submittedEntry.relationType.name),
                    businessPartnerSourceBpn = sourceBpn,
                    businessPartnerTargetBpn = targetBpn,
                    validityPeriods = relationState.submittedEntry.validityPeriods.map { OrchestratorRelationValidityPeriodV7Dto(it.validFrom, it.validTo) },
                    reasonCode = relationState.submittedEntry.reasonCode
                ))
            ))
        )

        gate.sharingStates.waitForRelationCompletedState(relationId)
        context.relations[relationId] = relationState.copy(resolvedSourceBpn = sourceBpn, resolvedTargetBpn = targetBpn)
    }

    // -------------------------------------------------------------------------
    // Then
    // -------------------------------------------------------------------------

    @Then("{string} output reflects the legal entity golden record relation {string}")
    fun `then output reflects legal entity relation`(recordId: String, relationId: String) {
        logger.info { "[$scenarioName] Then: '$recordId' output reflects the legal entity golden record relation '$relationId'" }
        assertHelper.assertLegalEntityRelationReflected(recordId, context.relations[relationId]!!)
    }

    @Then("{string} output reflects the site golden record relation {string}")
    fun `then output reflects site relation`(recordId: String, relationId: String) {
        logger.info { "[$scenarioName] Then: '$recordId' output reflects the site golden record relation '$relationId'" }
        assertHelper.assertSiteRelationReflected(recordId, context.relations[relationId]!!)
    }

    @Then("{string} output reflects the address golden record relation {string}")
    fun `then output reflects address relation`(recordId: String, relationId: String) {
        logger.info { "[$scenarioName] Then: '$recordId' output reflects the address golden record relation '$relationId'" }
        assertHelper.assertAddressRelationReflected(recordId, context.relations[relationId]!!)
    }

    @Then("relation {string} output reflects the established golden record relation")
    fun `then relation output reflects established relation`(relationId: String) {
        logger.info { "[$scenarioName] Then: relation '$relationId' output reflects the established golden record relation" }
        assertHelper.assertRelationOutputReflectsEstablished(relationId, context.relations[relationId]!!)
    }

    @Then("relation {string} sharing fails in the golden record process")
    fun `then relation sharing fails`(relationId: String) {
        logger.info { "[$scenarioName] Then: relation '$relationId' sharing fails in the golden record process" }
        val relationState = context.relations[relationId]!!
        val sharingState = gateOf(relationState.sourceRecordId).sharingStates.waitForRelationCompletedState(relationId)
        assertThat(sharingState)
            .describedAs("sharing state of relation '%s'", relationId)
            .isEqualTo(RelationSharingStateTypeV7.Error)
    }

    @Then("record {string} reflects {string} as legal address of {string}")
    fun `then record reflects address as legal address`(recordId: String, addressId: String, legalEntityId: String) {
        logger.info { "[$scenarioName] Then: record '$recordId' reflects '$addressId' as legal address of '$legalEntityId'" }
        assertHelper.assertRecordReflectsAddressAs(recordId, LEGAL_ADDRESS_TYPES)
    }

    @Then("record {string} reflects {string} as additional address of {string}")
    fun `then record reflects address as additional address`(recordId: String, addressId: String, legalEntityId: String) {
        logger.info { "[$scenarioName] Then: record '$recordId' reflects '$addressId' as additional address of '$legalEntityId'" }
        assertHelper.assertRecordReflectsAddressAs(recordId, setOf(AddressType.AdditionalAddress))
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private fun goldenRecordOutputOf(recordId: String): BusinessPartnerOutputV7Dto {
        val runId = context.runId(recordId)
        val outputPage = gateOf(recordId).businessParters.getBusinessPartnersOutput(listOf(runId))
        apiCallEvidence.attach("POST", "/v7/output/business-partners/search", request = listOf(runId), response = outputPage)
        return outputPage.content.single()
    }

    /**
     * The BPN pair to establish the relation between, chosen the same way the Gate routes the golden record task:
     * IsReplacedBy holds between legal entities, between sites and between addresses, so the relation type alone
     * does not decide which - the two records' address types do.
     */
    private fun goldenRecordBpnsOf(
        relationType: RelationTypeV7,
        sourceOutput: BusinessPartnerOutputV7Dto,
        targetOutput: BusinessPartnerOutputV7Dto
    ): Pair<String, String> {
        val outputs = listOf(sourceOutput, targetOutput)
        val bothLegalEntities = outputs.all { it.address.addressType in LEGAL_ADDRESS_TYPES }
        val bothSiteMain = outputs.all { it.address.addressType == AddressType.SiteMainAddress }

        return when {
            relationType !in ADDRESS_CAPABLE_RELATION_TYPES || bothLegalEntities ->
                requireNotNull(sourceOutput.legalEntity.legalEntityBpn) { "Golden record relation source must have a legal entity BPN" } to
                    requireNotNull(targetOutput.legalEntity.legalEntityBpn) { "Golden record relation target must have a legal entity BPN" }
            bothSiteMain ->
                siteBpnOf(sourceOutput) to siteBpnOf(targetOutput)
            else ->
                requireNotNull(sourceOutput.address.addressBpn) { "Golden record relation source must have an address BPN" } to
                    requireNotNull(targetOutput.address.addressBpn) { "Golden record relation target must have an address BPN" }
        }
    }

    private fun siteBpnOf(output: BusinessPartnerOutputV7Dto): String =
        output.site?.siteBpn ?: error("record output '${output.externalId}' must have a site to take part in a site relation")
}
