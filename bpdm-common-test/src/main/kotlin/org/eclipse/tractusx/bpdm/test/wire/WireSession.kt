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
import tools.jackson.databind.SerializationFeature
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ArrayNode
import tools.jackson.databind.node.ObjectNode
import tools.jackson.databind.node.StringNode
import java.nio.file.Files
import java.nio.file.Path
import java.util.Base64

/**
 * The wire activity of the test or replay currently running, which the web client filter and the trigger recorder report to.
 */
sealed class WireSession {

    /**
     * Notes a process step the test triggered in code.
     */
    open fun onTrigger(name: String) {}

    /**
     * Records a test that runs against the application: every step is kept, and the cassette is written once the test passed.
     *
     * When learning noise, the steps are compared with the existing cassette instead and every value that differs is marked
     * as noise there.
     */
    class Recording(private val file: Path, private val learnNoise: Boolean) : WireSession() {

        private val steps = mutableListOf<WireStep>()

        @Synchronized
        override fun onTrigger(name: String) {
            steps += WireStep.Trigger(name)
        }

        /**
         * Keeps an HTTP step of the test.
         */
        @Synchronized
        fun onExchange(step: WireStep) {
            steps += step
        }

        /**
         * Writes the cassette, unless [testFailed]; fails when learning noise finds a recording whose structure is not repeatable.
         */
        fun finish(testFailed: Boolean) {
            if (testFailed) return
            if (!learnNoise) return WireCassettes.write(file, steps)

            val previous = WireCassettes.read(file)
                ?: throw AssertionError("No wire recording at $file to learn noise from. Record first with -Dwire.mode=record.")
            if (previous.map { it::class } != steps.map { it::class })
                throw AssertionError("The steps recorded at $file differ between two recordings of the same code, so the test is not repeatable.")

            val learned = previous.zip(steps).map { (recorded, repeated) -> withNoise(recorded, repeated) }
            WireCassettes.write(file, learned)
        }

        private fun withNoise(recorded: WireStep, repeated: WireStep): WireStep {
            val differences = WireDifference.between(
                WireCassettes.toJson(recorded),
                WireCassettes.toJson(repeated),
                allowAddedFields = false,
                ignored = WireCassettes.IGNORED_PATHS
            )
            val structural = differences.filter { it.structural }
            if (structural.isNotEmpty())
                throw AssertionError("The wire at $file differs in structure between two recordings of the same code:\n" + structural.joinToString("\n") { "  $it" })

            val noise = differences.map { it.path }.toSet()
            return when (recorded) {
                is WireStep.Incoming -> recorded.copy(exchange = recorded.exchange.copy(noise = recorded.exchange.noise + noise))
                is WireStep.Outgoing -> recorded.copy(exchange = recorded.exchange.copy(noise = recorded.exchange.noise + noise))
                is WireStep.Trigger -> recorded
            }
        }
    }

    /**
     * Replays a cassette against the application: the replay runner sends its calls, and the application's calls to other
     * services are answered from the recording.
     */
    class Replay(private val file: Path, val steps: List<WireStep>) : WireSession() {

        private val pendingOutgoing: Map<String, ArrayDeque<WireStep.Outgoing>> =
            steps.filterIsInstance<WireStep.Outgoing>().groupBy { it.channel }.mapValues { ArrayDeque(it.value) }

        private val mismatches = mutableListOf<String>()
        private var replayAborted = false

        // Values the application generated anew in this replay, by the value it generated in the recording.
        private val regenerated = mutableMapOf<String, String>()

        /**
         * Answers an application call to another service from the recording, or returns null when the recording has none left.
         */
        @Synchronized
        fun answerOutgoing(actual: WireStep.Outgoing): WireStep.Outgoing? {
            val recorded = pendingOutgoing[actual.channel]?.removeFirstOrNull()
            if (recorded == null) {
                mismatches += "unrecorded call to ${actual.channel}: ${actual.exchange.method} ${actual.exchange.pathAndQuery}"
                return null
            }
            compareRequest(recorded, actual)
            return recorded
        }

        /**
         * Compares the response the application gave to a replayed call with the recorded one.
         */
        @Synchronized
        fun compareIncoming(recorded: WireStep.Incoming, actual: WireStep.Incoming) {
            val differences = differences(recorded, actual, recorded.exchange).filter { it.path.startsWith(RESPONSE_PATH) }
            mismatches += differences.map { "${recorded.exchange.method} ${recorded.exchange.pathAndQuery} $it" }
            noteRegenerated(recorded, actual)
        }

        /**
         * Replaces the values the application generated in the recording, such as identifiers and timestamps it returned, by
         * the ones it generated in this replay, so that a call sending them back refers to what the replay created.
         */
        @Synchronized
        fun withRegeneratedValues(exchange: WireHttpExchange): WireHttpExchange {
            if (regenerated.isEmpty()) return exchange
            return exchange.copy(
                path = exchange.path.split("/").joinToString("/") { segment ->
                    regenerated[UriUtils.decode(segment, Charsets.UTF_8)]?.let { UriUtils.encodePathSegment(it, Charsets.UTF_8) } ?: segment
                },
                query = exchange.query.mapValues { (_, values) ->
                    values.map { value ->
                        regenerated[UriUtils.decode(value, Charsets.UTF_8)]?.let { UriUtils.encodeQueryParam(it, Charsets.UTF_8) } ?: value
                    }
                },
                requestBody = exchange.requestBody?.takeIf { exchange.requestContentType == null }?.let { replaceStrings(it) } ?: exchange.requestBody
            )
        }

