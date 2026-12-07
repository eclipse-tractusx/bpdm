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
import org.eclipse.tractusx.bpdm.common.util.BpdmWebClientProvider
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.core.env.Environment
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile

/**
 * Replays the cassettes recorded in the runner's own test environment against the application under test, as one test per
 * cassette, when the run replays.
 *
 * A service module extends it once per test environment whose tests record, in a test class that carries that environment and
 * resets the application's state.
 */
abstract class WireReplayRunner {

    @Autowired
    private lateinit var webClientProvider: BpdmWebClientProvider

    @Autowired
    private lateinit var applicationContext: ApplicationContext

    @Autowired
    private lateinit var environment: Environment

    /**
     * Brings the application back to the state it had at the start of every recorded test.
     */
    abstract fun resetState()

    /**
     * Creates one test per cassette recorded in this runner's test environment.
     */
    @TestFactory
    fun `replay recorded wire`(): List<DynamicTest> {
        assumeTrue(WireMode.current() == WireMode.REPLAY, "The wire is replayed only with -Dwire.mode=replay")
        val directory = WireEnvironment.cassetteDirectory(javaClass)
        assumeTrue(Files.isDirectory(directory), "No wire recordings for this test environment at $directory")

        return Files.walk(directory).use { paths ->
            paths.filter { it.isRegularFile() && it.extension == "json" }.sorted().toList()
        }.map { file ->
            DynamicTest.dynamicTest(directory.relativize(file).toString()) { replay(file) }
        }
    }

    private fun replay(file: Path) {
        resetState()
        val session = WireSession.Replay(file, WireCassettes.read(file)!!)
        WireSession.current = session
        try {
            for (step in session.steps) {
                try {
                    when (step) {
                        is WireStep.Incoming -> session.compareIncoming(step, send(step, session))
                        is WireStep.Trigger -> triggers().trigger(step.name) { applicationContext.getBean(it) }
                        is WireStep.Outgoing -> Unit
                    }
                } catch (exception: Exception) {
                    session.onStepFailed(step, exception)
                    break
                }
            }
        } finally {
            WireSession.current = null
        }
        session.assertMatched()
    }

    private fun send(step: WireStep.Incoming, session: WireSession.Replay): WireStep.Incoming {
        val baseUrl = "http://localhost:${environment.getRequiredProperty(LOCAL_SERVER_PORT)}"
        val client = webClientProvider.builder(BpdmClientCreateProperties(step.registrationId, baseUrl, step.securityEnabled)).build()
        val recorded = step.exchange
        val request = session.withRegeneratedValues(recorded)

        val (status, body) = client.method(HttpMethod.valueOf(request.method))
            .uri(URI.create(baseUrl + request.pathAndQuery))
            .let { spec ->
                val body = request.requestBody ?: return@let spec.contentType(MediaType.APPLICATION_JSON)
                if (request.requestContentType == null) spec.contentType(MediaType.APPLICATION_JSON).bodyValue(WireCassettes.renderBody(body))
                else spec.contentType(MediaType.parseMediaType(request.requestContentType)).bodyValue(WireCassettes.bytesOf(body))
            }
            .exchangeToMono { response ->
                response.bodyToMono(String::class.java).defaultIfEmpty("").map { response.statusCode().value() to it }
            }
            .block()!!

        return step.copy(exchange = recorded.copy(status = status, responseBody = WireCassettes.parseBody(body), noise = emptySet()))
    }

    private fun triggers(): WireTriggers =
        applicationContext.getBeansOfType(WireTriggers::class.java).values.singleOrNull()
            ?: throw IllegalStateException("The application context declares no single WireTriggers bean")

    companion object {
        private const val LOCAL_SERVER_PORT = "local.server.port"
    }
}
