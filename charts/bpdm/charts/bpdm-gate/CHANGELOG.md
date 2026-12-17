# Changelog

All notable changes to this project will be documented in this file.

The format is based on Keep a Changelog (https://keepachangelog.com/en/1.0.0/),

## [8.3.0] - tbd

### Added

- Dedicated values for the typical deployment settings: `database`, `auth`, `clients.orchestrator`, `clients.pool`, `contextPath`, `ownerBpnL` and `manualSharing`. `externalApplicationConfig`, `applicationConfig` and `applicationSecrets` override them. Credentials are read from existing Secrets. Host names, URLs and Secret names may use templates such as `{{ .Release.Name }}`.
- `database.existingSecretUsernameKey` and `database.existingSecretDatabaseKey` read the database user and name from `database.existingSecret`.
- Probe paths are prefixed with `contextPath`, so they stay relative to it.
- `auth.enabled: false` activates the `no-auth` profile.
- `javaToolOptions` passes JVM flags to the application as `JAVA_TOOL_OPTIONS`. It defaults to `-XX:MaxRAMPercentage=65`, which raises the heap limit from the JVM's default of 25% of the container memory limit to 65%.

### Changed

- The memory request and limit are lowered from 1Gi to 640Mi.
- The CPU request is lowered from 100m to 50m.
- The probes time out after 3 seconds instead of 1.
- The liveness and readiness probes run every 10 seconds instead of 5, so a container is restarted after 50 seconds without response instead of 25.
- The startup probe starts after 10 seconds instead of 30 and allows 44 failures instead of 40, keeping the 230 seconds a start may take.

## [8.2.0] - unreleased

### Changed

- Increase appversion to 7.6.0

## [8.1.0] - 2026-09-08

### Changed

- Increase appversion to 7.5.0

## [8.0.0] - 2026-06-10

### Added

- New `externalApplicationConfig` value to load additional application configuration from existing Secrets. Each referenced Secret provides an `application.yml` that is mounted as a lower-precedence config source, layered beneath the chart's own `applicationConfig`. This lets connection and credential settings be supplied from externally managed Secrets. [#1708](https://github.com/eclipse-tractusx/bpdm/issues/1708)

### Breaking

- Replaced Bitnami Postgres dependency with CloudPirates Postgres dependency [#1625](https://github.com/eclipse-tractusx/bpdm/issues/1625)

### Changed

- Increase appversion to 7.4.0


## [7.3.0] - 2025-03-06

- Increase appversion to 7.3.0

## [7.2.0] - 2025-12-1

- Increase appversion to 7.2.0

## [7.1.0] - 2025-09-30

- fix vulnerability in deployments by providing read-only volume mounts

## [7.0.0] - 2025-06-16

- Increase appversion to 7.0.0

## [6.3.0] - 2025-03-06

- Increase appversion to 6.3.0
- update Central-IDP dependency to 4.0.0 [#1145](https://github.com/eclipse-tractusx/bpdm/pull/1145)
- Add missing seccomp profile [#1152](https://github.com/eclipse-tractusx/bpdm/issues/1152)
- Add missing resource limits to the initcontainer [##1154](https://github.com/eclipse-tractusx/bpdm/issues/1154)

## [6.2.0] - 2024-11-28

- Increase appversion to 6.2.0
- Replace Keycloak dependency with Central-IDP dependency [#994](https://github.com/eclipse-tractusx/bpdm/issues/994)
- Fix bug on disabling Postgres and Central-IDP dependencies. Dependencies are now directly referenced by fullnameOverrides [#1086](https://github.com/eclipse-tractusx/bpdm/issues/1086)
- Add missing security context to startupDelay init containers in BPDM deployments [#1089](https://github.com/eclipse-tractusx/bpdm/pull/1089)


## [6.1.0] - 2024-07-15

### Changed

- Increase appversion to 6.1.0
- Increased range of CPU request and limit
- Reduced initial delay of startup probe
- Value for delaying startup of application container.
  This decreases crashes when waiting for Keycloak and Postgres dependencies to be up.

## [6.0.1] - 2024-05-27

### Changed

- Increase appversion to 6.0.1
- Default pull policy from 'Always' to 'IfNotPresent'
- Added documentation for default values in the README

## [6.0.0] - 2024-05-15

### Major Breaking

- Postgres Chart dependency version from 14 to 15: When using the Postgres deployment managed by the BPDM Chart please mind to migrate your data as this update is not backwards compatible.

### Added

- BPDM common library chart dependency containing utility template functionality

### Changed

- update to BPDM application version 6.0.0 (Please consult the app's release and changelog for the result impact)

## [5.0.4] - 2024-03-29

### Added

- add dependency to BPDM Common Chart

## [5.0.3] - 2024-03-12

### Changed

- update app version to 5.0.1

## [5.0.2] - 2024-03-01

### Changed

- default dependency service names

## [5.0.1] - 2024-02-23

### Changed

- set default memory limit and request to 512 Mi

## [5.0.0] - 2024-02-10

### Changed

- Update application version to 5.0.0
- increase container's default groupid to 10001
- container is now executed with read-only root file systems
- update copyright for 2024

## [4.1.0] - 2023-11-03

### Changed

- Update application version to 4.1.0

## [4.0.1] - 2023-08-28

### Changed

- Update application version to 4.0.1

## [4.0.0] - 2023-08-18

### Changed

- Update application version to 4.0.0
- add missing license headers to ingress templates
- change default registry for image to dockerhub

### Added

- postgres chart dependency for persistence

## [3.3.0] - 2023-03-17

### Changed

- Update application version to 3.2.0

## [3.2.0] - 2023-03-16

### Changed

- Startup, Readiness and Liveness probes can now be fully configured over the values

## [3.1.0] - 2023-03-08

### Changed

- Update application version to 3.1.0

## [3.0.6] - 2023-02-24

### Changed

- Update application version to 3.0.3

## [3.0.5] - 2023-02-16

### Changed

- Update application version to 3.0.2

### Fixed

- fixed bug causing missing apiVersion on Ingress resource
- fixed port of startup probe
- fixed liveness probe endpoint

## [3.0.4] - 2022-01-27

### Added

- LICENSE file
- README file
- Copyright headers
- CHANGELOG file

## [3.0.3] - 2022-01-25

### Changed

- Update application version to 3.0.1

## [3.0.2] - 2022-01-23

## Changed

- Image now being pulled from catenax-ng/tx-bpdm by default.

## [3.0.1] - 2022-01-20

## Changed

- Update application version to 3.0.0

## Notice

This work is licensed under the [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0).

- SPDX-License-Identifier: Apache-2.0
- SPDX-FileCopyrightText: 2023,2023 ZF Friedrichshafen AG
- SPDX-FileCopyrightText: 2023,2023 Bayerische Motoren Werke Aktiengesellschaft (BMW AG)
- SPDX-FileCopyrightText: 2023,2023 Mercedes Benz Group
- SPDX-FileCopyrightText: 2023,2023 Schaeffler AG
- SPDX-FileCopyrightText: 2023,2023 Contributors to the Eclipse Foundation
- Source URL: https://github.com/eclipse-tractusx/bpdm