        private fun noteRegenerated(recorded: WireStep.Incoming, actual: WireStep.Incoming) {
            val recordedJson = WireCassettes.toJson(recorded)
            val actualJson = WireCassettes.toJson(actual)
            for (path in recorded.exchange.noise.filter { it.startsWith(RESPONSE_PATH) }) {
                val recordedValue = recordedJson.at(path).takeIf { it.isString }?.asString() ?: continue
                val actualValue = actualJson.at(path).takeIf { it.isString }?.asString() ?: continue
                if (recordedValue != actualValue && recordedValue.length >= MIN_REGENERATED_LENGTH) regenerated[recordedValue] = actualValue
            }
        }

        private fun replaceStrings(node: JsonNode): JsonNode = when {
            node.isString -> regenerated[node.asString()]?.let { StringNode.valueOf(it) } ?: node
            node.isObject -> (node.deepCopy() as ObjectNode).also { copy ->
                node.propertyNames().forEach { copy.set(it, replaceStrings(node.get(it))) }
            }
            node.isArray -> (node.deepCopy() as ArrayNode).also { copy ->
                (0 until node.size()).forEach { copy.set(it, replaceStrings(node.get(it))) }
            }
            else -> node
        }

        /**
         * Notes that replaying [step] failed with [exception], which ends the replay of this cassette.
         */
        @Synchronized
        fun onStepFailed(step: WireStep, exception: Exception) {
            val rootCause = generateSequence<Throwable>(exception) { it.cause }.last()
            val description = when (step) {
                is WireStep.Incoming -> "${step.exchange.method} ${step.exchange.pathAndQuery}"
                is WireStep.Outgoing -> "call to ${step.channel} ${step.exchange.method} ${step.exchange.pathAndQuery}"
                is WireStep.Trigger -> "process step ${step.name}"
            }
            replayAborted = true
            mismatches += "$description failed, replay stopped: ${rootCause.javaClass.simpleName}: ${rootCause.message}"
        }

        /**
         * Fails with every mismatch found, including recorded calls to other services the application no longer made.
         */
        fun assertMatched() {
            val unanswered =
                if (replayAborted) emptyList()
                else pendingOutgoing.values.flatten().map { "recorded call to ${it.channel} not made: ${it.exchange.method} ${it.exchange.pathAndQuery}" }
            val all = mismatches + unanswered
            if (all.isNotEmpty()) {
                throw AssertionError(
                    "The wire differs from the recording at $file (first $MAX_REPORTED of ${all.size}):\n" +
                            all.take(MAX_REPORTED).joinToString("\n") { "  $it" } +
                            "\nIf the change is intended, it is breaking for integrations of the recorded version and needs a changelog entry."
                )
            }
        }

        private fun compareRequest(recorded: WireStep.Outgoing, actual: WireStep.Outgoing) {
            val differences = differences(recorded, actual, recorded.exchange).filter { it.path.startsWith(REQUEST_PATH) }
            mismatches += differences.map { "call to ${recorded.channel} ${recorded.exchange.method} ${recorded.exchange.pathAndQuery} $it" }
        }

        private fun differences(recorded: WireStep, actual: WireStep, exchange: WireHttpExchange) =
            WireDifference.between(
                WireCassettes.toJson(recorded),
                WireCassettes.toJson(actual),
                allowAddedFields = exchange.allowsAddedFields,
                ignored = exchange.noise + WireCassettes.IGNORED_PATHS
            )

        companion object {
            private const val REQUEST_PATH = "/request"
            private const val RESPONSE_PATH = "/response"
            private const val MAX_REPORTED = 50
            // Shorter values, such as counts and codes, are too likely to recur by chance.
            private const val MIN_REGENERATED_LENGTH = 8
        }
    }

    companion object {
        // The web client runs its filters on reactor threads, so the running session cannot live in a thread local.
        @Volatile
        var current: WireSession? = null
    }
}

/**
 * Reads and writes the cassette files of the wire regression check.
 */
object WireCassettes {

    internal val IGNORED_PATHS = setOf("/noise")

    private val MAPPER: JsonMapper = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build()

    /**
     * Reads the steps of a cassette, or returns null when there is none at [file].
     */
    fun read(file: Path): List<WireStep>? {
        if (!Files.exists(file)) return null
        val cassette = MAPPER.readTree(file.toFile())
        return (0 until cassette.size()).map { WireStep.fromJson(cassette.get(it)) }
    }

    /**
     * Writes [steps] as the cassette at [file].
     */
    fun write(file: Path, steps: List<WireStep>) {
        Files.createDirectories(file.parent)
        val json = MAPPER.createArrayNode().apply { steps.forEach { add(it.toJson(MAPPER)) } }
        Files.writeString(file, MAPPER.writeValueAsString(json) + "\n")
    }

    /**
     * Converts a step to the JSON it is stored and compared as.
     */
    fun toJson(step: WireStep): JsonNode = step.toJson(MAPPER)

    /**
     * Parses a body as it went over the wire, keeping text that is not JSON as a string.
     */
    fun parseBody(text: String): JsonNode? =
        if (text.isBlank()) null
        else runCatching { MAPPER.readTree(text) }.getOrElse { MAPPER.valueToTree(text) }

    /**
     * Renders a stored body as the text to send over the wire.
     */
    fun renderBody(body: JsonNode): String =
        if (body.isString) body.asString() else body.toString()

    /**
     * Stores the bytes of a body that is not JSON.
     */
    fun binaryBody(bytes: ByteArray): JsonNode = MAPPER.valueToTree(Base64.getEncoder().encodeToString(bytes))

    /**
     * Restores the bytes of a body stored with [binaryBody].
     */
    fun bytesOf(body: JsonNode): ByteArray = Base64.getDecoder().decode(body.asString())
}
