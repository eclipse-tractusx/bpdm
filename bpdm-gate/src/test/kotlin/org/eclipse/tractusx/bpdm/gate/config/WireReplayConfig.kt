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

package org.eclipse.tractusx.bpdm.gate.config

import org.eclipse.tractusx.bpdm.gate.service.application.*
import org.eclipse.tractusx.bpdm.test.wire.WireReplayConfiguration
import org.eclipse.tractusx.bpdm.test.wire.WireTriggers
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

@Configuration
@Import(WireReplayConfiguration::class)
class WireReplayConfig {

    companion object {

        @Bean
        @JvmStatic
        fun wireTriggers() = WireTriggers(
            listOf(
                GoldenRecordTaskCreationApplicationService::class.java,
                GoldenRecordTaskResolutionApplicationService::class.java,
                GoldenRecordTaskHealthCheckApplicationService::class.java,
                GoldenRecordConsistencyCheckApplicationService::class.java,
                RelationTaskCreationApplicationService::class.java,
                RelationTaskResolutionApplicationService::class.java,
                GoldenRecordUpdateApplicationService::class.java,
                GoldenRecordCountedSyncApplicationService::class.java
            )
        )
    }
}
