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

package org.eclipse.tractusx.bpdm.orchestrator.config

import org.eclipse.tractusx.bpdm.orchestrator.api.v6.model.task.TaskStepV6
import org.eclipse.tractusx.bpdm.orchestrator.api.v7.model.task.TaskStepV7
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv6.TaskV6Mapper.toTaskStep
import org.eclipse.tractusx.bpdm.orchestrator.mapper.apiv7.TaskV7Mapper.toTaskStep
import org.eclipse.tractusx.bpdm.orchestrator.model.raw.task.TaskStep
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service

/**
 * Grants reserving tasks and resolving their results per step to the authorities the permission configuration names.
 * Its methods are reached only through the controllers' `@PreAuthorize` expressions, which the compiler cannot see.
 */
@Service
class StepSecurityService(
    private val permissionConfigProperties: PermissionConfigProperties
) {

    private val defaultPermissions = PermissionConfigProperties()

    /**
     * Denies access unless the authentication holds the authority to reserve tasks in the step.
     */
    @Suppress("unused")
    fun assertHasReservationAuthority(authentication: Authentication, step: TaskStepV7) =
        assertHasAuthority(authentication, reservationAuthority(step.toTaskStep()))

    /**
     * Denies access unless the authentication holds the authority to resolve results in the step.
     */
    @Suppress("unused")
    fun assertHasResultAuthority(authentication: Authentication, step: TaskStepV7) =
        assertHasAuthority(authentication, resultAuthority(step.toTaskStep()))

    /**
     * Denies access unless the authentication holds the authority to reserve tasks in the step.
     */
    @Suppress("unused")
    fun assertHasReservationAuthority(authentication: Authentication, step: TaskStepV6) =
        assertHasAuthority(authentication, reservationAuthority(step.toTaskStep()))

    /**
     * Denies access unless the authentication holds the authority to resolve results in the step.
     */
    @Suppress("unused")
    fun assertHasResultAuthority(authentication: Authentication, step: TaskStepV6) =
        assertHasAuthority(authentication, resultAuthority(step.toTaskStep()))

    private fun reservationAuthority(step: TaskStep): String? =
        permissionConfigProperties.reservation[step] ?: defaultPermissions.reservation[step]

    private fun resultAuthority(step: TaskStep): String? =
        permissionConfigProperties.result[step] ?: defaultPermissions.result[step]

    private fun assertHasAuthority(authentication: Authentication, expectedAuthority: String?) {
        val authorities = authentication.authorities.mapNotNull { it.authority?.uppercase() }

        expectedAuthority?.uppercase().takeIf { it in authorities }
            ?: throw AccessDeniedException("Insufficient permissions")
    }
}
