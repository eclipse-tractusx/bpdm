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

import tools.jackson.databind.JsonNode

/**
 * A difference between a recorded and a replayed exchange at one JSON pointer.
 *
 * A value difference is a candidate for noise; a structural difference never is.
 */
data class WireDifference(
    val path: String,
    val description: String,
    val structural: Boolean
) {
    override fun toString() = "${path.ifEmpty { "/" }}: $description"

    companion object {

        /**
         * Lists the differences of [actual] from [expected], skipping the paths in [ignored].
         *
         * With [allowAddedFields] an object in [actual] may carry fields that [expected] lacks.
         */
        fun between(expected: JsonNode, actual: JsonNode, allowAddedFields: Boolean, ignored: Set<String>): List<WireDifference> =
            collect(expected, actual, "", allowAddedFields, ignored)

        private fun collect(
            expected: JsonNode,
            actual: JsonNode,
            path: String,
            allowAddedFields: Boolean,
            ignored: Set<String>
        ): List<WireDifference> {
            if (path in ignored) return emptyList()

            return when {
                expected.isObject && actual.isObject -> {
                    val expectedFields = expected.propertyNames().filterNot { childPath(path, it) in ignored }.toSet()
                    val actualFields = actual.propertyNames().filterNot { childPath(path, it) in ignored }.toSet()
                    val removed = (expectedFields - actualFields).map { WireDifference(childPath(path, it), "removed", true) }
                    val added = if (allowAddedFields) emptyList()
                    else (actualFields - expectedFields).map { WireDifference(childPath(path, it), "added", true) }
                    val changed = (expectedFields intersect actualFields).flatMap {
                        collect(expected.get(it), actual.get(it), childPath(path, it), allowAddedFields, ignored)
                    }
                    removed + added + changed
                }

                expected.isArray && actual.isArray ->
                    if (expected.size() != actual.size())
                        listOf(WireDifference(path, "${expected.size()} entries -> ${actual.size()} entries", true))
                    else
                        (0 until expected.size()).flatMap {
                            collect(expected.get(it), actual.get(it), "$path/$it", allowAddedFields, ignored)
                        }

                expected == actual -> emptyList()
                expected.nodeType != actual.nodeType -> listOf(WireDifference(path, "${abbreviated(expected)} -> ${abbreviated(actual)}", true))
                else -> listOf(WireDifference(path, "${abbreviated(expected)} -> ${abbreviated(actual)}", false))
            }
        }

        private fun abbreviated(node: JsonNode) =
            node.toString().let { if (it.length > MAX_VALUE_LENGTH) it.take(MAX_VALUE_LENGTH) + "…" else it }

        private const val MAX_VALUE_LENGTH = 200

        private fun childPath(path: String, field: String) =
            "$path/${field.replace("~", "~0").replace("/", "~1")}"
    }
}
