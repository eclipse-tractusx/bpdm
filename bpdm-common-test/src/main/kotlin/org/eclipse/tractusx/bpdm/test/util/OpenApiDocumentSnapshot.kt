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

package org.eclipse.tractusx.bpdm.test.util

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import org.assertj.core.api.Assertions.assertThat
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path

/**
 * Checks that the OpenAPI document a running application serves equals its checked-in copy under `docs/api`.
 *
 * On a mismatch the served document is written to `target/openapi`, ready to replace the checked-in copy.
 */
class OpenApiDocumentSnapshot(
    private val documentName: String
) {

    private val jsonMapper = ObjectMapper()
    private val yamlMapper = YAMLMapper()

    private val checkedInJson = DOCS_API_DIRECTORY.resolve("$documentName.json")
    private val checkedInYaml = DOCS_API_DIRECTORY.resolve("$documentName.yaml")

    /**
     * Fails when the JSON or YAML document served at [applicationUrl] differs from the checked-in copy, listing the differing paths.
     *
     * The URLs of the test's application and Keycloak instance in the served document are replaced by the ones the checked-in copy documents.
     */
    fun assertMatchesServedDocument(applicationUrl: String, authServerUrl: String) {
        val expected = jsonMapper.readTree(checkedInJson.toFile())
        val documentedApplicationUrl = expected.path("servers").path(0).path("url").asText()

        val servedJson = fetch("$applicationUrl$JSON_PATH")
            .replace(applicationUrl, documentedApplicationUrl)
            .replace(authServerUrl, DOCUMENTED_AUTH_SERVER_URL)
        val servedYaml = fetch("$applicationUrl$YAML_PATH")
            .replace(applicationUrl, documentedApplicationUrl)
            .replace(authServerUrl, DOCUMENTED_AUTH_SERVER_URL)

        val differences = differences(expected, jsonMapper.readTree(servedJson), "") +
                differences(yamlMapper.readTree(checkedInYaml.toFile()), yamlMapper.readTree(servedYaml), "").map { "YAML $it" }

        if (differences.isNotEmpty()) writeServedDocuments(servedJson, servedYaml)

        assertThat(differences)
            .describedAs(
                """
                |The OpenAPI document '$documentName' served by the application differs from the checked-in copy in docs/api.
                |If the change is intended, replace the checked-in copy and format it from the repository root:
                |  cp ${OUTPUT_DIRECTORY.resolve("$documentName.json").toAbsolutePath().normalize()} ${checkedInJson.toAbsolutePath().normalize()}
                |  cp ${OUTPUT_DIRECTORY.resolve("$documentName.yaml").toAbsolutePath().normalize()} ${checkedInYaml.toAbsolutePath().normalize()}
                |  yamlfmt
                |State in the pull request whether the change is breaking and add the matching changelog entry.
                |Differences (first $MAX_REPORTED_DIFFERENCES)""".trimMargin()
            )
            .isEmpty()
    }

    private fun fetch(url: String): String {
        val response = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(url)).GET().build(),
            HttpResponse.BodyHandlers.ofString()
        )
        assertThat(response.statusCode()).describedAs("status of GET $url").isEqualTo(200)
        return response.body()
    }

    private fun writeServedDocuments(json: String, yaml: String) {
        Files.createDirectories(OUTPUT_DIRECTORY)
        Files.writeString(OUTPUT_DIRECTORY.resolve("$documentName.json"), json)
        Files.writeString(OUTPUT_DIRECTORY.resolve("$documentName.yaml"), yaml)
    }

    private fun differences(expected: JsonNode, actual: JsonNode, path: String): List<String> {
        val found = when {
            expected.isObject && actual.isObject -> {
                val fieldNames = (expected.fieldNames().asSequence() + actual.fieldNames().asSequence()).toSortedSet()
                fieldNames.flatMap { field ->
                    val fieldPath = "$path/${field.replace("~", "~0").replace("/", "~1")}"
                    when {
                        !actual.has(field) -> listOf("$fieldPath: removed")
                        !expected.has(field) -> listOf("$fieldPath: added")
                        else -> differences(expected.get(field), actual.get(field), fieldPath)
                    }
                }
            }

            expected.isArray && actual.isArray && expected.size() == actual.size() ->
                (0 until expected.size()).flatMap { differences(expected.get(it), actual.get(it), "$path/$it") }

            expected == actual -> emptyList()
            else -> listOf("${path.ifEmpty { "/" }}: $expected -> $actual")
        }
        return found.take(MAX_REPORTED_DIFFERENCES)
    }

    companion object {
        private const val JSON_PATH = "/docs/api-docs/docs"
        private const val YAML_PATH = "/docs/api-docs.yaml/docs"
        private const val DOCUMENTED_AUTH_SERVER_URL = "http://localhost:8180"
        private const val MAX_REPORTED_DIFFERENCES = 50

        private val DOCS_API_DIRECTORY = Path.of("..", "docs", "api")
        private val OUTPUT_DIRECTORY = Path.of("target", "openapi")
    }
}
