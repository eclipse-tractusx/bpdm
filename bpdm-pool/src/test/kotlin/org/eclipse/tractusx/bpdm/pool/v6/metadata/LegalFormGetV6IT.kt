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

package org.eclipse.tractusx.bpdm.pool.v6.metadata

import org.assertj.core.api.Assertions
import org.eclipse.tractusx.bpdm.common.dto.PaginationRequest
import org.eclipse.tractusx.bpdm.pool.v6.UnscheduledPoolTestBaseV6
import org.eclipse.tractusx.bpdm.test.wire.WireNotRecorded
import org.junit.jupiter.api.Test

class LegalFormGetV6IT: UnscheduledPoolTestBaseV6() {

    /**
     * GIVEN legal forms
     * WHEN participant requests legal forms
     * THEN participant gets legal forms
     */
    @WireNotRecorded("The test reads metadata that earlier tests leave behind, which differs in a replay")
    @Test
    fun `search legal forms`(){
        //WHEN
        val response = poolClient.metadata.getLegalForms(PaginationRequest())

        //THEN
        Assertions.assertThat(response.content).isNotEmpty
    }
}