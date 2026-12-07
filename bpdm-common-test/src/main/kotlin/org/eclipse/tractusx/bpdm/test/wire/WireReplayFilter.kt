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

import org.eclipse.tractusx.bpdm.common.util.BpdmClientCreateProperties
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.http.codec.HttpMessageWriter
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.mock.http.client.reactive.MockClientHttpRequest
import org.springframework.web.reactive.function.BodyInserter
import org.springframework.web.reactive.function.client.*
import reactor.core.publisher.Mono
import java.net.URI
import java.util.*

/**
 * Reports the exchanges of one web client to the running wire session.
 *
 * While recording, calls into the application and the application's calls to other services are kept as they went over the
 * wire. While replaying, the application's calls to other services are answered from the recording instead of being sent.
 */
class WireReplayFilter(
    private val properties: BpdmClientCreateProperties,
    private val isIncoming: (URI) -> Boolean
) : ExchangeFilterFunction {

    private val outgoingChannel = properties.registrationId.ifEmpty { UNNAMED_OUTGOING_CHANNEL }

    override fun filter(request: ClientRequest, next: ExchangeFunction): Mono<ClientResponse> =
        when (val session = WireSession.current) {
            is WireSession.Recording -> renderBody(request).flatMap { body -> record(session, request, body, next) }
            is WireSession.Replay ->
                if (isIncoming(request.url())) next.exchange(request)
                else renderBody(request).flatMap { body -> answerFromRecording(session, request, body, next) }
            null -> next.exchange(request)
        }

    private fun record(session: WireSession.Recording, request: ClientRequest, requestBody: RenderedBody, next: ExchangeFunction): Mono<ClientResponse> =
        next.exchange(request).flatMap { response ->
            response.bodyToMono(String::class.java).defaultIfEmpty("").map { responseBody ->
                val exchange = httpExchange(request, requestBody, response.statusCode().value(), responseBody)
                session.onExchange(
                    if (isIncoming(request.url())) WireStep.Incoming(properties.registrationId, properties.securityEnabled, exchange)
                    else WireStep.Outgoing(outgoingChannel, exchange)
                )
                response.mutate().body(responseBody).build()
            }
        }

    private fun answerFromRecording(session: WireSession.Replay, request: ClientRequest, requestBody: RenderedBody, next: ExchangeFunction): Mono<ClientResponse> {
        val actual = WireStep.Outgoing(outgoingChannel, httpExchange(request, requestBody, status = 0, responseBody = ""))
        val recorded = session.answerOutgoing(actual) ?: return next.exchange(request)

        return Mono.just(
            ClientResponse.create(HttpStatusCode.valueOf(recorded.exchange.status), ExchangeStrategies.withDefaults())
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(recorded.exchange.responseBody?.let { WireCassettes.renderBody(it) } ?: "")
                .build()
        )
    }

    private fun httpExchange(request: ClientRequest, requestBody: RenderedBody, status: Int, responseBody: String) =
        WireHttpExchange(
            method = request.method().name(),
            path = request.url().rawPath,
            query = parseQuery(request.url().rawQuery),
            requestContentType = requestBody.contentType?.toString()?.takeUnless { requestBody.isJson },
            requestBody =
                if (requestBody.isJson) WireCassettes.parseBody(requestBody.bytes.toString(Charsets.UTF_8))
                else requestBody.bytes.takeIf { it.isNotEmpty() }?.let { WireCassettes.binaryBody(it) },
            status = status,
            responseBody = WireCassettes.parseBody(responseBody)
        )

    // Keeps each parameter's values encoded as sent, so that a value differing from run to run is noise of that parameter alone.
    private fun parseQuery(rawQuery: String?): Map<String, List<String>> =
        rawQuery.orEmpty().split("&").filter { it.isNotEmpty() }
            .map { it.substringBefore("=") to it.substringAfter("=", "") }
            .groupBy({ it.first }, { it.second })

    // Renders the body into a detached request, so that it can be recorded or compared without sending it twice.
    private fun renderBody(request: ClientRequest): Mono<RenderedBody> {
        val target = MockClientHttpRequest(request.method(), request.url())
        return request.body().insert(target, RENDER_CONTEXT)
            .then(Mono.defer { DataBufferUtils.join(target.body) })
            .map { buffer -> ByteArray(buffer.readableByteCount()).also { buffer.read(it); DataBufferUtils.release(buffer) } }
            .defaultIfEmpty(ByteArray(0))
            .map { RenderedBody(target.headers.contentType, it) }
    }

    private class RenderedBody(val contentType: MediaType?, val bytes: ByteArray) {
        val isJson = contentType == null || contentType.isCompatibleWith(MediaType.APPLICATION_JSON) || contentType.subtype.endsWith("+json")
    }

    companion object {
        private const val UNNAMED_OUTGOING_CHANNEL = "outgoing"

        private val RENDER_CONTEXT = object : BodyInserter.Context {
            private val strategies = ExchangeStrategies.withDefaults()
            override fun messageWriters(): List<HttpMessageWriter<*>> = strategies.messageWriters()
            override fun serverRequest(): Optional<ServerHttpRequest> = Optional.empty()
            override fun hints(): Map<String, Any> = emptyMap()
        }
    }
}
