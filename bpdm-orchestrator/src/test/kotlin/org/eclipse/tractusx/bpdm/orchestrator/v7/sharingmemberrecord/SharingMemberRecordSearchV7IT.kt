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

package org.eclipse.tractusx.bpdm.orchestrator.v7.sharingmemberrecord

import org.assertj.core.api.Assertions.assertThat
import org.eclipse.tractusx.bpdm.common.dto.PageDto
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.orchestrator.v7.UnscheduledOrchestratorTestBaseV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordQueryV7Request
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.sharingmember.SharingMemberRecordUpdateV7Request
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test
import java.time.Instant

class SharingMemberRecordSearchV7IT: UnscheduledOrchestratorTestBaseV7() {

    private val beforeTestingTime = Instant.now()

    /**
     * GIVEN sharing member record with undecided whether it is golden record counted or not
     * WHEN user searches for records
     * THEN user sees is record with NULL for is golden record counted
     */
    @Test
    fun `search sharing member record with undecided golden record counted`(){
        //GIVEN
        val createdTask = testDataClient.createBusinessPartnerTask(testName)

        //WHEN
        val searchResult = orchestratorClient.sharingMemberRecords.queryRecords(SharingMemberRecordQueryV7Request(beforeTestingTime), PaginationRequest())

        //THEN
        //Get sharing member record ID for golden record process services
        val sharingMemberRecordId = testDataClient.reserveBusinessPartnerTask(createdTask).recordId
        val expectedResult = PageDto(1, 1, 0, 1, listOf(SharingMemberRecordV7Dto(sharingMemberRecordId, null, Instant.now(), Instant.now())))

        assertRepo.assertSharingMemberRecordEqual(searchResult, expectedResult)
    }

    /**
     * GIVEN sharing member record which is golden record counted
     * WHEN user searches for records
     * THEN user sees is record is golden record counted
     */
    @Test
    fun `search sharing member record with is golden record counted`(){
        //GIVEN
        val createdTask = testDataClient.createBusinessPartnerTask(testName)
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask.recordId, true))

        //WHEN
        val searchResult = orchestratorClient.sharingMemberRecords.queryRecords(SharingMemberRecordQueryV7Request(beforeTestingTime), PaginationRequest())

        //THEN
        //Get sharing member record ID for golden record process services
        val sharingMemberRecordId = testDataClient.reserveBusinessPartnerTask(createdTask).recordId
        val expectedResult = PageDto(1, 1, 0, 1, listOf(SharingMemberRecordV7Dto(sharingMemberRecordId, true, Instant.now(), Instant.now())))

        assertRepo.assertSharingMemberRecordEqual(searchResult, expectedResult)
    }

    /**
     * GIVEN sharing member record which is NOT golden record counted
     * WHEN user searches for records
     * THEN user sees is record is NOT golden record counted
     */
    @Test
    fun `search sharing member record with is NOT golden record counted`(){
        //GIVEN
        val createdTask = testDataClient.createBusinessPartnerTask(testName)
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask.recordId, false))

        //WHEN
        val searchResult = orchestratorClient.sharingMemberRecords.queryRecords(SharingMemberRecordQueryV7Request(beforeTestingTime), PaginationRequest())

        //THEN
        //Get sharing member record ID for golden record process services
        val sharingMemberRecordId = testDataClient.reserveBusinessPartnerTask(createdTask).recordId
        val expectedResult = PageDto(1, 1, 0, 1, listOf(SharingMemberRecordV7Dto(sharingMemberRecordId, false, Instant.now(), Instant.now())))

        assertRepo.assertSharingMemberRecordEqual(searchResult, expectedResult)
    }

    /**
     * GIVEN sharing member records with one record updated after time X
     * WHEN user searches for only records updated after time X
     * THEN user sees is only records updated after time X
     */
    @WireNotRecorded("The test filters by a time it takes itself, which lies in the past when replayed")
    @Test
    fun `search sharing member records updated after time X`(){
        //GIVEN
        val createdTask1 = testDataClient.createBusinessPartnerTask(testName)
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask1.recordId, true))

        val createdTask2 = testDataClient.createBusinessPartnerTask(testName)
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask2.recordId, true))

        val timeX = Instant.now()

        val createdTask3 = testDataClient.createBusinessPartnerTask(testName)
        val updatedRecord = orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask3.recordId, true))

        //WHEN
        val searchResult = orchestratorClient.sharingMemberRecords.queryRecords(SharingMemberRecordQueryV7Request(timeX), PaginationRequest())

        //THEN
        //Get sharing member record ID for golden record process services
        val sharingMemberRecordId = testDataClient.reserveBusinessPartnerTasks(createdTask3.processingState.step).reservedTasks.find { it.taskId == createdTask3.taskId }!!.recordId
        val expectedResult = PageDto(1, 1, 0, 1, listOf(SharingMemberRecordV7Dto(sharingMemberRecordId, true, Instant.now(), Instant.now())))

        assertRepo.assertSharingMemberRecordEqual(searchResult, expectedResult)
        assertThat(searchResult.content.single().createdAt).isEqualTo(updatedRecord.createdAt)
        assertThat(searchResult.content.single().updatedAt).isEqualTo(updatedRecord.updatedAt)
    }

    /**
     * GIVEN sharing member records whose update order differs from their creation order
     * WHEN user searches for records
     * THEN user sees the records oldest update first
     */
    @Test
    fun `search sharing member records ordered by oldest update first`(){
        //GIVEN
        val createdTask1 = testDataClient.createBusinessPartnerTask("$testName 1")
        val createdTask2 = testDataClient.createBusinessPartnerTask("$testName 2")
        val createdTask3 = testDataClient.createBusinessPartnerTask("$testName 3")
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask2.recordId, true))
        orchestratorClient.sharingMemberRecords.update(SharingMemberRecordUpdateV7Request(createdTask1.recordId, true))

        //WHEN
        val searchResult = orchestratorClient.sharingMemberRecords.queryRecords(SharingMemberRecordQueryV7Request(beforeTestingTime), PaginationRequest())

        //THEN
        //Get sharing member record IDs for golden record process services
        val sharingMemberRecordIdsByTaskId = testDataClient.reserveBusinessPartnerTasks(createdTask1.processingState.step)
            .reservedTasks.associate { it.taskId to it.recordId }
        val expectedResult = PageDto(
            3, 1, 0, 3,
            listOf(
                SharingMemberRecordV7Dto(sharingMemberRecordIdsByTaskId[createdTask3.taskId]!!, null, Instant.now(), Instant.now()),
                SharingMemberRecordV7Dto(sharingMemberRecordIdsByTaskId[createdTask2.taskId]!!, true, Instant.now(), Instant.now()),
                SharingMemberRecordV7Dto(sharingMemberRecordIdsByTaskId[createdTask1.taskId]!!, true, Instant.now(), Instant.now())
            )
        )

        assertRepo.assertSharingMemberRecordEqual(searchResult, expectedResult)
    }
}