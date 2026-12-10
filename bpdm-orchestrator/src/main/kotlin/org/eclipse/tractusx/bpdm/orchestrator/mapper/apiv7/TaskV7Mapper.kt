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

import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.BpnReferenceTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.businesspartner.NamePartTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.AddressGoldenRecordRelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.LegalEntityGoldenRecordRelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relation.SiteGoldenRecordRelationTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.relationtask.TaskRelationsErrorTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskErrorTypeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskModeV7
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepV7
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.BpnReferenceType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.businesspartner.NamePartType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.AddressGoldenRecordRelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.LegalEntityGoldenRecordRelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relation.SiteGoldenRecordRelationType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.relationtask.RelationTaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskErrorType
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskMode
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep

/**
 * Translates the enums of the v7 API to and from their domain counterparts.
 */
object TaskV7Mapper {

    fun TaskStepV7.toTaskStep(): TaskStep =
        when (this) {
            TaskStepV7.CleanAndSync -> TaskStep.CleanAndSync
            TaskStepV7.PoolSync -> TaskStep.PoolSync
            TaskStepV7.Clean -> TaskStep.Clean
        }

    fun TaskStep.toV7(): TaskStepV7 =
        when (this) {
            TaskStep.CleanAndSync -> TaskStepV7.CleanAndSync
            TaskStep.PoolSync -> TaskStepV7.PoolSync
            TaskStep.Clean -> TaskStepV7.Clean
        }

    fun TaskModeV7.toTaskMode(): TaskMode =
        when (this) {
            TaskModeV7.UpdateFromSharingMember -> TaskMode.UpdateFromSharingMember
            TaskModeV7.UpdateFromPool -> TaskMode.UpdateFromPool
        }

    fun TaskMode.toV7(): TaskModeV7 =
        when (this) {
            TaskMode.UpdateFromSharingMember -> TaskModeV7.UpdateFromSharingMember
            TaskMode.UpdateFromPool -> TaskModeV7.UpdateFromPool
        }

    fun TaskErrorTypeV7.toTaskErrorType(): TaskErrorType =
        when (this) {
            TaskErrorTypeV7.Timeout -> TaskErrorType.Timeout
            TaskErrorTypeV7.Unspecified -> TaskErrorType.Unspecified
            TaskErrorTypeV7.NaturalPersonError -> TaskErrorType.NaturalPersonError
            TaskErrorTypeV7.BpnErrorNotFound -> TaskErrorType.BpnErrorNotFound
            TaskErrorTypeV7.BpnErrorTooManyOptions -> TaskErrorType.BpnErrorTooManyOptions
            TaskErrorTypeV7.MandatoryFieldValidationFailed -> TaskErrorType.MandatoryFieldValidationFailed
            TaskErrorTypeV7.BlacklistCountryPresent -> TaskErrorType.BlacklistCountryPresent
            TaskErrorTypeV7.UnknownSpecialCharacters -> TaskErrorType.UnknownSpecialCharacters
        }

    fun TaskErrorType.toV7(): TaskErrorTypeV7 =
        when (this) {
            TaskErrorType.Timeout -> TaskErrorTypeV7.Timeout
            TaskErrorType.Unspecified -> TaskErrorTypeV7.Unspecified
            TaskErrorType.NaturalPersonError -> TaskErrorTypeV7.NaturalPersonError
            TaskErrorType.BpnErrorNotFound -> TaskErrorTypeV7.BpnErrorNotFound
            TaskErrorType.BpnErrorTooManyOptions -> TaskErrorTypeV7.BpnErrorTooManyOptions
            TaskErrorType.MandatoryFieldValidationFailed -> TaskErrorTypeV7.MandatoryFieldValidationFailed
            TaskErrorType.BlacklistCountryPresent -> TaskErrorTypeV7.BlacklistCountryPresent
            TaskErrorType.UnknownSpecialCharacters -> TaskErrorTypeV7.UnknownSpecialCharacters
        }

    fun TaskRelationsErrorTypeV7.toRelationTaskErrorType(): RelationTaskErrorType =
        when (this) {
            TaskRelationsErrorTypeV7.Timeout -> RelationTaskErrorType.Timeout
            TaskRelationsErrorTypeV7.Unspecified -> RelationTaskErrorType.Unspecified
        }

