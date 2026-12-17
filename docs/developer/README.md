# Developer View

Documentation here concerns developers who want to contribute to this repository.

<!-- TOC -->
* [Developer View](#developer-view)
  * [Application Code Guide](#application-code-guide)
  * [Code Documentation Guide](#code-documentation-guide)
  * [Testing Guide](#testing-guide)
  * [Logging Guide](#logging-guide)
  * [YAML Formatting](#yaml-formatting)
  * [Apps and Charts](#apps-and-charts)
  * [License Check](#license-check)
  * [Branching Strategy](#branching-strategy)
  * [Adapting Golden Record Process Steps](#adapting-golden-record-process-steps)
  * [GitHub Workflows](#github-workflows)
  * [Create API Documentation](#create-api-documentation)
  * [JSON Reading Rules](#json-reading-rules)
  * [Deny Requests on Unsecured Endpoints By Default](#deny-requests-on-unsecured-endpoints-by-default)
  * [NOTICE](#notice)
<!-- TOC -->

## Application Code Guide

Our [application code guide](application-code-guide.md) explains how we design and organize the request-handling code in BPDM services — the layering, the models, and the binding rules to follow when writing create/update logic.

## Code Documentation Guide

Our [code documentation guide](documentation-guide.md) sets out what earns a comment and what does not — class and method contracts, when a design rationale is warranted, and the things we deliberately leave undocumented.

## Testing Guide

All contributions should be covered by API tests.
Our in-depth [testing guide](testing-guide.md) how our testing setup works and what to look out for when writing your own test code.

## Logging Guide

Our [logging guide](logging-guide.md) defines what we log at which level. INFO is reserved for persisted changes, startup configuration and process lifecycle; everything else is DEBUG. Read it before adding or changing a log statement.

## YAML Formatting

All YAML files in the repository are formatted with [yamlfmt](https://github.com/google/yamlfmt).
The rules live in the [.yamlfmt](../../.yamlfmt) configuration in the repository root:

- Indentation of two spaces, with sequences indented below their parent key
- At most one blank line in a row
- Two spaces between a value and its inline comment
- No trailing whitespace, and a single newline at the end of the file
- No `---` document start marker
- No automatic line wrapping

Helm templates (`charts/**/templates/**`) are excluded because they are Go templates rather than YAML.

The [YAML lint workflow](../../.github/workflows/yaml-lint.yaml) checks the formatting on every pull request and fails if any file deviates.
Install yamlfmt in the version pinned in that workflow and run it from the repository root before pushing:

```bash
# Format all YAML files in place
yamlfmt

# Only check, as the pull request workflow does
yamlfmt -lint
```

IntelliJ picks up the same rules from the repository:

- The shared project code style and the [.editorconfig](../../.editorconfig) make Reformat Code follow the indentation, spacing, trailing whitespace and final newline rules.
  IntelliJ's own formatter cannot apply every yamlfmt rule (for example, it keeps several blank lines in a row), so treat it as an approximation.
- The shared `yamlfmt` [file watcher](https://www.jetbrains.com/help/idea/using-file-watchers.html) runs yamlfmt on every YAML file you save, which gives exactly the result the workflow checks.
  It needs the File Watchers plugin and yamlfmt on your `PATH`; IntelliJ then shows the watcher under *Settings | Tools | File Watchers*.

## Apps and Charts

The CICD pipeline tests new code contributions by deploying them in the current version of the BPDM chart.
In this way we can perform system tests in an environment that get close to actual productive environments as possible.
As a result, the BPDM charts always should be up-to-date with the newest code contributions.
If a breaking change of an app feature would lead to incompatibility with the current charts, the charts need to be updated.
You can say that changing the chart accordingly is also part of any app feature or fix. This has the following advantages and disadvantages.

Advantages:
- The whole code base is always up-to-date and compatible with each other
- Allows for more sophisticated testing leading to lower errors on the main branch

Disadvantages:
- Changes in the apps have direct impact on the charts (Leading to potentially bigger and more complicated pull requests)

## License Check

Licenses of all maven dependencies need to be approved by eclipse.
The Eclipse Dash License Tool can be used to check the license approval status of dependencies and to request reviews by the intellectual property team.

The [DEPENDENCIES](../../DEPENDENCIES) file in the repository root lists all Maven dependencies with their approval status.
Regenerate it from the repository root whenever you change a dependency or the project version, and commit the result:

```bash
# Download the Dash License Tool (once)
curl -fL -o ~/dash.jar "https://repo.eclipse.org/service/rest/v1/search/assets/download?repository=dash-maven2-releases&maven.groupId=org.eclipse.dash&maven.artifactId=org.eclipse.dash.licenses&maven.baseVersion=1.1.0&maven.extension=jar"

# List the dependencies of all modules
rm -f target/maven-dependencies.txt
mvn -B compile dependency:list -DoutputFile="$PWD/target/maven-dependencies.txt" -DappendOutput=true

# Generate the DEPENDENCIES file
java -jar ~/dash.jar target/maven-dependencies.txt -summary DEPENDENCIES
```

Dash exits with a non-zero code if dependencies are `restricted` or `rejected`, the file is still written.
If the file is empty afterwards, a license service was unavailable and you need to run the last command again.
The same applies if many previously approved dependencies turn into `unknown, restricted, none`: ClearlyDefined was probably unavailable, so do not commit that result.

The [dependency check workflow](../../.github/workflows/check-dependencies.yaml) generates the file the same way on every pull request that changes a `pom.xml` or the `DEPENDENCIES` file:

- It fails if the committed file differs from the generated one. The log then shows the difference.
  As the approval status comes from the Eclipse Foundation, the file can also become outdated without a dependency change.
- It fails if a dependency is `rejected`. Such a dependency must not be merged.
- It only warns if a dependency is `restricted`. Request an IP Team review for it, then regenerate the file, and again once the review is completed. Both steps change its entry.

Automatically create IP Team review requests:

```bash
mvn org.eclipse.dash:license-tool-plugin:license-check -Ddash.iplab.token=<token>
```

Check the [Eclipse Dash License Tool documentation](https://github.com/eclipse/dash-licenses) for more detailed information.

## Branching Strategy

```mermaid
---
title: BPDM Branching Strategy (App Tags)
---
gitGraph TB:
    commit tag: "v1.0.0-alpha.0"
    branch "app-feature A"
    branch "app-feature B"
    checkout "app-feature A"
    commit
    commit
    checkout "main"
    merge "app-feature A" tag:  "v1.0.0-alpha.1"
    checkout "app-feature B"
    commit
    checkout "main"
    merge "app-feature B" tag: "v1.0.0"
    branch "chart-feature C"
    commit
    checkout "main"
    merge "chart-feature C"
    branch "app-feature D"
    commit
    checkout "main"
    merge "app-feature D" tag: "v1.0.1-alpha.0"
    branch "app-feature E"
    commit
    checkout "main"
    merge "app-feature E" tag: "v1.1.0-alpha.0"
```

```mermaid
---
title: BPDM Branching Strategy (Chart Tags)
---
gitGraph TB:
    commit tag: "bpdm-1.0.0-alpha.0"
    branch "app-feature A"
    branch "app-feature B"
    checkout "app-feature A"
    commit
    commit
    checkout "main"
    merge "app-feature A" tag:  "bpdm-1.0.0-alpha.1"
    checkout "app-feature B"
    commit
    checkout "main"
    merge "app-feature B" tag: "bpdm-1.0.0"
    branch "chart-feature C"
    commit
    checkout "main"
    merge "chart-feature C" tag: "bpdm-1.0.1"
    branch "app-feature D"
    commit
    checkout "main"
    merge "app-feature D" tag: "bpdm-1.0.1-alpha.0"
    branch "app-feature E"
    commit
    checkout "main"
    merge "app-feature E" tag: "bpdm-1.1.0-alpha.0"
```

## Adapting Golden Record Process Steps

The golden record process is made of single process steps a business partner record sequentially goes through.
A golden record process provider might want to adjust these steps like adding more steps to realize their own golden record process.
In order to do so, the following changes are required:

1. Adapt the available task steps in the [TaskStep Enum](../../bpdm-orchestrator-api/src/main/kotlin/org/eclipse/tractusx/orchestrator/api/model/TaskStep.kt)
2. Change the golden record process [state machine configuration](../../bpdm-orchestrator/src/main/kotlin/org/eclipse/tractusx/bpdm/orchestrator/config/StateMachineConfig.kt)
3. Adapt the Keycloak realm configuration to include roles for the new steps. This should be done [locally](../../bpdm-common-test/src/main/resources/keycloak/BPDM-realm.json) as well as [remotely](https://github.com/eclipse-tractusx/portal-iam).
    Alternatively, you can also override the generated standard permission names with ones that already exist in the IdP see next point)
4. Optionally: Adapt the step permissions in the [application properties](../../bpdm-orchestrator/src/main/resources/application.yml) for documentation purposes or for overriding the generated standard permission names
5. Optionally: Adapt the [task worker authentication tests](../../bpdm-orchestrator/src/test/kotlin/org/eclipse/tractusx/bpdm/orchestrator/v7/OrchestratorAuthV7IT.kt) for testing the new step permission configuration

## GitHub Workflows

We employ Github workflows for continuous integration and deployment.
By convention the workflows can be found under in the [standard Github workflows folder](../../.github/workflows).

On each pull request the workflows perform checks to test the application behaviour and conventions.
This includes but is not limited to version checks, Maven tests, Chart deployment tests and static code scanning.

Every push to `main` or a release branch publishes the BPDM containers to Docker Hub, whatever the version; any other branch publishes when `Deploy - All Docker Images` is run on it by hand:

| Image tag                 | Example                       | Meaning                                                                                 |
|---------------------------|-------------------------------|-----------------------------------------------------------------------------------------|
| Branch name               | `main`, `release-7.4.x`       | The newest build of the branch; `/` is replaced by `-`                                  |
| Commit                    | `sha-a1b2c3d`                 | The build of exactly that commit on `main` or a release branch; never moves             |
| Snapshot version          | `7.7.0-SNAPSHOT`              | Only for snapshot versions on `main` and release branches; the chart's `appVersion` defaults to it |

Releases are published only by pushing a tag, see the [release process](../maintainer/release-process.md#what-gets-released):

- `v<version>` retags the commit's `sha-…` images with the version. A release also moves its `<major>.<minor>` tag, `<major>` if it is the newest of its major version, and `latest` if it is the newest release overall.
- `bpdm-<chart version>` releases the umbrella Helm Chart with [chart-releaser](https://github.com/helm/chart-releaser) to the Helm Chart repository on the `gh-pages` branch.

## Create API Documentation

We use Springdoc and Swagger-UI in order to automatically generate Open-API documents for our BPDM apis.

The documents in `docs/api` must match what the applications serve.
`OpenApiDocumentIT` in Pool, Gate and Orchestrator fails as soon as they differ.
It writes the served documents to `target/openapi` of the module and prints the commands that replace the checked-in copies.
Run `yamlfmt` from the repository root afterwards.
The version in the documents is the project version, so a version bump also requires regenerating them.

Alternatively, you can start the applications, go to the Swagger-UI page and fetch the underlying Open-API documents.
Start them with authentication enabled, not with the `no-auth` profile, since that profile removes the security declarations from the documents.
You need to update the documents both in JSON and YAML format.
Luckily, Swagger-UI supports the creation of both formats quite easily.
You can obtain the generated Open-API documents from the running apps at these subpaths:

- JSON: /docs/api-docs/docs
- YAML: /docs/api-docs.yaml/docs

Copy the JSON document as-is.
Copy the YAML document as a whole and then run `yamlfmt` from the repository root (see [YAML Formatting](#yaml-formatting)).
This brings it into the repository's YAML format, so the diff only shows actual changes to the API.

## JSON Reading Rules

The rules by which the BPDM APIs read JSON are part of their contract, so `JsonContractAutoConfiguration` in `bpdm-common` sets BPDM defaults for every service instead of relying on library defaults.
Operators can still override the deserialization features with `spring.jackson.deserialization.*` properties.
`JsonContractAutoConfigurationTest` asserts each default.

Before merging a major upgrade of Spring Boot, Jackson or the Jackson Kotlin module, review its migration notes for changed deserialization defaults and decide for each whether the APIs should follow it.
A changed BPDM default is a breaking change and needs a changelog entry.

## Deny Requests on Unsecured Endpoints By Default

In BPDM we make use of two Spring supported security strategies: Request-based and method-based security.
In the request-based security we define which URL paths and HTTP methods of our APIs should be authenticated or not.
The actual authorization happens then on individual method-level via Spring's method security implementations.
Each method that is resolved through request mapping will then evaluate the necessary permissions to access it. 
A drawback of method-security-based authorization is that there is no default denial on missing method security configuration.
This means, if a developer forgets to put on a RestController method a permission requirement, any authenticated user can access the endpoint.

For this reason BPDM implements a default behaviour in which we require each RestController method to have a method security annotation.
If such an annotation is not present, the corresponding request will be denied with a 403 forbidden response.

For the developer this means, they should make sure to give any method in a RestController class an appropriate security annotation.
Also, all methods in such a controller should be for the sole purpose of request mapping.
Alternative authorization mechanisms that do not involve method security annotations are thus not supported at the moment.

## NOTICE

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2023,2024 ZF Friedrichshafen AG
- SPDX-FileCopyrightText: 2023,2024 SAP SE
- SPDX-FileCopyrightText: 2023,2024 Bayerische Motoren Werke Aktiengesellschaft (BMW AG)
- SPDX-FileCopyrightText: 2023,2024 Mercedes Benz Group
- SPDX-FileCopyrightText: 2023,2024 Robert Bosch GmbH
- SPDX-FileCopyrightText: 2023,2024 Schaeffler AG
- SPDX-FileCopyrightText: 2023,2024 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/bpdm