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

import org.springframework.web.util.UriUtils
import tools.jackson.databind.JsonNode

/**
 * A difference between a recorded and a replayed exchange at one JSON pointer.
 */
data class WireDifference(
    val path: String,
    val description: String
) {
    override fun toString() = "${path.ifEmpty { "/" }}: $description"

    companion object {

        /**
         * Lists the differences of [actual] from [expected]; two values of the same [WireVolatileShape] count as equal and are
         * reported to [onVolatile] instead.
         *
         * The entries of a list may come in any order. With [allowAddedFields] an object in [actual] may carry fields that
         * [expected] lacks.
         */
        fun between(
            expected: JsonNode,
            actual: JsonNode,
            allowAddedFields: Boolean,
            onVolatile: (expected: String, actual: String) -> Unit = { _, _ -> }
        ): List<WireDifference> =
            collect(expected, actual, "", allowAddedFields, onVolatile)

        private fun collect(
            expected: JsonNode,
            actual: JsonNode,
            path: String,
            allowAddedFields: Boolean,
            onVolatile: (String, String) -> Unit
        ): List<WireDifference> =
            when {
                expected.isObject && actual.isObject -> {
                    val expectedFields = expected.propertyNames().toSet()
                    val actualFields = actual.propertyNames().toSet()
                    val removed = (expectedFields - actualFields).map { WireDifference(childPath(path, it), "removed") }
                    val added = if (allowAddedFields) emptyList()
                    else (actualFields - expectedFields).map { WireDifference(childPath(path, it), "added") }
                    val changed = (expectedFields intersect actualFields).flatMap {
                        collect(expected.get(it), actual.get(it), childPath(path, it), allowAddedFields, onVolatile)
                    }
                    removed + added + changed
                }

                expected.isArray && actual.isArray ->
                    if (expected.size() != actual.size())
                        listOf(WireDifference(path, "${expected.size()} entries -> ${actual.size()} entries"))
                    else
                        collectArray(expected, actual, path, allowAddedFields, onVolatile)

                expected == actual -> emptyList()
                expected.isString && actual.isString && WireVolatileShape.same(expected.asString(), actual.asString()) -> {
                    onVolatile(expected.asString(), actual.asString())
                    emptyList()
                }
                else -> listOf(WireDifference(path, "${abbreviated(expected)} -> ${abbreviated(actual)}"))
            }

        // Matches the entries by position, or else in any order: some collections come back in no stable order, and their
        // order is not part of the wire format.
        private fun collectArray(
            expected: JsonNode,
            actual: JsonNode,
            path: String,
            allowAddedFields: Boolean,
            onVolatile: (String, String) -> Unit
        ): List<WireDifference> {
            val volatilePairs = mutableListOf<Pair<String, String>>()
            val positional = (0 until expected.size()).flatMap {
                collect(expected.get(it), actual.get(it), "$path/$it", allowAddedFields) { e, a -> volatilePairs += e to a }
            }
            if (positional.isNotEmpty()) {
                volatilePairs.clear()
                val unmatched = (0 until actual.size()).toMutableList()
                for (index in 0 until expected.size()) {
                    val match = unmatched.firstOrNull { candidate ->
                        val candidatePairs = mutableListOf<Pair<String, String>>()
                        collect(expected.get(index), actual.get(candidate), "$path/$index", allowAddedFields) { e, a -> candidatePairs += e to a }
                            .isEmpty()
                            .also { matched -> if (matched) volatilePairs += candidatePairs }
                    } ?: return positional
                    unmatched.remove(match)
                }
            }
            volatilePairs.forEach { (e, a) -> onVolatile(e, a) }
            return emptyList()
        }

        private fun abbreviated(node: JsonNode) =
            node.toString().let { if (it.length > MAX_VALUE_LENGTH) it.take(MAX_VALUE_LENGTH) + "…" else it }

        private const val MAX_VALUE_LENGTH = 200

        private fun childPath(path: String, field: String) =
            "$path/${field.replace("~", "~0").replace("/", "~1")}"
    }
}

/**
 * The shapes of values that differ from run to run, such as timestamps and generated identifiers: two values of the same
 * shape match, so that only a change of shape counts as a difference.
 */
enum class WireVolatileShape(private val pattern: Regex) {
    INSTANT(Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)?Z""")),
    OFFSET_DATE_TIME(Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)?[+-]\d{2}:\d{2}""")),
    LOCAL_DATE_TIME(Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)?""")),
    UUID(Regex("""[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"""));

    companion object {

        /**
         * Finds the shape of [value], also when it is URL-encoded, or returns null for a value that is expected to repeat.
         */
        fun of(value: String): WireVolatileShape? {
            val decoded = if ('%' in value) UriUtils.decode(value, Charsets.UTF_8) else value
            return entries.firstOrNull { it.pattern.matches(decoded) }
        }

        /**
         * Whether [expected] and [actual] are values of the same volatile shape.
         */
        fun same(expected: String, actual: String): Boolean = of(expected)?.let { it == of(actual) } ?: false
    }
}
