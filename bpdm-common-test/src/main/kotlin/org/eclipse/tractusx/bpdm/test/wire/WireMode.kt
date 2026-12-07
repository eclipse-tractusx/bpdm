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

package org.eclipse.tractusx.bpdm.test.wire

import java.nio.file.Path

/**
 * What the wire regression check does in this test run, chosen by the system property `wire.mode`.
 */
enum class WireMode(val propertyValue: String) {
    OFF("off"),
    RECORD("record"),
    LEARN_NOISE("learn-noise"),
    REPLAY("replay");

    companion object {
        private const val MODE_PROPERTY = "wire.mode"
        private const val DIRECTORY_PROPERTY = "wire.directory"
        private val DEFAULT_DIRECTORY = Path.of("target", "wire")

        /**
         * Reads the mode of this test run, which is off unless the system property says otherwise.
         */
        fun current(): WireMode {
            val value = System.getProperty(MODE_PROPERTY)?.takeIf { it.isNotBlank() } ?: return OFF
            return entries.firstOrNull { it.propertyValue == value }
                ?: throw IllegalArgumentException("Unknown $MODE_PROPERTY '$value', expected one of ${entries.map { it.propertyValue }}")
        }

        /**
         * Resolves the directory the cassettes are written to and replayed from, `target/wire` unless `wire.directory` is set.
         */
        fun cassetteDirectory(): Path =
            System.getProperty(DIRECTORY_PROPERTY)?.takeIf { it.isNotBlank() }?.let { Path.of(it) } ?: DEFAULT_DIRECTORY
    }
}
