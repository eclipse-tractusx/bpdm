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

package org.eclipse.tractusx.bpdm.test.system.config

import org.eclipse.tractusx.bpdm.test.system.utils.ApiCallEvidence
import org.eclipse.tractusx.bpdm.test.system.utils.BusinessPartnerShareActions
import org.eclipse.tractusx.bpdm.test.system.utils.ConfidenceAssertHelper
import org.eclipse.tractusx.bpdm.test.system.utils.GoldenRecordRelationAssertHelper
import org.eclipse.tractusx.bpdm.test.system.utils.ShareOwnCompanyDataTestDataGenerator
import org.eclipse.tractusx.bpdm.test.system.utils.SharingMemberGates
import org.eclipse.tractusx.bpdm.test.system.utils.TaskReservationWatcher
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.client.OrchestratorV7Client
import org.eclipse.tractusx.bpdm.test.testdata.gate.GateInputFactory
import org.eclipse.tractusx.bpdm.test.testdata.gate.TestMetadata
import org.eclipse.tractusx.bpdm.test.testdata.gate.TestRunData
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.BusinessPartnerInputDtoV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.BusinessPartnerInputRequestV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.BusinessPartnerOutputDtoV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.GateAssertRepositoryV7
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.GateTestMetadataV7
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.PageChangeLogV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.RelationInputRequestV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.RelationOutputDtoV7Factory
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.TestDataFactoryGateV7
import org.eclipse.tractusx.bpdm.test.testdata.orchestrator.RefinementTestDataFactory
import org.eclipse.tractusx.bpdm.test.testdata.pool.PoolDataHelper
import org.eclipse.tractusx.bpdm.test.testdata.pool.TestMetadataV7
import org.eclipse.tractusx.bpdm.test.testdata.pool.v7.PoolRequestFactoryV7
import org.eclipse.tractusx.bpdm.test.testdata.pool.v7.PoolResponseFactoryV7
import org.eclipse.tractusx.bpdm.test.util.InstantSecondsComparator
import org.eclipse.tractusx.bpdm.test.util.LocalDatetimeSecondsComparator
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Lazy
import tools.jackson.databind.json.JsonMapper
import java.time.Instant
import org.eclipse.tractusx.bpdm.pool.api.v7.client.PoolV7Client
import org.eclipse.tractusx.bpdm.pool.api.v7.model.metadata.ReasonCodeV7Dto

/**
 * The test data and assertion helpers the step definitions share.
 *
 * Built lazily, because [testMetadataV7] reads the metadata the Pool holds: were it built with the context,
 * reaching the Pool would be a condition of the run starting at all, and a scenario that says why the Pool
 * cannot be reached could never run to say it.
 */
@Lazy
@Configuration
class TestDataConfiguration {

    @Bean
    fun testMetadata(): TestMetadata {
        val testMetadata = TestMetadata(
            identifierTypes = listOf("EU_VAT_ID_DE", "DUNS_ID"),
            legalForms = listOf("SCE1", "SGST"),
            adminAreas = listOf("DE-BW", "DE-BY"),
            reasonCodes = listOf("HEADQUARTER_RELOCATION"),
            countries = listOf("DE")
        )


        return testMetadata
    }

    @Bean
    fun unsupportedCountry(@Value("\${bpdm.test-data.unsupported-country:ZZ}") countryCode: String): UnsupportedCountry =
        UnsupportedCountry(countryCode)

    @Bean
    fun gateTestDataFactory(testMetadata: TestMetadata, testRunData: TestRunData): GateInputFactory {
        return GateInputFactory(testMetadata, testRunData)
    }

    @Bean
    fun testRunData(): TestRunData {
        return TestRunData(Instant.now())
    }

    @Bean
    fun taskReservationWatcher(orchestrationApiClient: OrchestratorV7Client, polling: PollingConfigProperties): TaskReservationWatcher {
        return TaskReservationWatcher(orchestrationApiClient, polling)
    }

    @Bean
    fun testMetadataV7(poolClient: PoolV7Client): TestMetadataV7 {
        val poolDataHelper = PoolDataHelper(poolClient, listOf(
            ReasonCodeV7Dto("HEADQUARTER_RELOCATION", "HEADQUARTER_RELOCATION description")
        ))
        return poolDataHelper.createTestDataEnvironment().metadata
    }

    @Bean
    fun poolRequestFactoryV7(testMetadataV7: TestMetadataV7): PoolRequestFactoryV7 {
        return PoolRequestFactoryV7(testMetadataV7)
    }

    @Bean
    fun poolResponseFactoryV7(testMetadataV7: TestMetadataV7): PoolResponseFactoryV7 {
        return PoolResponseFactoryV7(testMetadataV7)
    }

    @Bean
    fun refinementTestDataFactory(): RefinementTestDataFactory {
        return RefinementTestDataFactory()
    }

