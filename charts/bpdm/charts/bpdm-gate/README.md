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
| applicationConfig | string | `nil` | Spring Boot properties |
| applicationSecrets | string | `nil` | Spring Boot properties stored in a Secret |
| auth.enabled | bool | `true` | `false` activates the `no-auth` profile |
| auth.realm | string | `""` | Realm (app default `BPDM`) |
| auth.resourceClientId | string | `""` | Client whose token roles grant permissions here (app default `BPDM_GATE`) |
| auth.serverUrl | string | `""` | Identity provider base URL, e.g. `https://idp.example.com/auth`; also issues the client tokens |
| autoscaling.enabled | bool | `false` |  |
| clients.orchestrator.clientId | string | `""` | OAuth2 client for Orchestrator tokens (app default `BPDM_TASK_CREATOR`) |
| clients.orchestrator.existingSecret | string | `""` | Existing Secret with the client secret |
| clients.orchestrator.existingSecretKey | string | `"client-secret"` | Client secret key in `existingSecret` |
| clients.orchestrator.url | string | `""` | Orchestrator API base URL (app default `http://localhost:8085`) |
| clients.pool.clientId | string | `""` | OAuth2 client for Pool tokens (app default `BPDM_SHARING_MEMBER`) |
| clients.pool.existingSecret | string | `""` | Existing Secret with the client secret |
| clients.pool.existingSecretKey | string | `"client-secret"` | Client secret key in `existingSecret` |
| clients.pool.url | string | `""` | Pool API base URL (app default `http://localhost:8080`) |
| configMountSecurity.readOnly | bool | `true` |  |
| configMountSecurity.recursiveReadOnly | string | `"Enabled"` |  |
| contextPath | string | `""` | Servlet context path, e.g. `/pool`; probe paths are prefixed with it |
| database.existingSecret | string | `""` | Existing Secret with the database password |
| database.existingSecretDatabaseKey | string | `""` | Database name key in `existingSecret`; `name` applies when the Secret lacks it |
| database.existingSecretPasswordKey | string | `"password"` | Password key in `existingSecret` |
| database.existingSecretUsernameKey | string | `""` | Username key in `existingSecret`; `username` applies when the Secret lacks it |
| database.host | string | `""` | PostgreSQL host (app default `localhost`) |
| database.maxPoolSize | int | `nil` | Maximum connection pool size (app default `10`) |
| database.name | string | `""` | Database name (app default `bpdm`) |
| database.port | int | `nil` | PostgreSQL port (app default `5432`) |
| database.username | string | `""` | Database user (app default `bpdm`) |
| externalApplicationConfig | list | `[]` | Existing Secrets, each with an `application.yml` key, loaded as Spring config |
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
| javaToolOptions | string | `"-XX:MaxRAMPercentage=65"` | JVM flags passed as `JAVA_TOOL_OPTIONS`; the JVM logs them at startup, so never put secrets here |
| livenessProbe.failureThreshold | int | `5` |  |
| livenessProbe.httpGet.path | string | `"/actuator/health/liveness"` |  |
| livenessProbe.httpGet.port | int | `8081` |  |
| livenessProbe.httpGet.scheme | string | `"HTTP"` |  |
| livenessProbe.initialDelaySeconds | int | `5` |  |
| livenessProbe.periodSeconds | int | `10` |  |
| livenessProbe.successThreshold | int | `1` |  |
| livenessProbe.timeoutSeconds | int | `3` |  |
| manualSharing | bool | `false` | If true, uploaded business partners wait to be set ready before entering the golden record process |
| nameOverride | string | `nil` |  |
| nodeSelector | object | `{}` |  |
| ownerBpnL | string | `""` | BPNL owning this Gate; when empty, every company gets its own tenant |
| podAnnotations | object | `{}` |  |
| readinessProbe.failureThreshold | int | `5` |  |
| readinessProbe.httpGet.path | string | `"/actuator/health/readiness"` |  |
| readinessProbe.httpGet.port | int | `8081` |  |
| readinessProbe.httpGet.scheme | string | `"HTTP"` |  |
| readinessProbe.initialDelaySeconds | int | `5` |  |
| readinessProbe.periodSeconds | int | `10` |  |
| readinessProbe.successThreshold | int | `1` |  |
| readinessProbe.timeoutSeconds | int | `3` |  |
| replicaCount | int | `1` |  |
| resources.limits.cpu | int | `1` |  |
| resources.limits.memory | string | `"640Mi"` |  |
| resources.requests.cpu | string | `"50m"` |  |
| resources.requests.memory | string | `"640Mi"` |  |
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
| startupProbe.failureThreshold | int | `44` |  |
| startupProbe.httpGet.path | string | `"/actuator/health/readiness"` |  |
| startupProbe.httpGet.port | int | `8081` |  |
| startupProbe.httpGet.scheme | string | `"HTTP"` |  |
| startupProbe.initialDelaySeconds | int | `10` |  |
| startupProbe.periodSeconds | int | `5` |  |
| startupProbe.successThreshold | int | `1` |  |
| startupProbe.timeoutSeconds | int | `3` |  |
| tolerations | list | `[]` |  |

----------------------------------------------
Autogenerated from chart metadata using [helm-docs v1.14.2](https://github.com/norwoodj/helm-docs/releases/v1.14.2)
