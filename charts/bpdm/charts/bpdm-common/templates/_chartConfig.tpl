{{/*
Copyright (c) 2026 Contributors to the Eclipse Foundation

See the NOTICE file(s) distributed with this work for additional
information regarding copyright ownership.

This program and the accompanying materials are made available under the
terms of the Apache License, Version 2.0 which is available at
https://www.apache.org/licenses/LICENSE-2.0.

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
License for the specific language governing permissions and limitations
under the License.

SPDX-License-Identifier: Apache-2.0
*/}}

{{/*
Translates the chart's curated values (database, auth, clients, contextPath, ownerBpnL, manualSharing)
into Spring properties, the lowest-precedence config source: externalApplicationConfig,
applicationConfig and applicationSecrets override it. A value renders only when it is set, so the
application default applies otherwise. Each chart declares only the values that apply to its application; absent ones are skipped.
Host names, URLs and Secret names are rendered through `tpl`, so an umbrella chart can derive them from
the release name. Secrets are never rendered here: they reach the container as environment variables
from the referenced existing Secrets (see bpdm-common.chartConfigEnv) and are referenced through
placeholders. The database user and name fall back to their plain values when the Secret lacks the
configured key. With auth.enabled false, no authentication properties render.
*/}}
{{- define "bpdm-common.chartConfig" -}}
{{- $ctx := . -}}
{{- $v := .Values -}}
{{- $auth := $v.auth | default dict -}}
{{- $authEnabled := include "bpdm-common.authEnabled" . -}}
{{- $bpdm := dict -}}
{{- $spring := dict -}}
{{- $server := dict -}}

{{- with $v.database -}}
{{-   if .host -}}
{{-     $_ := set $bpdm "datasource" (dict "host" (tpl .host $ctx)) -}}
{{-   end -}}
{{-   $datasource := dict -}}
{{-   $name := .name -}}
{{-   if and .existingSecret .existingSecretDatabaseKey -}}
{{-     $name = printf "${CHART_DATABASE_NAME:%s}" (.name | default "bpdm") -}}
{{-   end -}}
{{-   if or .port $name -}}
{{-     $_ := set $datasource "url" (printf "jdbc:postgresql://${bpdm.datasource.host}:%v/%s" (.port | default 5432) ($name | default "bpdm")) -}}
{{-   end -}}
{{-   if and .existingSecret .existingSecretUsernameKey -}}
{{-     $_ := set $datasource "username" (printf "${CHART_DATABASE_USERNAME:%s}" (.username | default "bpdm")) -}}
{{-   else if .username -}}
{{-     $_ := set $datasource "username" .username -}}
{{-   end -}}
{{-   if .existingSecret -}}
{{-     $_ := set $datasource "password" "${CHART_DATABASE_PASSWORD}" -}}
{{-   end -}}
{{-   if .maxPoolSize -}}
{{-     $_ := set $datasource "hikari" (dict "maximum-pool-size" .maxPoolSize) -}}
{{-   end -}}
{{-   if $datasource -}}
{{-     $_ := set $spring "datasource" $datasource -}}
{{-   end -}}
{{- end -}}

{{- $security := dict -}}
{{- if $authEnabled -}}
{{-   if $auth.serverUrl -}}
{{-     $_ := set $security "auth-server-url" (tpl $auth.serverUrl $ctx | trimSuffix "/") -}}
{{-   end -}}
{{-   if $auth.realm -}}
{{-     $_ := set $security "realm" $auth.realm -}}
{{-   end -}}
{{-   if $auth.resourceClientId -}}
{{-     $_ := set $security "client-id" $auth.resourceClientId -}}
{{-   end -}}
{{- end -}}
{{- if $security -}}
{{-   $_ := set $bpdm "security" $security -}}
{{- end -}}

{{- $clients := dict -}}
{{- range $name, $client := $v.clients | default dict -}}
{{-   $client = $client | default dict -}}
{{-   $rendered := dict -}}
{{-   if $client.url -}}
{{-     $_ := set $rendered "base-url" (tpl $client.url $ctx) -}}
{{-   end -}}
{{-   if and $authEnabled $auth.serverUrl -}}
{{- /* Follows the security properties, so an applicationConfig override of them reaches the clients too. */ -}}
{{-     $_ := set $rendered "provider" (dict "issuer-uri" "${bpdm.security.auth-server-url}/realms/${bpdm.security.realm:BPDM}") -}}
{{-   end -}}
{{-   $registration := dict -}}
{{-   if and $authEnabled $client.clientId -}}
{{-     $_ := set $registration "client-id" $client.clientId -}}
{{-   end -}}
{{-   if and $authEnabled $client.existingSecret -}}
{{-     $_ := set $registration "client-secret" (printf "${%s}" (include "bpdm-common.clientSecretEnvName" $name)) -}}
{{-   end -}}
{{-   if $registration -}}
{{-     $_ := set $rendered "registration" $registration -}}
{{-   end -}}
{{-   if $rendered -}}
{{-     $_ := set $clients $name $rendered -}}
{{-   end -}}
{{- end -}}
{{- if $clients -}}
{{-   $_ := set $bpdm "client" $clients -}}
{{- end -}}

