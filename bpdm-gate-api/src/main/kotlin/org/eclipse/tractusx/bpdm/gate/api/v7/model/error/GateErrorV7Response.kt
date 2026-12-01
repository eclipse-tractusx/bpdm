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

package org.eclipse.tractusx.bpdm.gate.api.v7.model.error

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.http.HttpStatus
import java.time.Instant

@Schema(
    description = "Error response for invalid partner upload",
    requiredProperties = ["timestamp", "status", "error", "path"]
)
class GateErrorV7Response(
    @get:Schema(description = "Timestamp of the error occurrence")
    val timestamp: Instant,
    @get:Schema(description = "HTTP status of the error response")
    val status: HttpStatus,
    @get:Schema(description = "List of error messages")
    val error: List<String>,
    @get:Schema(description = "Request path where the error occurred")
    val path: String
)