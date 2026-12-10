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

package org.eclipse.tractusx.bpdm.gate.v7.relation

import org.eclipse.tractusx.bpdm.gate.v7.UnscheduledGateTestBaseV7
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.GateTestTypes
import org.eclipse.tractusx.bpdm.test.testdata.gate.v7.withRelationType
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class ShareLegalEntityRelationV7IT : UnscheduledGateTestBaseV7() {

    /**
     * GIVEN a legal entity relation between two records refined to additional addresses
     * WHEN the relation is shared
     * THEN the golden record process receives a relation between the BPNLs of both records
     */
    @ParameterizedTest
    @EnumSource(GateTestTypes.LegalEntityRelationType::class, names = ["IsReplacedBy"], mode = EnumSource.Mode.EXCLUDE)
    fun `share legal entity relation between additional addresses as relation between their legal entities`(
        legalEntityRelationType: GateTestTypes.LegalEntityRelationType
    ) {
        //GIVEN
        val source = testDataClient.businessPartner.upsertInput("$testName Source")
        val target = testDataClient.businessPartner.upsertInput("$testName Target")
        val relation = testDataClient.relation.upsertRelationInput(
            testData.relation.input.request.fromSeed(testName).withRelationType(legalEntityRelationType.gateRelationType)
        )
        val sourceGoldenRecord = testDataClient.businessPartner.refineToAdditionalAddressOfSite(source)
        val targetGoldenRecord = testDataClient.businessPartner.refineToAdditionalAddressOfSite(target)

        //WHEN
        val sharedRelation = testDataClient.relation.sharedRelationOf(relation.externalId, testName)

        //THEN
        val expected = testData.relation.shared.fromInput(
            relation,
            sourceBpn = sourceGoldenRecord.legalEntityParent.header.bpnl,
            targetBpn = targetGoldenRecord.legalEntityParent.header.bpnl
        )
        assertRepo.assertSharedRelation(sharedRelation, expected)
    }
}