{{- if $v.ownerBpnL -}}
{{-   $_ := set $bpdm "bpn" (dict "owner-bpn-l" $v.ownerBpnL) -}}
{{- end -}}
{{- if $v.manualSharing -}}
{{-   $_ := set $bpdm "tasks" (dict "creation" (dict "fromSharingMember" (dict "starts-as-ready" false))) -}}
{{- end -}}

{{- if $v.contextPath -}}
{{-   $_ := set $server "servlet" (dict "context-path" $v.contextPath) -}}
{{- end -}}

{{- $config := dict -}}
{{- if $bpdm }}{{ $_ := set $config "bpdm" $bpdm }}{{ end -}}
{{- if $spring }}{{ $_ := set $config "spring" $spring }}{{ end -}}
{{- if $server }}{{ $_ := set $config "server" $server }}{{ end -}}
{{- if $config -}}
{{-   toYaml $config -}}
{{- end -}}
{{- end -}}

{{/*
Environment variables carrying the secrets referenced by bpdm-common.chartConfig. Their names are not
bound by Spring on their own, so they only take effect through the placeholders, and a secret set in
applicationSecrets still overrides them. The references are optional: a missing Secret only fails the
startup when nothing overrides the property, and then Spring names the unresolved placeholder.
*/}}
{{- define "bpdm-common.chartConfigEnv" -}}
{{- $ctx := . -}}
{{- with .Values.database -}}
{{-   if .existingSecret -}}
{{-     $secret := tpl .existingSecret $ctx -}}
{{-     $keys := dict "CHART_DATABASE_PASSWORD" (.existingSecretPasswordKey | default "password") -}}
{{-     if .existingSecretUsernameKey }}{{ $_ := set $keys "CHART_DATABASE_USERNAME" .existingSecretUsernameKey }}{{ end -}}
{{-     if .existingSecretDatabaseKey }}{{ $_ := set $keys "CHART_DATABASE_NAME" .existingSecretDatabaseKey }}{{ end -}}
{{-     range $env, $key := $keys }}
- name: {{ $env }}
  valueFrom:
    secretKeyRef:
      name: {{ $secret | quote }}
      key: {{ $key | quote }}
      optional: true
{{-     end -}}
{{-   end -}}
{{- end -}}
{{- $authEnabled := include "bpdm-common.authEnabled" . -}}
{{- range $name, $client := .Values.clients | default dict -}}
{{-   if and $authEnabled ($client | default dict).existingSecret }}
- name: {{ include "bpdm-common.clientSecretEnvName" $name }}
  valueFrom:
    secretKeyRef:
      name: {{ tpl $client.existingSecret $ctx | quote }}
      key: {{ $client.existingSecretKey | default "client-secret" | quote }}
      optional: true
{{-   end -}}
{{- end -}}
{{- end -}}

{{- define "bpdm-common.clientSecretEnvName" -}}
{{- printf "CHART_CLIENT_%s_SECRET" (. | snakecase | upper) -}}
{{- end -}}

{{/*
The active Spring profiles: springProfiles, plus no-auth when auth.enabled is false.
*/}}
{{- define "bpdm-common.springProfiles" -}}
{{- $profiles := .Values.springProfiles | default list -}}
{{- if and (not (include "bpdm-common.authEnabled" .)) (not (has "no-auth" $profiles)) -}}
{{-   $profiles = append $profiles "no-auth" -}}
{{- end -}}
{{- join "," $profiles -}}
{{- end -}}

{{/*
"true" unless auth.enabled is false, empty otherwise, so it can be used as a template condition.
*/}}
{{- define "bpdm-common.authEnabled" -}}
{{- $enabled := (.Values.auth | default dict).enabled -}}
{{- if not (and (kindIs "bool" $enabled) (not $enabled)) -}}true{{- end -}}
{{- end -}}

{{/*
Renders a probe, prefixing its HTTP path with contextPath, since the actuator endpoints share the
application's servlet context. Takes a list of the probe and the root context.
*/}}
{{- define "bpdm-common.probe" -}}
{{- $probe := deepCopy (index . 0) -}}
{{- $contextPath := (index . 1).Values.contextPath | default "" | trimSuffix "/" -}}
{{- if $contextPath -}}
{{-   with $probe.httpGet -}}
{{-     $_ := set . "path" (printf "%s/%s" $contextPath ((.path | default "") | trimPrefix "/")) -}}
{{-   end -}}
{{- end -}}
{{- toYaml $probe -}}
{{- end -}}
