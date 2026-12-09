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

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import tools.jackson.databind.DeserializationFeature
import tools.jackson.module.kotlin.KotlinFeature
import tools.jackson.module.kotlin.KotlinModule

/**
 * Sets the BPDM defaults for how the APIs read JSON, which `spring.jackson.*` properties still override.
 */
@AutoConfiguration(before = [JacksonAutoConfiguration::class])
class JsonContractAutoConfiguration {

    /**
     * Applies the BPDM default deserialization features to the application's JSON mapper.
     */
    @Bean
    // Ordered before Spring Boot's own customizer, which then applies the `spring.jackson.*` properties on top.
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun jsonContractCustomizer() = JsonMapperBuilderCustomizer { builder ->
        builder
            .enable(
                DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                DeserializationFeature.FAIL_ON_TRAILING_TOKENS
            )
            .disable(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT
            )
    }

    /**
     * Provides the Kotlin module with the BPDM default null handling.
     */
    @Bean
    @ConditionalOnMissingBean
    fun kotlinModule(): KotlinModule =
        KotlinModule.Builder()
            .enable(KotlinFeature.StrictNullChecks)
            .disable(KotlinFeature.NullIsSameAsDefault)
            .disable(KotlinFeature.NullToEmptyCollection)
            .disable(KotlinFeature.NullToEmptyMap)
            .build()
}
