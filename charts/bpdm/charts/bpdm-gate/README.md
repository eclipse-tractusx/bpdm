# bpdm-gate

![Version: 8.3.0-SNAPSHOT](https://img.shields.io/badge/Version-8.3.0--SNAPSHOT-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 7.7.0-SNAPSHOT](https://img.shields.io/badge/AppVersion-7.7.0--SNAPSHOT-informational?style=flat-square)

A Helm chart for deploying the BPDM gate service

**Homepage:** <https://eclipse-tractusx.github.io/docs/kits/Business%20Partner%20Kit/Adoption%20View>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| Nico Koprowski |  |  |
| Sujit Karne |  |  |

## Source Code

* <https://github.com/eclipse-tractusx/bpdm>

## Requirements

| Repository | Name | Version |
|------------|------|---------|
| file://../bpdm-common | bpdm-common | 2.0.0 |

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.labelSelector.matchExpressions[0].key | string | `"app.kubernetes.io/name"` |  |
| affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.labelSelector.matchExpressions[0].operator | string | `"DoesNotExist"` |  |
| affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].podAffinityTerm.topologyKey | string | `"kubernetes.io/hostname"` |  |
| affinity.podAntiAffinity.preferredDuringSchedulingIgnoredDuringExecution[0].weight | int | `100` |  |
| applicationConfig | string | `nil` | Spring Boot application properties; they override the chart's dedicated values and externalApplicationConfig |
| applicationSecrets | string | `nil` | Spring Boot application properties holding secrets, stored in a Secret; they override every other configuration value |
| auth.enabled | bool | `true` | Whether the API and the client connections are authenticated; `false` activates the `no-auth` profile |
| auth.realm | string | `""` | Realm issuing the access tokens (application default: `BPDM`) |
| auth.resourceClientId | string | `""` | Client whose roles in the access token grant permissions in this application (application default: `BPDM_GATE`) |
| auth.serverUrl | string | `""` | Base URL of the identity provider, e.g. `https://idp.example.com/auth`; the client connections request their tokens there too; rendered through `tpl` |
| autoscaling.enabled | bool | `false` |  |
| clients.orchestrator.clientId | string | `""` | OAuth2 client the Gate requests its Orchestrator tokens with (application default: `BPDM_TASK_CREATOR`) |
| clients.orchestrator.existingSecret | string | `""` | Name of an existing Secret holding that client's secret; rendered through `tpl` |
| clients.orchestrator.existingSecretKey | string | `"client-secret"` | Key of the client secret in `existingSecret` |
| clients.orchestrator.url | string | `""` | Base URL of the Orchestrator API; rendered through `tpl` (application default: `http://localhost:8085`) |
| clients.pool.clientId | string | `""` | OAuth2 client the Gate requests its Pool tokens with (application default: `BPDM_SHARING_MEMBER`) |
| clients.pool.existingSecret | string | `""` | Name of an existing Secret holding that client's secret; rendered through `tpl` |
| clients.pool.existingSecretKey | string | `"client-secret"` | Key of the client secret in `existingSecret` |
| clients.pool.url | string | `""` | Base URL of the Pool API; rendered through `tpl` (application default: `http://localhost:8080`) |
| configMountSecurity.readOnly | bool | `true` |  |
| configMountSecurity.recursiveReadOnly | string | `"Enabled"` |  |
| contextPath | string | `""` | Servlet context path the API is served under, e.g. `/pool`. The probe paths are prefixed with it, so keep them relative to it. |
| database.existingSecret | string | `""` | Name of an existing Secret holding the database user's password; rendered through `tpl` |
| database.existingSecretPasswordKey | string | `"password"` | Key of the password in `existingSecret` |
| database.host | string | `""` | Host name of the PostgreSQL server (application default: `localhost`); rendered through `tpl` |
| database.maxPoolSize | int | `nil` | Maximum number of connections in the connection pool (application default: `10`) |
| database.name | string | `""` | Name of the database (application default: `bpdm`) |
| database.port | int | `nil` | Port of the PostgreSQL server (application default: `5432`) |
| database.username | string | `""` | Database user (application default: `bpdm`) |
| externalApplicationConfig | list | `[]` | Names of existing Secrets (managed outside this chart), each holding an `application.yml` that is loaded as an additional application config source; rendered through `tpl`. Later entries override earlier ones. They override the chart's dedicated values; applicationConfig and applicationSecrets override them. |
| fullnameOverride | string | `nil` |  |
| image.pullPolicy | string | `"IfNotPresent"` |  |
| image.registry | string | `"docker.io"` |  |
| image.repository | string | `"tractusx/bpdm-gate"` |  |
| image.tag | string | `""` |  |
| imagePullSecrets | list | `[]` |  |
| ingress.annotations | object | `{}` |  |
| ingress.enabled | bool | `false` |  |
| ingress.hosts | list | `[]` |  |
| ingress.tls | list | `[]` |  |
| livenessProbe.failureThreshold | int | `5` |  |
| livenessProbe.httpGet.path | string | `"/actuator/health/liveness"` |  |
| livenessProbe.httpGet.port | int | `8081` |  |
| livenessProbe.httpGet.scheme | string | `"HTTP"` |  |
| livenessProbe.initialDelaySeconds | int | `5` |  |
| livenessProbe.periodSeconds | int | `5` |  |
| livenessProbe.successThreshold | int | `1` |  |
| livenessProbe.timeoutSeconds | int | `1` |  |
| manualSharing | bool | `false` | Whether uploaded business partners wait to be set ready before they enter the golden record process |
| nameOverride | string | `nil` |  |
| nodeSelector | object | `{}` |  |
| ownerBpnL | string | `""` | BPNL of the company owning this Gate. When set, only that company's users can access the Gate; when empty, each company gets its own tenant. |
| podAnnotations | object | `{}` |  |
| readinessProbe.failureThreshold | int | `5` |  |
| readinessProbe.httpGet.path | string | `"/actuator/health/readiness"` |  |
| readinessProbe.httpGet.port | int | `8081` |  |
| readinessProbe.httpGet.scheme | string | `"HTTP"` |  |
| readinessProbe.initialDelaySeconds | int | `5` |  |
| readinessProbe.periodSeconds | int | `5` |  |
| readinessProbe.successThreshold | int | `1` |  |
| readinessProbe.timeoutSeconds | int | `1` |  |
| replicaCount | int | `1` |  |
| resources.limits.cpu | int | `1` |  |
| resources.limits.memory | string | `"1Gi"` |  |
| resources.requests.cpu | string | `"100m"` |  |
| resources.requests.memory | string | `"1Gi"` |  |
| securityContext.allowPrivilegeEscalation | bool | `false` |  |
| securityContext.capabilities.drop[0] | string | `"ALL"` |  |
| securityContext.readOnlyRootFilesystem | bool | `true` |  |
| securityContext.runAsGroup | int | `10001` |  |
| securityContext.runAsNonRoot | bool | `true` |  |
| securityContext.runAsUser | int | `10001` |  |
| securityContext.seccompProfile.type | string | `"RuntimeDefault"` |  |
| service.port | int | `80` |  |
| service.targetPort | int | `8081` |  |
| service.type | string | `"ClusterIP"` |  |
| springProfiles | list | `[]` |  |
| startupDelaySeconds | int | `90` |  |
| startupProbe.failureThreshold | int | `40` |  |
| startupProbe.httpGet.path | string | `"/actuator/health/readiness"` |  |
| startupProbe.httpGet.port | int | `8081` |  |
| startupProbe.httpGet.scheme | string | `"HTTP"` |  |
| startupProbe.initialDelaySeconds | int | `30` |  |
| startupProbe.periodSeconds | int | `5` |  |
| startupProbe.successThreshold | int | `1` |  |
| startupProbe.timeoutSeconds | int | `1` |  |
| tolerations | list | `[]` |  |

----------------------------------------------
Autogenerated from chart metadata using [helm-docs v1.14.2](https://github.com/norwoodj/helm-docs/releases/v1.14.2)
