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
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode

/**
 * One step of a recorded test: a call into the application, a call the application made to another service, or a
 * process step the test triggered in code.
 */
sealed interface WireStep {

    /**
     * Converts the step to the JSON stored in a cassette, which is also the document compared between runs.
     */
    fun toJson(mapper: JsonMapper): ObjectNode

    /**
     * A call into the application under test, sent with the client it was recorded with.
     */
    data class Incoming(
        val registrationId: String,
        val securityEnabled: Boolean,
        val exchange: WireHttpExchange
    ) : WireStep {
        override fun toJson(mapper: JsonMapper): ObjectNode =
            exchange.toJson(mapper, INCOMING).apply {
                putObject(CLIENT).apply {
                    put(REGISTRATION_ID, registrationId)
                    put(SECURITY_ENABLED, securityEnabled)
                }
            }
    }

    /**
     * A call the application made to another service through the client of [channel].
     */
    data class Outgoing(
        val channel: String,
        val exchange: WireHttpExchange
    ) : WireStep {
        override fun toJson(mapper: JsonMapper): ObjectNode =
            exchange.toJson(mapper, OUTGOING).apply { put(CHANNEL, channel) }
    }

    /**
     * A process step the test triggered in code, named after the service class and method that run it.
     */
    data class Trigger(
        val name: String
    ) : WireStep {
        override fun toJson(mapper: JsonMapper): ObjectNode =
            mapper.createObjectNode().apply {
                put(TYPE, TRIGGER)
                put(NAME, name)
            }
    }

    companion object {
        private const val TYPE = "type"
        private const val INCOMING = "incoming"
        private const val OUTGOING = "outgoing"
        private const val TRIGGER = "trigger"
        private const val CLIENT = "client"
        private const val REGISTRATION_ID = "registrationId"
        private const val SECURITY_ENABLED = "securityEnabled"
        private const val CHANNEL = "channel"
        private const val NAME = "name"

        /**
         * Reads a step from its cassette JSON.
         */
        fun fromJson(node: JsonNode): WireStep =
            when (val type = node.required(TYPE).asString()) {
                INCOMING -> node.required(CLIENT).let { client ->
                    Incoming(client.required(REGISTRATION_ID).asString(), client.required(SECURITY_ENABLED).asBoolean(), WireHttpExchange.fromJson(node))
                }
                OUTGOING -> Outgoing(node.required(CHANNEL).asString(), WireHttpExchange.fromJson(node))
                TRIGGER -> Trigger(node.required(NAME).asString())
                else -> throw IllegalArgumentException("Unknown wire step type '$type'")
            }

        internal fun typed(mapper: JsonMapper, type: String): ObjectNode = mapper.createObjectNode().put(TYPE, type)
    }
}

/**
 * An HTTP request and its response as they went over the wire, with the paths whose values differ from run to run.
 *
 * A request body that is not JSON is kept as the Base64 of its bytes, sent with [requestContentType].
 */
data class WireHttpExchange(
    val method: String,
    val path: String,
    val query: Map<String, List<String>>,
    val requestContentType: String?,
    val requestBody: JsonNode?,
    val status: Int,
    val responseBody: JsonNode?,
    val noise: Set<String> = emptySet()
) {

    /**
     * The raw path and query string, with the query parameters in recorded order.
     */
    val pathAndQuery: String
        get() = path + query.flatMap { (name, values) -> values.map { "$name=$it" } }
            .takeIf { it.isNotEmpty() }?.joinToString("&", prefix = "?").orEmpty()

    /**
     * Whether the exchange belongs to an API version whose responses may gain fields without breaking callers.
     */
    val allowsAddedFields: Boolean
        get() = EXTENSIBLE_VERSIONS.any { path.contains(it) }

    internal fun toJson(mapper: JsonMapper, type: String): ObjectNode =
        WireStep.typed(mapper, type).apply {
            putObject(REQUEST).apply {
                put(METHOD, method)
                put(PATH, path)
                if (requestContentType != null) put(CONTENT_TYPE, requestContentType)
                if (query.isNotEmpty()) putObject(QUERY).apply {
                    query.forEach { (name, values) -> putArray(name).apply { values.forEach { add(it) } } }
                }
                set(BODY, requestBody)
            }
            putObject(RESPONSE).apply {
                put(STATUS, status)
                set(BODY, responseBody)
            }
            if (noise.isNotEmpty()) putArray(NOISE).apply { noise.sorted().forEach { add(it) } }
        }

    companion object {
        private const val REQUEST = "request"
        private const val RESPONSE = "response"
        private const val METHOD = "method"
        private const val PATH = "path"
        private const val QUERY = "query"
        private const val CONTENT_TYPE = "contentType"
        private const val STATUS = "status"
        private const val BODY = "body"
        private const val NOISE = "noise"

        private val EXTENSIBLE_VERSIONS = listOf("/v7/")

        internal fun fromJson(node: JsonNode): WireHttpExchange {
            val request = node.required(REQUEST)
            val response = node.required(RESPONSE)
            return WireHttpExchange(
                method = request.required(METHOD).asString(),
                path = request.required(PATH).asString(),
                query = request.get(QUERY)?.let { query ->
                    query.propertyNames().associateWith { name ->
                        val values = query.get(name)
                        (0 until values.size()).map { values.get(it).asString() }
                    }
                } ?: emptyMap(),
                requestContentType = request.get(CONTENT_TYPE)?.asString(),
                requestBody = request.get(BODY)?.takeUnless { it.isNull },
                status = response.required(STATUS).asInt(),
                responseBody = response.get(BODY)?.takeUnless { it.isNull },
                noise = node.get(NOISE)?.let { noise -> (0 until noise.size()).map { noise.get(it).asString() }.toSet() } ?: emptySet()
            )
        }
    }
}
