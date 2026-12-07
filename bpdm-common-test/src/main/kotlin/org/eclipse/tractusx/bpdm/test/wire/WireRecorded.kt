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

import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.annotation.MergedAnnotations
import java.nio.file.Path

/**
 * Records the wire of every test in the annotated class when the run records, so that a later run can replay it.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@ExtendWith(WireRecordingExtension::class)
annotation class WireRecorded

/**
 * Leaves the annotated test out of the recording, because its wire cannot be replayed for the given [reason].
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class WireNotRecorded(val reason: String)

/**
 * Opens a recording session for the test about to run and writes its cassette once the test has finished.
 */
class WireRecordingExtension : BeforeEachCallback, AfterEachCallback {

    override fun beforeEach(context: ExtensionContext) {
        val mode = WireMode.current()
        if (mode != WireMode.RECORD && mode != WireMode.LEARN_NOISE) return
        if (context.requiredTestMethod.isAnnotationPresent(WireNotRecorded::class.java)) return
        WireSession.current = WireSession.Recording(cassetteFile(context), learnNoise = mode == WireMode.LEARN_NOISE)
    }

    override fun afterEach(context: ExtensionContext) {
        val session = WireSession.current as? WireSession.Recording ?: return
        WireSession.current = null
        session.finish(testFailed = context.executionException.isPresent)
    }

    private fun cassetteFile(context: ExtensionContext) =
        WireEnvironment.cassetteDirectory(context.requiredTestClass)
            .resolve(context.requiredTestClass.simpleName)
            .resolve("${testName(context).replace(UNSAFE_FILE_CHARACTERS, "_")}.json")

    private fun testName(context: ExtensionContext): String {
        val methodName = context.requiredTestMethod.name
        val invocation = context.displayName.takeUnless { it == "$methodName()" }
        return listOfNotNull(methodName, invocation).joinToString(" ")
    }

    companion object {
        private val UNSAFE_FILE_CHARACTERS = Regex("""[\\/:*?"<>|]""")
    }
}

/**
 * Names the test environment a test class runs in, so that its cassettes are replayed only in that environment.
 */
object WireEnvironment {

    /**
     * Resolves the directory holding the cassettes of [testClass]'s environment.
     */
    fun cassetteDirectory(testClass: Class<*>): Path =
        WireMode.cassetteDirectory().resolve(of(testClass))

    // An environment is the annotation that carries `@SpringBootTest`; a class that declares it directly is its own environment.
    private fun of(testClass: Class<*>): String {
        val springBootTest = MergedAnnotations.from(testClass, MergedAnnotations.SearchStrategy.TYPE_HIERARCHY).get(SpringBootTest::class.java)
        check(springBootTest.isPresent) { "${testClass.name} runs in no Spring Boot test environment" }
        val root = springBootTest.root
        return if (root.type == SpringBootTest::class.java) (springBootTest.source as? Class<*>)?.simpleName ?: testClass.simpleName
        else root.type.simpleName
    }
}
