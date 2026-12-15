# Changelog

All notable changes to this project will be documented in this file.

The format is based on Keep a Changelog (https://keepachangelog.com/en/1.0.0/),

## [2.0.0] - tbd

### Added

- Templates that render the application charts' dedicated configuration values (`database`, `auth`, `clients`, `contextPath`, `ownerBpnL`, `manualSharing`) into a `chart.yml` config source, the lowest-precedence one: `externalApplicationConfig`, `applicationConfig` and `applicationSecrets` override it. Host names, URLs and Secret names are rendered through `tpl`. Secrets come from existing Secrets through optional environment variable references. Client token issuers follow `bpdm.security.auth-server-url` and `bpdm.security.realm`. With `auth.enabled: false` no authentication properties render. Probe paths are prefixed with `contextPath`.
- Support for mounting `externalApplicationConfig` Secrets into the application deployment as additional, lower-precedence Spring config sources. [#1708](https://github.com/eclipse-tractusx/bpdm/issues/1708)
- Template helpers to derive in-cluster connection details (Postgres, Keycloak and BPDM service URLs and Secret names) from the deployed dependencies, and to resolve-or-generate Secret values. [#1708](https://github.com/eclipse-tractusx/bpdm/issues/1708)
- The application deployment sets `JAVA_TOOL_OPTIONS` from the chart's `javaToolOptions` value when it is not empty.

## [1.0.3] - 2025-03-06

### Changed

- Add security context configuration to the deployment's init container

## [1.0.2] - 2024-10-25

### Changed

- Add template to infer Central-IDP service names [#994](https://github.com/eclipse-tractusx/bpdm/issues/994)
- Add missing security context to startupDelay init containers in BPDM deployments [#1089](https://github.com/eclipse-tractusx/bpdm/pull/1089)
- Add missing resource limits to the initcontainer [##1154](https://github.com/eclipse-tractusx/bpdm/issues/1154)

## [1.0.1] - 2024-07-10

### Changed

- add configurable startup delay to deployment

## [1.0.0] - 2024-03-24

### Added

- created BDPM Common Chart

## Notice

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2023,2023 ZF Friedrichshafen AG
- SPDX-FileCopyrightText: 2023,2023 Bayerische Motoren Werke Aktiengesellschaft (BMW AG)
- SPDX-FileCopyrightText: 2023,2023 Mercedes Benz Group
- SPDX-FileCopyrightText: 2023,2023 Schaeffler AG
- SPDX-FileCopyrightText: 2023,2023 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/bpdm