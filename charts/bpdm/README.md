# bpdm

![Version: 7.3.0-SNAPSHOT](https://img.shields.io/badge/Version-7.3.0--SNAPSHOT-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 7.7.0-SNAPSHOT](https://img.shields.io/badge/AppVersion-7.7.0--SNAPSHOT-informational?style=flat-square)

Deploys the full BPDM application stack as a single release and configures it end to
end, showcasing how a golden record process is realized for a single sharing member.

**Homepage:** <https://github.com/eclipse-tractusx/bpdm>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| Nico Koprowski |  |  |

## Source Code

* <https://github.com/eclipse-tractusx/bpdm>

## Requirements

| Repository | Name | Version |
|------------|------|---------|
|  | bpdm-cleaning-service-dummy(bpdm-cleaning-service-dummy) | 5.3.0-SNAPSHOT |
|  | bpdm-common | 2.0.0 |
|  | bpdm-gate(bpdm-gate) | 8.3.0-SNAPSHOT |
|  | bpdm-orchestrator(bpdm-orchestrator) | 5.3.0-SNAPSHOT |
|  | bpdm-pool(bpdm-pool) | 9.3.0-SNAPSHOT |
| oci://registry-1.docker.io/cloudpirates | keycloak | 0.21.10 |
| oci://registry-1.docker.io/cloudpirates | postgres(postgres) | 0.11.0 |

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| bpdm-cleaning-service-dummy.auth.serverUrl | string | `"http://{{ .Release.Name }}-bpdm-keycloak"` |  |
| bpdm-cleaning-service-dummy.clients.orchestrator.clientId | string | `"BPDM_CLEANING_SERVICE_DUMMY"` |  |
| bpdm-cleaning-service-dummy.clients.orchestrator.existingSecret | string | `"{{ .Release.Name }}-realm"` |  |
| bpdm-cleaning-service-dummy.clients.orchestrator.existingSecretKey | string | `"cleaning-dummy-client-secret"` |  |
| bpdm-cleaning-service-dummy.clients.orchestrator.url | string | `"http://{{ .Release.Name }}-bpdm-orchestrator"` |  |
| bpdm-cleaning-service-dummy.enabled | bool | `true` |  |
| bpdm-gate.auth.serverUrl | string | `"http://{{ .Release.Name }}-bpdm-keycloak"` |  |
| bpdm-gate.clients.orchestrator.clientId | string | `"BPDM_TASK_CREATOR"` |  |
| bpdm-gate.clients.orchestrator.existingSecret | string | `"{{ .Release.Name }}-realm"` |  |
| bpdm-gate.clients.orchestrator.existingSecretKey | string | `"task-creator-client-secret"` |  |
| bpdm-gate.clients.orchestrator.url | string | `"http://{{ .Release.Name }}-bpdm-orchestrator"` |  |
| bpdm-gate.clients.pool.clientId | string | `"BPDM_SHARING_MEMBER"` |  |
| bpdm-gate.clients.pool.existingSecret | string | `"{{ .Release.Name }}-realm"` |  |
| bpdm-gate.clients.pool.existingSecretKey | string | `"sharing-member-client-secret"` |  |
| bpdm-gate.clients.pool.url | string | `"http://{{ .Release.Name }}-bpdm-pool"` |  |
| bpdm-gate.database.existingSecret | string | `"{{ .Release.Name }}-postgres-connection-config"` |  |
| bpdm-gate.database.existingSecretDatabaseKey | string | `"database"` |  |
| bpdm-gate.database.existingSecretUsernameKey | string | `"username"` |  |
| bpdm-gate.database.host | string | `"{{ .Release.Name }}-bpdm-postgres"` |  |
| bpdm-gate.enabled | bool | `true` |  |
| bpdm-orchestrator.auth.serverUrl | string | `"http://{{ .Release.Name }}-bpdm-keycloak"` |  |
| bpdm-orchestrator.database.existingSecret | string | `"{{ .Release.Name }}-postgres-connection-config"` |  |
| bpdm-orchestrator.database.existingSecretDatabaseKey | string | `"database"` |  |
| bpdm-orchestrator.database.existingSecretUsernameKey | string | `"username"` |  |
| bpdm-orchestrator.database.host | string | `"{{ .Release.Name }}-bpdm-postgres"` |  |
| bpdm-orchestrator.enabled | bool | `true` |  |
| bpdm-pool.auth.serverUrl | string | `"http://{{ .Release.Name }}-bpdm-keycloak"` |  |
| bpdm-pool.clients.orchestrator.clientId | string | `"BPDM_REFINER_POOL_SYNC"` |  |
| bpdm-pool.clients.orchestrator.existingSecret | string | `"{{ .Release.Name }}-realm"` |  |
| bpdm-pool.clients.orchestrator.existingSecretKey | string | `"refiner-pool-sync-client-secret"` |  |
| bpdm-pool.clients.orchestrator.url | string | `"http://{{ .Release.Name }}-bpdm-orchestrator"` |  |
| bpdm-pool.database.existingSecret | string | `"{{ .Release.Name }}-postgres-connection-config"` |  |
| bpdm-pool.database.existingSecretDatabaseKey | string | `"database"` |  |
| bpdm-pool.database.existingSecretUsernameKey | string | `"username"` |  |
| bpdm-pool.database.host | string | `"{{ .Release.Name }}-bpdm-postgres"` |  |
| bpdm-pool.enabled | bool | `true` |  |
| bpdmDatabase.database | string | `"bpdm"` |  |
| bpdmDatabase.password | string | `""` |  |
| bpdmDatabase.username | string | `"bpdm"` |  |
| bpdmRealm.clients.admin.secret | string | `""` |  |
| bpdmRealm.clients.cleaningDummy.secret | string | `""` |  |
| bpdmRealm.clients.gate.secret | string | `""` |  |
| bpdmRealm.clients.gateInputConsumer.secret | string | `""` |  |
| bpdmRealm.clients.gateInputManager.secret | string | `""` |  |
| bpdmRealm.clients.gateOutputConsumer.secret | string | `""` |  |
| bpdmRealm.clients.orchestrator.secret | string | `""` |  |
| bpdmRealm.clients.participant.secret | string | `""` |  |
| bpdmRealm.clients.pool.secret | string | `""` |  |
| bpdmRealm.clients.refinerClean.secret | string | `""` |  |
| bpdmRealm.clients.refinerCleanAndSync.secret | string | `""` |  |
| bpdmRealm.clients.refinerPoolSync.secret | string | `""` |  |
| bpdmRealm.clients.sharingMember.secret | string | `""` |  |
| bpdmRealm.clients.taskCreator.secret | string | `""` |  |
| keycloak.enabled | bool | `true` |  |
| keycloak.extraVolumeMounts[0].mountPath | string | `"/opt/keycloak/data/import"` |  |
| keycloak.extraVolumeMounts[0].name | string | `"realm-config"` |  |
| keycloak.extraVolumeMounts[0].readOnly | bool | `true` |  |
| keycloak.extraVolumes[0].name | string | `"realm-config"` |  |
| keycloak.extraVolumes[0].secret.secretName | string | `"{{ include \"bpdm.realmConfig.name\" . }}"` |  |
| keycloak.keycloak.production | bool | `false` |  |
| keycloak.mariadb.enabled | bool | `false` |  |
| keycloak.nameOverride | string | `"bpdm-keycloak"` |  |
| keycloak.postgres.enabled | bool | `true` |  |
| keycloak.postgres.resources.limits.cpu | string | `"500m"` |  |
| keycloak.postgres.resources.limits.memory | string | `"256Mi"` |  |
| keycloak.postgres.resources.requests.cpu | string | `"50m"` |  |
| keycloak.postgres.resources.requests.memory | string | `"128Mi"` |  |
| keycloak.realm.import | bool | `true` |  |
| keycloak.resources.limits.cpu | int | `1` |  |
| keycloak.resources.limits.memory | string | `"1Gi"` |  |
| keycloak.resources.requests.cpu | string | `"100m"` |  |
| keycloak.resources.requests.memory | string | `"1Gi"` |  |
| keycloak.service.httpPort | int | `80` |  |
| postgres.customUser.existingSecret | string | `"{{ include \"bpdm.postgresConnectionConfig.name\" . }}"` |  |
| postgres.customUser.secretKeys.database | string | `"database"` |  |
| postgres.customUser.secretKeys.name | string | `"username"` |  |
| postgres.customUser.secretKeys.password | string | `"password"` |  |
| postgres.enabled | bool | `true` |  |
| postgres.nameOverride | string | `"bpdm-postgres"` |  |
| postgres.resources.limits.cpu | int | `1` |  |
| postgres.resources.limits.memory | string | `"1Gi"` |  |
| postgres.resources.requests.cpu | string | `"100m"` |  |
| postgres.resources.requests.memory | string | `"256Mi"` |  |
| tests.enabled | bool | `false` |  |
| tests.image.pullPolicy | string | `"IfNotPresent"` |  |
| tests.image.registry | string | `"docker.io"` |  |
| tests.image.repository | string | `"curlimages/curl"` |  |
| tests.image.tag | string | `"8.23.0@sha256:3fb7e13e5d179a845c97d78204f3f1064d1907037f26a3ebf91710571151fd93"` |  |
| tests.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| tests.securityContext.capabilities.drop[0] | string | `"ALL"` |  |
| tests.securityContext.readOnlyRootFilesystem | bool | `true` |  |
| tests.securityContext.runAsGroup | int | `10001` |  |
| tests.securityContext.runAsNonRoot | bool | `true` |  |
| tests.securityContext.runAsUser | int | `10001` |  |
| tests.securityContext.seccompProfile.type | string | `"RuntimeDefault"` |  |

----------------------------------------------
Autogenerated from chart metadata using [helm-docs v1.14.2](https://github.com/norwoodj/helm-docs/releases/v1.14.2)