    @Bean
    fun gateTestMetadataV7(): GateTestMetadataV7 {
        return GateTestMetadataV7(
            identifierTypes = listOf("EU_VAT_ID_DE", "DUNS_ID"),
            legalForms = listOf("SCE1", "SGST"),
            adminAreas = listOf("DE-BW", "DE-BY"),
            scriptVariants = listOf("CHINESE_SIMPLIFIED", "CHINESE_TRADITIONAL", "KANJI", "HANGUL"),
            reasonCodes = listOf("HEADQUARTER_RELOCATION"),
            countries = listOf("DE")
        )
    }

    @Bean
    fun businessPartnerInputRequestV7Factory(gateTestMetadataV7: GateTestMetadataV7): BusinessPartnerInputRequestV7Factory {
        return BusinessPartnerInputRequestV7Factory(gateTestMetadataV7)
    }

    @Bean
    fun businessPartnerInputDtoV7Factory(): BusinessPartnerInputDtoV7Factory {
        return BusinessPartnerInputDtoV7Factory()
    }

    @Bean
    fun businessPartnerOutputDtoV7Factory(): BusinessPartnerOutputDtoV7Factory {
        return BusinessPartnerOutputDtoV7Factory()
    }

    @Bean
    fun relationInputRequestV7Factory(gateTestMetadataV7: GateTestMetadataV7): RelationInputRequestV7Factory {
        return RelationInputRequestV7Factory(gateTestMetadataV7)
    }

    @Bean
    fun relationOutputDtoV7Factory(): RelationOutputDtoV7Factory {
        return RelationOutputDtoV7Factory()
    }

    @Bean
    fun pageChangeLogV7Factory(): PageChangeLogV7Factory {
        return PageChangeLogV7Factory()
    }

    @Bean
    fun testDataFactoryGateV7(
        businessPartnerInputRequestV7Factory: BusinessPartnerInputRequestV7Factory,
        businessPartnerInputDtoV7Factory: BusinessPartnerInputDtoV7Factory,
        businessPartnerOutputDtoV7Factory: BusinessPartnerOutputDtoV7Factory,
        relationInputRequestV7Factory: RelationInputRequestV7Factory,
        relationOutputDtoV7Factory: RelationOutputDtoV7Factory,
        pageChangeLogV7Factory: PageChangeLogV7Factory
    ): TestDataFactoryGateV7 {
        return TestDataFactoryGateV7(
            businessPartnerInputRequestV7Factory,
            businessPartnerInputDtoV7Factory,
            businessPartnerOutputDtoV7Factory,
            relationInputRequestV7Factory,
            relationOutputDtoV7Factory,
            pageChangeLogV7Factory
        )
    }

    @Bean
    fun shareOwnCompanyDataTestDataGenerator(
        poolRequestFactoryV7: PoolRequestFactoryV7,
        poolResponseFactoryV7: PoolResponseFactoryV7,
        refinementTestDataFactory: RefinementTestDataFactory,
        testDataFactoryGateV7: TestDataFactoryGateV7
    ): ShareOwnCompanyDataTestDataGenerator {
        return ShareOwnCompanyDataTestDataGenerator(
            poolRequestFactoryV7,
            poolResponseFactoryV7,
            refinementTestDataFactory,
            testDataFactoryGateV7
        )
    }

    @Bean
    fun gateAssertRepositoryV7(): GateAssertRepositoryV7{
        val instantSecondsComparator = InstantSecondsComparator()
        val localDatetimeSecondsComparator = LocalDatetimeSecondsComparator(instantSecondsComparator)
        return GateAssertRepositoryV7(instantSecondsComparator, localDatetimeSecondsComparator)
    }

    @Bean
    fun apiCallEvidence(jsonMapper: JsonMapper): ApiCallEvidence {
        return ApiCallEvidence(jsonMapper)
    }

    @Bean
    fun confidenceAssertHelper(
        sharingMemberGates: SharingMemberGates,
        apiCallEvidence: ApiCallEvidence,
        polling: PollingConfigProperties
    ): ConfidenceAssertHelper {
        return ConfidenceAssertHelper(sharingMemberGates, apiCallEvidence, polling)
    }

    @Bean
    fun goldenRecordRelationAssertHelper(
        sharingMemberGates: SharingMemberGates,
        apiCallEvidence: ApiCallEvidence
    ): GoldenRecordRelationAssertHelper {
        return GoldenRecordRelationAssertHelper(sharingMemberGates, apiCallEvidence)
    }

    @Bean
    fun businessPartnerShareActions(
        sharingMemberGates: SharingMemberGates,
        orchestratorClient: OrchestratorV7Client,
        testDataGenerator: ShareOwnCompanyDataTestDataGenerator,
        taskReservationWatcher: TaskReservationWatcher,
        apiCallEvidence: ApiCallEvidence
    ): BusinessPartnerShareActions{
        return BusinessPartnerShareActions(
            sharingMemberGates,
            orchestratorClient,
            testDataGenerator,
            taskReservationWatcher,
            apiCallEvidence
        )
    }
}

/**
 * A country code the Pool's country catalogue does not list. Defaults to `ZZ`, which is no ISO 3166-1 code; an
 * environment whose operator added `ZZ` to the catalogue sets `bpdm.test-data.unsupported-country` instead.
 */
data class UnsupportedCountry(val code: String)
