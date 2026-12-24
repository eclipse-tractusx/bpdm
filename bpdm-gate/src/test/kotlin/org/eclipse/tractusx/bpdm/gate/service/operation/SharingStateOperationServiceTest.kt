/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.eclipse.tractusx.bpdm.gate.service.operation

import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.eclipse.tractusx.bpdm.gate.entity.RelationDb
import org.eclipse.tractusx.bpdm.gate.entity.SharingStateDb
import org.eclipse.tractusx.bpdm.gate.mapper.orchestrator.OrchestratorInboundMapper
import org.eclipse.tractusx.bpdm.gate.model.parsed.task.RelationTaskPreparationParsed
import org.eclipse.tractusx.bpdm.gate.model.raw.relation.RelationSharingStateErrorCode
import org.eclipse.tractusx.bpdm.gate.model.raw.relation.RelationSharingStateType
import org.eclipse.tractusx.bpdm.gate.model.raw.sharingstate.BusinessPartnerSharingErrorCode
import org.eclipse.tractusx.bpdm.gate.model.raw.sharingstate.SharingStateType
import org.eclipse.tractusx.bpdm.gate.model.raw.task.GoldenRecordTaskResultRaw
import org.eclipse.tractusx.bpdm.gate.model.raw.task.RelationTaskResultRaw
import org.eclipse.tractusx.bpdm.gate.repository.RelationRepository
import org.eclipse.tractusx.bpdm.gate.repository.SharingStateRepository
import org.eclipse.tractusx.bpdm.gate.service.operation.relation.RelationSharingStateOperationService
import org.eclipse.tractusx.bpdm.gate.service.operation.sharingstate.SharingStateOperationService
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskClientRelationsStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.ResultStateV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskClientStateV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorV7Dto
import org.junit.jupiter.api.Test

class SharingStateOperationServiceTest {
    @Test
    fun `partner failure preserves messages at the limit and clears a previous error message on null`() {
        val atLimit = "a".repeat(254) + "🚚"
        val state = failPartner(atLimit)
        assertThat(state.sharingErrorMessage).isEqualTo(atLimit)
        failPartner(null, state)
        assertThat(state.sharingErrorMessage).isNull()
    }

    @Test
    fun `partner failure includes the truncation marker within the column limit`() {
        val state = failPartner("a".repeat(256))
        assertThat(state.sharingStateType).isEqualTo(SharingStateType.Error)
        assertThat(state.sharingErrorCode).isEqualTo(BusinessPartnerSharingErrorCode.SharingProcessError)
        assertThat(state.sharingErrorMessage).isEqualTo("a".repeat(252) + "...")
    }

    @Test
    fun `relation preparation and resolution truncate without splitting a supplementary character`() {
        val repository = mockk<RelationRepository>()
        every { repository.save(any<RelationDb>()) } answers { firstArg() }
        val service = RelationSharingStateOperationService(repository, mockk(relaxUnitFun = true))
        val prepared = RelationDb("first", "tenant", null, null)
        val resolved = RelationDb("second", "tenant", null, null)
        val code = RelationSharingStateErrorCode.SharingProcessError
        val prefix = "a".repeat(251) + "🚚"
        val message = prefix + "abcd"

        service.prepare(listOf(RelationTaskPreparationParsed.Failed(prepared, code, message)))
        service.fail(resolved, code, message)

        listOf(prepared, resolved).forEach { relation ->
            val state = checkNotNull(relation.sharingState)
            assertThat(state.sharingStateType).isEqualTo(RelationSharingStateType.Error)
            assertThat(state.sharingErrorCode).isEqualTo(code)
            assertThat(state.sharingErrorMessage).isEqualTo("$prefix...")
        }
    }

    @Test
    fun `orchestrator errors reach the sharing state operations without early truncation`() {
        val mapper = OrchestratorInboundMapper()
        val descriptions = listOf("a".repeat(150), "b".repeat(150))
        val partnerTask = mockk<TaskClientStateV7Dto> {
            every { taskId } returns "partner"
            every { processingState.resultState } returns ResultStateV7.Error
            every { processingState.errors } returns descriptions.map { TaskErrorV7Dto(TaskErrorTypeV7.Unspecified, it) }
        }
        val relationTask = mockk<TaskClientRelationsStateV7Dto> {
            every { taskId } returns "relation"
            every { processingState.resultState } returns ResultStateV7.Error
            every { processingState.errors } returns descriptions.map { TaskRelationsErrorV7Dto(TaskRelationsErrorTypeV7.Unspecified, it) }
        }

        val partner = mapper.toRequest(partnerTask) as GoldenRecordTaskResultRaw.Failed
        val relation = mapper.toRequest(relationTask) as RelationTaskResultRaw.Failed
        assertThat(partner.errorMessage).isEqualTo(descriptions.joinToString(" // "))
        assertThat(relation.errorMessage).isEqualTo(descriptions.joinToString())
    }

    private fun failPartner(message: String?, state: SharingStateDb = pendingPartner()): SharingStateDb {
        val repository = mockk<SharingStateRepository>()
        every { repository.save(any<SharingStateDb>()) } answers { firstArg() }
        val service = SharingStateOperationService(repository, mockk(), mockk(), mockk(relaxUnitFun = true))
        service.fail(state, BusinessPartnerSharingErrorCode.SharingProcessError, message)
        return state
    }

    private fun pendingPartner() = SharingStateDb(
        externalId = "partner",
        orchestratorRecordId = null,
        isGoldenRecordCounted = null,
        syncedIsGoldenRecordCounted = null,
        sharingStateType = SharingStateType.Pending,
        sharingErrorCode = null
    )
}
