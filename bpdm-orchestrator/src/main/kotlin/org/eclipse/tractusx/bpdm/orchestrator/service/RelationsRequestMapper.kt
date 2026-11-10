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

package org.eclipse.tractusx.bpdm.orchestrator.service

import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationValidityPeriod
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsGoldenRecordTaskDb
import org.eclipse.tractusx.bpdm.orchestrator.entity.RelationsTaskErrorDb
import org.eclipse.tractusx.bpdm.orchestrator.model.request.BusinessPartnerRelationsRequest
import org.eclipse.tractusx.bpdm.orchestrator.model.request.RelationTypeRequest
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.BusinessPartnerRelationsV7Dto
import org.eclipse.tractusx.bpdm.orchestrator.mapper.v7.TaskV7Mapper.toRelationTaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.RelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorV7Dto
import org.springframework.stereotype.Service

@Service
class RelationsRequestMapper {

    fun toBusinessPartnerRelations(businessPartnerRelations: BusinessPartnerRelationsRequest) =
        with(businessPartnerRelations){
            RelationsGoldenRecordTaskDb.BusinessPartnerRelations(
                relationType = when (relationType) {
                    RelationTypeRequest.IsAlternativeHeadquarterFor -> RelationsGoldenRecordTaskDb.RelationType.IsAlternativeHeadquarterFor
                    RelationTypeRequest.IsManagedBy -> RelationsGoldenRecordTaskDb.RelationType.IsManagedBy
                    RelationTypeRequest.IsOwnedBy -> RelationsGoldenRecordTaskDb.RelationType.IsOwnedBy
                    RelationTypeRequest.IsReplacedBy -> RelationsGoldenRecordTaskDb.RelationType.IsReplacedBy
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

    fun toBusinessPartnerRelations(businessPartnerRelations: BusinessPartnerRelationsV7Dto) =
        with(businessPartnerRelations){
            RelationsGoldenRecordTaskDb.BusinessPartnerRelations(
                relationType = when (relationType) {
                    RelationTypeV7.IsAlternativeHeadquarterFor -> RelationsGoldenRecordTaskDb.RelationType.IsAlternativeHeadquarterFor
                    RelationTypeV7.IsManagedBy -> RelationsGoldenRecordTaskDb.RelationType.IsManagedBy
                    RelationTypeV7.IsOwnedBy -> RelationsGoldenRecordTaskDb.RelationType.IsOwnedBy
                    RelationTypeV7.IsReplacedBy -> RelationsGoldenRecordTaskDb.RelationType.IsReplacedBy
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

    fun toTaskError(error: TaskRelationsErrorV7Dto) =
        with(error) {
            RelationsTaskErrorDb(type = type.toRelationTaskErrorType(), description = description)
        }
}