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

package org.eclipse.tractusx.bpdm.common.config

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper

class JsonContractAutoConfigurationTest {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration::class.java, JsonContractAutoConfiguration::class.java))

    @ParameterizedTest
    @EnumSource(RejectedByDefault::class)
    fun `the application rejects JSON that breaks a BPDM default`(rejected: RejectedByDefault) {
        contextRunner.run { context ->
            val mapper = context.getBean(JsonMapper::class.java)

            assertThatThrownBy { mapper.readValue(rejected.json, Payload::class.java) }
                .isInstanceOf(JacksonException::class.java)
        }
    }

    @ParameterizedTest
    @EnumSource(OverriddenDefault::class)
    fun `a property overrides a BPDM default`(overridden: OverriddenDefault) {
        contextRunner
            .withPropertyValues(overridden.property)
            .run { context ->
                val mapper = context.getBean(JsonMapper::class.java)

                assertThat(mapper.readValue(overridden.json, Payload::class.java)).isEqualTo(Payload())
            }
    }

    @Test
    fun `the application ignores unknown properties`() {
        contextRunner.run { context ->
            val mapper = context.getBean(JsonMapper::class.java)

            assertThat(mapper.readValue("""{"unknown": 1}""", Payload::class.java)).isEqualTo(Payload())
        }
    }

    @Test
    fun `the application fills left out fields with their defaults`() {
        contextRunner.run { context ->
            val mapper = context.getBean(JsonMapper::class.java)

            assertThat(mapper.readValue("{}", Payload::class.java)).isEqualTo(Payload())
        }
    }

    enum class RejectedByDefault(val json: String) {
        NullForPrimitive("""{"flag": null}"""),
        EmptyStringForObject("""{"inner": ""}"""),
        NullEntryInList("""{"list": [null]}"""),
        NullForNonNullFieldWithDefault("""{"list": null}"""),
        TrailingContent("""{} {}""")
    }

    enum class OverriddenDefault(val property: String, val json: String) {
        NullForPrimitive("spring.jackson.deserialization.fail-on-null-for-primitives=false", """{"flag": null}"""),
        EmptyStringForObject("spring.jackson.deserialization.accept-empty-string-as-null-object=true", """{"inner": ""}"""),
        TrailingContent("spring.jackson.deserialization.fail-on-trailing-tokens=false", """{} {}""")
    }

    data class Payload(
        val flag: Boolean = false,
        val list: List<String> = emptyList(),
        val inner: Inner? = null
    )

    data class Inner(val value: String? = null)
}