    fun RelationTaskErrorType.toV7(): TaskRelationsErrorTypeV7 =
        when (this) {
            RelationTaskErrorType.Timeout -> TaskRelationsErrorTypeV7.Timeout
            RelationTaskErrorType.Unspecified -> TaskRelationsErrorTypeV7.Unspecified
        }

    fun NamePartTypeV7.toNamePartType(): NamePartType =
        when (this) {
            NamePartTypeV7.LegalName -> NamePartType.LegalName
            NamePartTypeV7.ShortName -> NamePartType.ShortName
            NamePartTypeV7.LegalForm -> NamePartType.LegalForm
            NamePartTypeV7.SiteName -> NamePartType.SiteName
            NamePartTypeV7.AddressName -> NamePartType.AddressName
        }

    fun NamePartType.toV7(): NamePartTypeV7 =
        when (this) {
            NamePartType.LegalName -> NamePartTypeV7.LegalName
            NamePartType.ShortName -> NamePartTypeV7.ShortName
            NamePartType.LegalForm -> NamePartTypeV7.LegalForm
            NamePartType.SiteName -> NamePartTypeV7.SiteName
            NamePartType.AddressName -> NamePartTypeV7.AddressName
        }

    fun BpnReferenceTypeV7.toBpnReferenceType(): BpnReferenceType =
        when (this) {
            BpnReferenceTypeV7.Bpn -> BpnReferenceType.Bpn
            BpnReferenceTypeV7.BpnRequestIdentifier -> BpnReferenceType.BpnRequestIdentifier
        }

    fun BpnReferenceType.toV7(): BpnReferenceTypeV7 =
        when (this) {
            BpnReferenceType.Bpn -> BpnReferenceTypeV7.Bpn
            BpnReferenceType.BpnRequestIdentifier -> BpnReferenceTypeV7.BpnRequestIdentifier
        }

    fun LegalEntityGoldenRecordRelationTypeV7.toRelationType(): LegalEntityGoldenRecordRelationType =
        when (this) {
            LegalEntityGoldenRecordRelationTypeV7.IsAlternativeHeadquarterFor -> LegalEntityGoldenRecordRelationType.IsAlternativeHeadquarterFor
            LegalEntityGoldenRecordRelationTypeV7.IsManagedBy -> LegalEntityGoldenRecordRelationType.IsManagedBy
            LegalEntityGoldenRecordRelationTypeV7.IsOwnedBy -> LegalEntityGoldenRecordRelationType.IsOwnedBy
            LegalEntityGoldenRecordRelationTypeV7.IsReplacedBy -> LegalEntityGoldenRecordRelationType.IsReplacedBy
        }

    fun LegalEntityGoldenRecordRelationType.toV7(): LegalEntityGoldenRecordRelationTypeV7 =
        when (this) {
            LegalEntityGoldenRecordRelationType.IsAlternativeHeadquarterFor -> LegalEntityGoldenRecordRelationTypeV7.IsAlternativeHeadquarterFor
            LegalEntityGoldenRecordRelationType.IsManagedBy -> LegalEntityGoldenRecordRelationTypeV7.IsManagedBy
            LegalEntityGoldenRecordRelationType.IsOwnedBy -> LegalEntityGoldenRecordRelationTypeV7.IsOwnedBy
            LegalEntityGoldenRecordRelationType.IsReplacedBy -> LegalEntityGoldenRecordRelationTypeV7.IsReplacedBy
        }

    fun SiteGoldenRecordRelationTypeV7.toRelationType(): SiteGoldenRecordRelationType =
        when (this) {
            SiteGoldenRecordRelationTypeV7.IsReplacedBy -> SiteGoldenRecordRelationType.IsReplacedBy
        }

    fun SiteGoldenRecordRelationType.toV7(): SiteGoldenRecordRelationTypeV7 =
        when (this) {
            SiteGoldenRecordRelationType.IsReplacedBy -> SiteGoldenRecordRelationTypeV7.IsReplacedBy
        }

    fun AddressGoldenRecordRelationTypeV7.toRelationType(): AddressGoldenRecordRelationType =
        when (this) {
            AddressGoldenRecordRelationTypeV7.IsReplacedBy -> AddressGoldenRecordRelationType.IsReplacedBy
        }

    fun AddressGoldenRecordRelationType.toV7(): AddressGoldenRecordRelationTypeV7 =
        when (this) {
            AddressGoldenRecordRelationType.IsReplacedBy -> AddressGoldenRecordRelationTypeV7.IsReplacedBy
        }
}
