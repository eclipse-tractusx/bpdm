# Changelog 

All notable changes to this project will be documented in this file.

The format is based on Keep a Changelog (https://keepachangelog.com/en/1.0.0/),

For changes to the BPDM Helm charts please consult the [changelog](charts/bpdm/CHANGELOG.md) of the charts directly.

## [Unreleased]

### Added

- BPDM Gate: The OpenAPI document of the V6 and V7 APIs now declares the limits behind their existing behaviour: at most 255 characters per text field (20 for `ultimateOwnerBpnl`), at most `bpdm.api.upsert-limit` entries per business partner or relation upsert request, the BPN format of the BPNs in the output, non-negative counts in the statistics and changelog page responses, and the fields every request or response carries as required. The APIs themselves behave as before. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Pool: The OpenAPI document of the V6 and V7 APIs now declares the limits behind their existing behaviour: maximum text lengths and collection sizes, the country code and BPN formats, and the required fields. The APIs themselves behave as before. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Orchestrator: The OpenAPI document of the V6 and V7 APIs now declares the limits behind their existing behaviour: at most 255 characters per text field, at most `bpdm.api.upsert-limit` entries per task creation or task result request, a task reservation amount between 1 and `bpdm.api.upsert-limit`, the UUID format of task and record identifiers, and the fields every request or response carries as required. The APIs themselves behave as before. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Gate: The V7 relation output now carries a `createdAt` field reporting when the relation output was created, as CX-0074 defines for business partner relations. [#1691](https://github.com/eclipse-tractusx/bpdm/issues/1691)

### Changed

- BPDM System Tester: The `tractusx/bpdm-system-tester` Docker image is no longer published. The system tester is repository-internal test code: CI builds its image itself, and a run against a deployment uses the JAR built from source.

### Fixed

- BPDM Pool: The OpenAPI document of the V6 and V7 APIs now lists `longitude` and `latitude` of a geographic coordinate as required, as the APIs have enforced since 7.3.0. [#1966](https://github.com/eclipse-tractusx/bpdm/issues/1966)
- BPDM Gate: The V6 and V7 APIs accept a geographic coordinate whose `longitude` or `latitude` is left out or `null` again and store the missing value as absent, instead of storing it as `0.0` as before 7.3.0. Business partner input upserts rejected such a coordinate with status 400 since 7.3.0, CSV uploads since 7.6.0. A coordinate without any value is dropped. [#1966](https://github.com/eclipse-tractusx/bpdm/issues/1966)
- BPDM Gate: Relations of type `IsManagedBy`, `IsOwnedBy` and `IsAlternativeHeadquarterFor` are shared again as relations between the BPNLs of the related business partners, whatever address type those business partners were refined to, instead of ending in a `SharingProcessError`. [#1981](https://github.com/eclipse-tractusx/bpdm/issues/1981)
- BPDM Gate: The OpenAPI document of the V6 and V7 APIs no longer lists the non-existent fields `postalAddress`, `bpnL` and `bpnA` as required. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Gate: The OpenAPI document of the V6 and V7 APIs now shows the field descriptions of the relation requests and responses and of the error response, and lists the fields of the error response as required. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Pool: The OpenAPI document of the V6 and V7 APIs no longer lists the non-existent field `requestKey` in the legal entity, site and address create and update requests. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Pool: The OpenAPI document of the V6 API now names the fields `isCatenaXMemberData` of the legal entity requests and `isActive` of the legal forms as they are sent, instead of `catenaXMemberData` and `active`. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Orchestrator: The OpenAPI document of the V6 and V7 APIs no longer lists the `amount` of the task reservation request as required, since it defaults to 10. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Orchestrator: The entries of the V6 and V7 golden record task reservation responses no longer carry the field `requestKey`, a duplicate of `taskId`. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)
- BPDM Orchestrator: The OpenAPI document of the V7 API now gives the task state search entry and the finished task event their own schemas `TaskStateEntryV7Dto` and `FinishedTaskEventV7Dto` instead of sharing `Entry` and `Event` with the V6 API. The OpenAPI document of the V6 and V7 APIs shows the descriptions of the uncategorized name parts. [#1969](https://github.com/eclipse-tractusx/bpdm/issues/1969)

## [7.6.0] - 2026-11-26

### Added

- BPDM Gate: Support sharing business partners through alternative refinement processes [#1949](https://github.com/eclipse-tractusx/bpdm/issues/1949)
- BPDM Pool: New `/v7/countries` and `/v6/countries` metadata endpoints list the supported country codes with their names and descriptions. They replace the fixed country enumeration in the OpenAPI documents of Pool and Gate [#1862](https://github.com/eclipse-tractusx/bpdm/issues/1862)
- BPDM Orchestrator: The V7 business partner data gained an additive `uncategorized.scriptVariants` field carrying uncategorized name parts per `scriptCode`, so the Gate's script variant name parts now round-trip through golden record tasks into the business partner output instead of being lost [#1906](https://github.com/eclipse-tractusx/bpdm/issues/1906)

### Changed

- BPDM Gate: Sharing business partners no longer rejects an unsupported address country code. Such a business partner is rejected during the golden record process instead [#1862](https://github.com/eclipse-tractusx/bpdm/issues/1862)
- BPDM Pool: Every referenced BPN now resolves case-insensitively, so a lower-case BPN in a create, update or relation request names the same business partner as its upper-case form instead of being reported as unknown [#1930](https://github.com/eclipse-tractusx/bpdm/issues/1930)
- BPDM Pool: An address now keeps the script variants its legal entity and sites are still named in and drops the rest, so a write no longer has to restate another business partner's scripts to keep it readable and the `ScriptVariantCoverageStillNeeded` error is gone. A golden record task creating a site on the legal address in a script the legal address lacks now adds that script instead of being rejected [#1869](https://github.com/eclipse-tractusx/bpdm/issues/1869)
- BPDM Gate: Searching the business partner and relation changelogs ignores unknown external IDs instead of reporting them as errors. The response fields `invalidEntries` and `errors` are deprecated and always `0` and empty. [#1927](https://github.com/eclipse-tractusx/bpdm/issues/1927)
- BPDM Gate: Setting business partners ready to be shared, upserting input relations through the V7 API and creating or updating an input relation through the V6 API report every problem at once, with one error message each, instead of only the first one found (V6 still reports an already existing relation on its own). [#1927](https://github.com/eclipse-tractusx/bpdm/issues/1927)

### Fixed

- BPDM Gate: V7 business partner outputs now return the stored address identifiers in `address.identifiers`, which was previously always empty.
- BPDM Orchestrator: The OpenAPI document of the V6 golden record task API no longer lists V7 fields that V6 never processed (`additionalSites`, script variants, golden record relations, ultimate ownership, `updatedAt` and `isParticipantData`). V6 returned these fields empty or not at all and ignored them on input, so V6 integrations are unaffected. [#1855](https://github.com/eclipse-tractusx/bpdm/issues/1855)
- BPDM Pool and Gate: A relation's `validTo` is now inclusive, as CX-0010 requires: a relation still holds on its end date, so two validity periods meeting on one date overlap and are rejected, and a period following another starts the day after the other ends. The Gate accepts a validity period that starts and ends on the same date [#1892](https://github.com/eclipse-tractusx/bpdm/issues/1892)
- BPDM Gate: Upserting input relations through the V7 API enforces the API-wide upsert limit (`bpdm.api.upsert-limit`, 100 by default) and rejects a request that names the same external ID more than once, instead of letting the later entry win. [#1927](https://github.com/eclipse-tractusx/bpdm/issues/1927)
- BPDM Pool and Gate: Business partner states in the V6 and V7 Pool responses and the Gate output always carry `validFrom` and `validTo`, as the standard requires. A missing start is reported as the earliest date `1900-01-01T00:00:00`, a missing end as the latest date `9999-12-31T23:59:59` (UTC). On input both dates stay optional; dates before the earliest or after the latest date are treated as that date, a start on the earliest date counts as a missing start and an end on the latest date as a missing end. [#1890](https://github.com/eclipse-tractusx/bpdm/issues/1890)
- BPDM Pool: A golden record or relation task whose result could not be delivered to the Orchestrator is reported to it as an error afterwards, instead of staying reserved until the Orchestrator's pending timeout turns it into a timeout error. [#1933](https://github.com/eclipse-tractusx/bpdm/issues/1933)
- BPDM Gate: The CSV upload reports an invalid tenant BPNL or a tenant unknown to the Pool as a 400 error and a malformed or incomplete geographic coordinate as an error instead of storing it as `0.0`. It fills the street name prefix and additional name prefix from their own columns instead of the wrong ones, no longer adds an empty alternative postal address or `0.0` coordinates for blank columns, keeps a site or address state that has a type but no validity dates, and stores an empty house number as absent. [#1926](https://github.com/eclipse-tractusx/bpdm/issues/1926)
- BPDM Gate: The output address type now always describes the address's role towards the output's site. [#1886](https://github.com/eclipse-tractusx/bpdm/issues/1886)
- BPDM Gate: Creating or updating an input relation through the V6 API stores it without a reason code instead of an empty one, so the V7 API returns `null` as its reason code, and an update stores the given validity periods instead of removing them. [#1929](https://github.com/eclipse-tractusx/bpdm/issues/1929)
- BPDM Gate: Creation and update timestamps now match subsequent reads. Changes to child records update the parent timestamp, while unchanged inputs preserve it. [#1928](https://github.com/eclipse-tractusx/bpdm/issues/1928)
- BPDM Pool: The OpenAPI document describes the business partner search result with its own address schemas instead of sharing them with the address endpoints, and lists the `alternativePostalAddress`, `legalForm` and script variant `alternativeAddress` fields it omitted from several V6 and V7 request and response schemas. [#1931](https://github.com/eclipse-tractusx/bpdm/issues/1931)
- BPDM Pool: The business partner search treats an empty `bpn` as absent, so a search by legal name with an empty `bpn` returns the matching business partners instead of an empty page. [#1932](https://github.com/eclipse-tractusx/bpdm/issues/1932)

## [7.5.0] - 2026-09-08

### Breaking

- BPDM Pool, Gate and Orchestrator: Removed fields from script variants that are never written differently in another script (physical address `postalCode`, `companyPostalCode`, `taxJurisdictionCode`, street `houseNumber`, `houseNumberSupplement`, `milestone`, alternative address `postalCode`, `deliveryServiceQualifier`, `deliveryServiceNumber`) [#1593](https://github.com/eclipse-tractusx/bpdm/issues/1593)
- BPDM Pool: Removed script variants from the deprecated v6 API entirely, so a v6 write leaves a business partner without script variants.
  Please consult the [MIGRATION_GUIDE](./docs/admin/MIGRATION_GUIDE.md) [#1593](https://github.com/eclipse-tractusx/bpdm/issues/1593)
- BPDM Pool: Script variants must now carry the same mandatory content as the invariant data they mirror, be unique per script code, and stay covered by their address's script codes, so previously accepted requests can be rejected.
  Please consult the [MIGRATION_GUIDE](./docs/admin/MIGRATION_GUIDE.md) [#1593](https://github.com/eclipse-tractusx/bpdm/issues/1593)

### Added

- BPDM Pool and Gate: Legal entities carry the new ultimate owner fields `ownershipUltimate` and `ultimateOwnerBpnl` [#1718](https://github.com/eclipse-tractusx/bpdm/issues/1718)
- BPDM Pool and Gate: Support multiple sites per address; an address now reports its main site plus all additional sites [#1661](https://github.com/eclipse-tractusx/sig-release/issues/1661)
- BPDM Pool, Gate and Orchestrator: A sharing member can state further sites of its business partner's address itself, instead of relying on another record being refined to that address [#1661](https://github.com/eclipse-tractusx/sig-release/issues/1661)
- BPDM Pool, Gate and Orchestrator: `IsReplacedBy` is now also valid between two legal entities (BPNL to BPNL), expressing that the source legal entity is succeeded by the target one [#1680](https://github.com/eclipse-tractusx/bpdm/issues/1680)
- BPDM Pool, Gate and Orchestrator: `IsReplacedBy` is now also valid between two sites (BPNS to BPNS) of the same legal entity, and the Pool stores and reports site relations for the first time [#1676](https://github.com/eclipse-tractusx/bpdm/issues/1676)
- BPDM Pool and Gate: `IsReplacedBy` between two addresses (BPNA to BPNA) is now valid in every constellation, not only for a headquarter relocation [#1787](https://github.com/eclipse-tractusx/bpdm/issues/1787)

### Changed

- BPDM Pool, Gate and Orchestrator: The sites of an address are now upserted as a whole instead of accumulating, both in a golden record task and over the Pool's new optional `bpnSites` on `PUT /v7/addresses` [#1661](https://github.com/eclipse-tractusx/sig-release/issues/1661)
- BPDM Pool: A golden record task that puts a new site on an existing address now applies the site main address payload it carries to that address, instead of leaving the address content untouched [#1661](https://github.com/eclipse-tractusx/sig-release/issues/1661)
- BPDM Pool: `IsAlternativeHeadquarterFor` relations now carry direction (alternative entity to main entity), and only the main entity may own or be flagged as ultimate owner.
  Please consult the [MIGRATION_GUIDE](./docs/admin/MIGRATION_GUIDE.md) [#1764](https://github.com/eclipse-tractusx/bpdm/issues/1764)
- BPDM Pool: Searching data space participants (`memberships` in the deprecated v6 API) by an invalid BPNL now returns an empty page instead of a bad request, and matches case-insensitively
- BPDM Pool: Updating data space participants (`memberships` in the deprecated v6 API) with an invalid BPNL is now reported as an unknown legal entity (404) instead of a bad request (400)
- BPDM Pool: Updating data space participants (`memberships` in the deprecated v6 API) with the same legal entity in more than one entry is now rejected as a bad request instead of silently applying the last entry

### Fixed

- BPDM Orchestrator and Pool: Fixed the sharing member count of a golden record no longer rising after further sharing members shared it, which kept the count and its derived confidence level too low [#1810](https://github.com/eclipse-tractusx/bpdm/issues/1810)

## [7.4.0] - 2026-06-10

### Breaking

- Upgraded Postgres and Keycloak versions [#1625](https://github.com/eclipse-tractusx/bpdm/issues/1625).
  This change is breaking for operators who may use the embedded database of the delivered Charts.
  Please consult the [MIGRATION_GUIDE](./docs/admin/MIGRATION_GUIDE.md).
- BPDM Pool: The V7 address responses of `GET /v7/addresses`, `GET /v7/addresses/{bpna}`, `POST /v7/addresses/search` and `GET /v7/legal-entities/{bpnl}/addresses` carry the address fields, including `bpna`, in a nested `address` object next to `scriptVariants` instead of at the top level. This entry was added after the release. [#1966](https://github.com/eclipse-tractusx/bpdm/issues/1966)

### Added

- Script variants and script codes for business partner data [#1593](https://github.com/eclipse-tractusx/bpdm/issues/1593)
- BPDM Gate: Golden record relations to business partner output [#1630](https://github.com/eclipse-tractusx/bpdm/issues/1630)
- BPDM Pool: Seed default Business Partner Relation Reason Code via Flyway migration [#1679](https://github.com/eclipse-tractusx/bpdm/issues/1679)
- BPDM Pool: Populating Golden Record Task Business Partner's UpdatedAt [#1564](https://github.com/eclipse-tractusx/bpdm/issues/1564)
- BPDM Gate: Persist and expose golden record component `updatedAt` timestamps in output and skip stale output updates [#1689](https://github.com/eclipse-tractusx/bpdm/issues/1689)

### Changed

- BPDM Gate: Fix V7 relation output changelog always showing "UPDATE" type even if the relation output has been created [#1665](https://github.com/eclipse-tractusx/bpdm/issues/1665)
- BPDM Gate: Fix rare bug in which duplicate sharing member records with the same external-id can be created if they are shared in parallel [#1546](https://github.com/eclipse-tractusx/bpdm/issues/1546)

## [7.3.0] - 2026-03-6

### BREAKING

- Gate: Renamed relation output fields `sourceBpnL` to `sourceBpn` and `targetBpnL` to `targetBpn` to correctly represent BPNs for both Legal Entities (BPNL) and Addresses (BPNA).
  These fields were previously unused; this corrects misleading naming. See Migration Guide for rationale and impact. [#1561](https://github.com/eclipse-tractusx/bpdm/issues/1561)
- BPDM Pool: The V6 and V7 APIs reject a geographic coordinate whose `longitude` or `latitude` is left out or `null` with status 400, instead of storing the missing value as `0.0`. This entry was added after the release. [#1966](https://github.com/eclipse-tractusx/bpdm/issues/1966)
- BPDM Pool, Gate and Orchestrator: The APIs reject request JSON that does not match the declared types with status 400, instead of converting it to a default value or ignoring it. A primitive field such as a number or boolean no longer accepts `null`, an object field no longer accepts an empty string `""`, a list no longer accepts `null` entries, and nothing may follow the JSON document. For example, the Gate business partner input rejects `"isOwnCompanyData": null`, which was accepted as `false` before. This entry was added after the release. [#1966](https://github.com/eclipse-tractusx/bpdm/issues/1966)

### Added

- BPDM: Introduced support for business partner address-to-address relations with the new `IsReplacedBy` relation type. [#1561](https://github.com/eclipse-tractusx/bpdm/issues/1561)
- BPDM Pool: Add endpoints to manage reason code metadata [1562](https://github.com/eclipse-tractusx/bpdm/issues/1562)
- BPDM: Add reason codes to business partner relations [1562](https://github.com/eclipse-tractusx/bpdm/issues/1562)
- BPDM Pool: Populating Golden Record Task Business Partner's UpdatedAt [#1564](https://github.com/eclipse-tractusx/bpdm/issues/1564)
- BPDM Pool: Relocate legal entity headquarter when a replaced by relation between a legal address and an additional address activates [#1586](https://github.com/eclipse-tractusx/bpdm/issues/1586)

### Changed

- BPDM Orchestrator: fixed finished task events with correct content size in api response [#1580](https://github.com/eclipse-tractusx/bpdm/issues/1580)
- BPDM Pool: Add validation for IsManagedBy relations to not overwrite validity periods that lie in the past [#1555](https://github.com/eclipse-tractusx/bpdm/issues/1555)
- BPDM Pool: Automatically calculate a business partner's confidence level based on the other confidence criteria [#1554](https://github.com/eclipse-tractusx/bpdm/issues/1554)

## [7.2.0] - 2025-12-01

### Added

- BPDM: Add validity on business partner relation to the golden record process for legal entity relations [#1295](https://github.com/eclipse-tractusx/bpdm/issues/1295)
- BPDM Gate: Fix synchronization of golden records sometimes skipping updates [#1519](https://github.com/eclipse-tractusx/bpdm/issues/1519)
- BPDM: The Golden Record Process now automatically calculates the number of sharing members for the confidence criteria [#1464](https://github.com/eclipse-tractusx/sig-release/issues/1464)
- BPDM Pool: Add a business partner search endpoint [[#1382]](https://github.com/eclipse-tractusx/bpdm/issues/781)

### Changed

- BPDM Pool: each legal entity can now have only one alternative headquarter
- BPDM Pool: V6 POST legal entities API can only have less than or equal to 100 identifiers.
- BPDM Pool: maintained nanoseconds timestamps accuracy while creating/updating entity [#1449](https://github.com/eclipse-tractusx/bpdm/issues/1449)
- BPDM Pool: fixed error response while creating duplicate legal address site [#1471](https://github.com/eclipse-tractusx/bpdm/issues/1471)
- BPDM: The default logging level is now INFO [#1523](https://github.com/eclipse-tractusx/bpdm/issues/1523)
- BPDM Pool: fixed response while creating legal form with unknown administrative area and stopped legal form being created [#1446](https://github.com/eclipse-tractusx/bpdm/issues/1446)

## [7.1.0] - 2025-09-30

### Added

- BPDM: Support for 'IsManagedBy' business partner relations across Gate, Orchestrator, and Pool, including golden record processing and validation for relation chains and unique manager constraints [#1364](https://github.com/eclipse-tractusx/bpdm/issues/1364).
- CICD: Code Coverage Analysis and Reporting for BPDM [#1338](https://github.com/eclipse-tractusx/bpdm/issues/1338)
- BPDM Cleaning Dummy: Configuration and scheduling support for relation cleaning dummy service with unit test coverage [#1383](https://github.com/eclipse-tractusx/bpdm/issues/1383).
- BPDM Pool: Add validation for too many identifiers when creating/updating business partners [1388](https://github.com/eclipse-tractusx/bpdm/issues/1388)
- BPDM: Add IsOwnedBy relation to the golden record process for sharing majority-owned legal hierarchies [1399](https://github.com/eclipse-tractusx/bpdm/issues/1399)

## [7.0.0] - 2025-06-16

### BREAKING

- Gate: Removed DELETE endpoint for business partner relations [#1264](https://github.com/eclipse-tractusx/bpdm/issues/1264)
- Gate: Removed POST endpoint for business partner relations [#1264](https://github.com/eclipse-tractusx/bpdm/issues/1264)
- Gate: Replace GET endpoint for business partner relations with a POST search endpoint having the same capabilties [#1264](https://github.com/eclipse-tractusx/bpdm/issues/1264)
- Gate: Replaced PUT endpoint for business partner relations with a bulk upsert variant [#1264](https://github.com/eclipse-tractusx/bpdm/issues/1264)
- Gate: Removed constraint checks when upserting business partner relations ([1288](https://github.com/eclipse-tractusx/bpdm/issues/1288))
- App: Renamed api attributes/fields with corresponding 25.06 standards for BPDM Pool, Gate and Orchestrator Services([#1304](https://github.com/eclipse-tractusx/bpdm/issues/1304))
- Gate: Changed endpoint paths to better differentiate between business partner or relation endpoints ([#1327](https://github.com/eclipse-tractusx/bpdm/issues/1327))
- Pool: Enforce dataspace participant validation for managing entity in IsManagedBy relation([#1390](https://github.com/eclipse-tractusx/bpdm/issues/1390))

### Known Knowns

- When creating a marketplace app the Portal does not support an internal technical user profile for BPDM permission group [Gate Input Consumer](docs/architecture/08_Crosscutting_Concepts.md).
Therefore, it is currently not possible to create a marketplace app that enables access to [ReadAccessGateInputForSharingMember offers](INSTALL.md#edc-installation) for external VAT services wanting to access sharing member Gates.

### Added

- BPDM Pool: Enhanced logic for legal entity on relation based on relation type IsAlternativeHeadquarterFor.([#1254](https://github.com/eclipse-tractusx/bpdm/issues/1254))
- BPDM Orchestrator: New POST api endpoint creating golden record tasks for business partner relations. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Orchestrator: New POST api endpoint to search for the state of relations golden record tasks  by task identifiers. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Orchestrator: New POST api endpoint to search for the result-state of relations golden record tasks  by task identifiers. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Orchestrator: New POST api endpoint to reserve relations golden record tasks waiting in the given step queue. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Orchestrator: New POST api endpoint to post step results for reserved relations golden record tasks in the given step queue. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Orchestrator: New GET api endpoint to retrieve event log of relations golden record tasks that have finished processing. ([#1274](https://github.com/eclipse-tractusx/bpdm/issues/1274))
- BPDM Gate: Added relation type IsAlternativeHeadquarterFor ([1286](https://github.com/eclipse-tractusx/bpdm/issues/1286))
- BPDM Pool: Added functionality to consume relation golden record tasks. ([#1279](https://github.com/eclipse-tractusx/bpdm/issues/1279))
- BPDM Gate: New GET api endpoint to retrieve sharing states for business partner relations ([1277](https://github.com/eclipse-tractusx/bpdm/issues/1277))
- BPDM Gate: Add functionality to create golden record tasks for business partner relations ([1277](https://github.com/eclipse-tractusx/bpdm/issues/1277))
- BPDM Gate: Add functionality to resolve golden record tasks for business partner relations ([1277](https://github.com/eclipse-tractusx/bpdm/issues/1277))
- BPDM Gate: Add business partner relation output endpoints to Gate API ([1277](https://github.com/eclipse-tractusx/bpdm/issues/1277))
- BPDM Gate: Add relation information to business partner outputs ([1278](https://github.com/eclipse-tractusx/bpdm/issues/1278))
- BPDM Orchestrator: Increased api version to v7 with simultaneous support for version v6([#1294](https://github.com/eclipse-tractusx/bpdm/issues/1294))
- BPDM Pool: Increased api version to v7 with simultaneous support for version v6([#1294](https://github.com/eclipse-tractusx/bpdm/issues/1294))
- BPDM Gate: Increased api version to v7 with simultaneous support for version v6([#1294](https://github.com/eclipse-tractusx/bpdm/issues/1294))
- BPDM Gate: Add sharing state type and updatedAfter query filters to sharing state GET endpoint ([#1249](https://github.com/eclipse-tractusx/sig-release/issues/1249))
- BPDM Pool: Add identifier type format and categories ([1297](https://github.com/eclipse-tractusx/bpdm/issues/1297))
- BPDM Gate: Add changelog endpoints for business partner relations ([1328](https://github.com/eclipse-tractusx/bpdm/issues/1328))

### Changed

## [6.3.0] - 2025-03-06

### Added

- BPDM Pool: Post endpoint to fetch the BPNL/S/A based on the requested identifiers.([#1052](https://github.com/eclipse-tractusx/bpdm/issues/1052))
- BPDM Gate & Orchestrator: Enhance the error handling mechanism for the orchestrator and gate components by extending the list of available error codes.([#1003](https://github.com/eclipse-tractusx/bpdm/pull/1003#pullrequestreview-2477395867))
- BPDM System Test: Tester module which performs automated end-to-end tests on an existing golden record process.([#1070](https://github.com/eclipse-tractusx/bpdm/pull/1070))
- BPDM Gate & Pool: Update linkage from AdditionalAddress to SiteMainAddress and LegalAddress to LegalAndSiteMainAddress.([#1121](https://github.com/eclipse-tractusx/bpdm/issues/1121))
- BPDM Gate: Add endpoints for managing business partner relations ([#1027](https://github.com/eclipse-tractusx/bpdm/issues/1027))
- BPDM System Test: End-to-end test CI/CD workflow setup for golden record process. ([#1155](https://github.com/eclipse-tractusx/bpdm/issues/1155))
- Apps : Enhanced dependency readiness checks with a scheduler to verify connections to required services every 30 seconds and during startup for Pool, Cleaning Service Dummy, and Gate service. ([#1161](https://github.com/eclipse-tractusx/bpdm/issues/1161))
- BPDM Gate: Add consistency check with the golden record Pool making sure that referenced BPNs are still existing ([#1130](https://github.com/eclipse-tractusx/bpdm/issues/1130))
- BPDM Gate: Add externalTimestamp to prevent old request overwrite newer request ([#986](https://github.com/eclipse-tractusx/bpdm/pull/986))

### Changed

- BPDM Gate: Fetched and updated legal name of legal entity from pool while performing partner upload process via CSV([#1141](https://github.com/eclipse-tractusx/bpdm/issues/1141))
- BPDM Orchestrator: When trying to resolve tasks for a step that have has been resolved before, the request is ignored. A HTTP OK instead of a BadRequest will be returned ([#1092](https://github.com/eclipse-tractusx/bpdm/issues/1092))
- BPDM Pool: Remove duplicate BPN request identifier mapping entries and prevent the creation of new duplicates ([#1159](https://github.com/eclipse-tractusx/bpdm/issues/1159))
- BPDM Gate: Fix the Gate not updating business partner output data when it receives already outdated output ([#1185](https://github.com/eclipse-tractusx/bpdm/issues/1185))
- BPDM Pool: Fix resolved tasks by providing business partner data based on the database state. Returned result is now consistent. ([#1158](https://github.com/eclipse-tractusx/bpdm/issues/1158))
- BPDM Pool: Fix missing legal entity (BPNL) associated to address in response while performing entity search ([#1191](https://github.com/eclipse-tractusx/bpdm/issues/1191))
- BPDM Pool: Fix not returning the most-up-to-date legal and site main address when it has been modified by an update to the site ([#1209](https://github.com/eclipse-tractusx/bpdm/issues/1209))
- BPDM Pool: Add check for correct LSA parent hierarchy when consuming golden record tasks ([#1230](https://github.com/eclipse-tractusx/bpdm/issues/1230))
- BPDM Apps: Fix Open-API specification not having scopes property in clientCredentials flow ([#1234](https://github.com/eclipse-tractusx/bpdm/issues/1234))
- BPDM Apps: Fix access rights for the Open-API documents in YAML format ([#1237](https://github.com/eclipse-tractusx/bpdm/issues/1237))

## [6.2.0] - 2024-11-28

### Added

- BPDM Pool: Post endpoint to create a site for LegalAndSiteMainAddress addressType.([#739](https://github.com/eclipse-tractusx/sig-release/issues/739))
- BPDM Orchestrator: Endpoint for checking the result state of given tasks([#1039](https://github.com/eclipse-tractusx/bpdm/pull/1039))
- BPDM Orchestrator: Endpoint for getting event log for finished tasks([#1039](https://github.com/eclipse-tractusx/bpdm/pull/1039))
- BPDM Pool: Enhanced data model for IdentifierTypes by adding three new fields/attributes: abbreviation, transliteratedName, and transliteratedAbbreviation.([#605](https://github.com/eclipse-tractusx/sig-release/issues/605))
- BPDM Pool: Add CX endpoints for searching and updating the CX membership information of legal entities.([#1069](https://github.com/eclipse-tractusx/bpdm/issues/1069))


### Changed

- BPDM Gate: Fix possible out of memory exception when handling large golden record process requests([#1034](https://github.com/eclipse-tractusx/bpdm/pull/1034))
- BPDM Pool: Fix not resolving golden record tasks on exceptions([#1033](https://github.com/eclipse-tractusx/bpdm/pull/1033))
- BPDM Gate: Fixed Gate not resending business partner data to the golden record process on error sharing state when member sends the exact same business partner again([#1035](https://github.com/eclipse-tractusx/bpdm/pull/1035))
- BPDM Orchestrator: Search task endpoint now requires the private record ID for each task. This means only the task creator is able to fetch the task state([#1039](https://github.com/eclipse-tractusx/bpdm/pull/1039))
- BPDM Orchestrator: Now aborts tasks that are outdated (that is when a Gate will send newer business partner data for the same record to the golden record process)([#1036](https://github.com/eclipse-tractusx/bpdm/pull/1036))
- BPDM Pool & Gate: Reduce standard batch size for golden record task processing ([#1032](https://github.com/eclipse-tractusx/bpdm/pull/1032))
- BPDM Orchestrator: Fix possible out-of-memory exception during the execution of large volumes of tasks ([#1029](https://github.com/eclipse-tractusx/bpdm/pull/1029))
- BPDM Cleaning Service Dummy: Add whitespaces between name parts when creating legal name from them ([#1041](https://github.com/eclipse-tractusx/bpdm/pull/1041))
- BPDM Cleaning Service Dummy: Improve duplication check to better distinguish between incoming business partners ([#1040](https://github.com/eclipse-tractusx/bpdm/pull/1040))
- Apps: Updated double precision data type for Geographic-data([#978](https://github.com/eclipse-tractusx/bpdm/issues/978))
- BPDM Gate: Improved error response by adding external id details and reduced csv columns by removing support for uncategorized fields in csv file for partner upload process([#700](https://github.com/eclipse-tractusx/sig-release/issues/700))
- BPDM Cleaning Service Dummy: Added a null check for name parts to ensure proper whitespace handling when constructing the legal name from them. ([#1059](https://github.com/eclipse-tractusx/bpdm/pull/1059))
- BPDM Gate: Enabled Tax Jurisdiction code to save it to the Output. ([#1058](https://github.com/eclipse-tractusx/bpdm/pull/1058))
- BPDM Cleaning Service Dummy: Removed assignment of uncategorized states while performing cleaning legal entity process. ([#1061](https://github.com/eclipse-tractusx/bpdm/pull/1061))
- BPDM Gate: Fixed construction logic for states and identifiers by enabling business partner type ([#1067](https://github.com/eclipse-tractusx/bpdm/pull/1067))
- BPDM Gate: Fixed logic for identifiers to retrieve only generic type on output business partner ([#1067](https://github.com/eclipse-tractusx/bpdm/pull/1067))
- BPDM Gate: Fixed construction logic for states and identifiers by enabling business partner type ([#1067](https://github.com/eclipse-tractusx/bpdm/pull/1067))
- BPDM Pool: When processing golden record tasks the Pool now ignores isCatenaXMemberData field if it is set to null. ([#1069](https://github.com/eclipse-tractusx/bpdm/issues/1069))
- BPDM Gate: Fixed gate output logic to provide states based on business partner type. ([#1097](https://github.com/eclipse-tractusx/bpdm/pull/1097))
- BPDM Cleaning Service Dummy: Removed assignment of uncategorized identifier while performing cleaning task process. ([#1098](https://github.com/eclipse-tractusx/bpdm/pull/1098))
- BPDM Pool: Fix error querying legal forms when non-gleif legacy legal forms are present in the database ([#1107](https://github.com/eclipse-tractusx/bpdm/issues/1107))
- BPDM: Fix denial of service attack vulnerability CVE-2024-47535 ([#1112](https://github.com/eclipse-tractusx/bpdm/issues/1112))
- BPDM Gate: Fix error on writing golden record task result missing legal name into output stage. Result is now correctly written. ([#1115](https://github.com/eclipse-tractusx/bpdm/issues/1115))

## [6.1.0] - [2024-07-15]

### Added

- BPDM Gate: Post endpoint to upload business partner input data using csv file.([#700](https://github.com/eclipse-tractusx/sig-release/issues/700))
- BPDM Gate: GET endpoint to download the csv file template for business partner upload. ([#700](https://github.com/eclipse-tractusx/sig-release/issues/700))
- Apps: Tax Jurisdiction Code to the physical address of a business partner ([#955](https://github.com/eclipse-tractusx/bpdm/issues/955))
- BPDM Orchestrator: Tasks will now be persisted ([#722](https://github.com/eclipse-tractusx/sig-release/issues/722))
- BPDM Orchestrator: Tasks now come with a gate record identifier. This makes it possible for cleaning services to match tasks for the same Gate record ([#711](https://github.com/eclipse-tractusx/sig-release/issues/711)) 

### Changed:

- BPDM Gate: Fix sending business partner data to the golden record service even when they have no changes ([#988](https://github.com/eclipse-tractusx/bpdm/pull/988))
- BPDM Gate: Fix sharing states sometimes taking the wrong task id from the orchestrator ([#989](https://github.com/eclipse-tractusx/bpdm/pull/989))


## [6.0.2] - [2024-07-03]

### Changed

- BPDM Gate: Now sends alternative addresses which are NULL correctly to the Orchestrator ([#801](https://github.com/eclipse-tractusx/portal-backend/issues/801))
- BPDM Pool: Changed Checksum generation algorithm: Now checksum includes the BPN with prefix ([#699](https://github.com/eclipse-tractusx/sig-release/issues/699))


## [6.0.1] - [2024-05-27]

### Removed

- BPDM Gate: Remove unused business partner type filter in query parameters from sharing state endpoint (Does not affect behaviour of API)
- Apps: Add no-auth profile to all BPDM applications. This introduced a shortcut to run an application without any authentication configuration for its API and clients

### Changed

- BPDM Gate: Now correctly sending NULL values for alternative addresses to the golden record process
- BPDM Pool: Name search for business partners now case-insensitive and delivers results on partial matches
- BPDM Pool: Now validate and reject data in golden record tasks only if it is needed for processing (Unchanged business partners are now ignored)

## [6.0.0] - [2024-05-15]

### Removed

- BPDM Bridge (The Cleaning Dummy Service and Orchestrator are the successor applications to simulate a dummy golden record process)
- BPDM Gate: Removed all Legal Entity, Site and Address endpoints (The generic business partner endpoint is their successor)
- BPDM Gate: Removed legal entity classifications form business partner
- BPDM Gate: Removed business partner type from API models and filters
- BPDM Gate: Removed BPN from the sharing state (BPNs can be viewed in the output data of the business partner)
- APIs: Removed the static prefixes 'api/catena' from all API endpoint paths
- BPDM Pool: Removed the flags for `is legal address` and `is site main address` from the logistic address (since it is now expressed by the address type)

### Added

- BPDM Gate: Configuration to prevent the uploaded business partner input data to immediately enter the golden record process. 
In this configuration the business partner data needs to be sent to the golden record process manually over the new state/ready API endpoint.
Default configuration remains automatically sharing.
- BPDM Gate: Limited multi-tenancy support. Business partners are now separated by owner-BPNL.
The owner is determined from the 'bpn' claim in the token.
This means users of a Gate can only see and edit their own business partner data.
- BPDM Pool: New API endpoints to query business partner data which belongs to Catena-X members only
- APIs: Added a major version number to all API endpoint paths indicating the current version of the BPDM APIs.
In the future we will use version numbers in the URL to differentiate between all currently supported major versions of the API
- BPDM Gate Client: Now supports the stats endpoints of the BPDM API

### Changed

- Confidence Criteria: Corrected field name for number of sharing members (formerly number of business partners)
- BPDM Cleaning Service Dummy: Now determines business partner data to be Catena-X member data if it is claimed to be owned
- BPDM Cleaning Service Dummy: Fix ignoring BPNs coming from the sharing member
- BPDM Gate: Fix not correctly updating confidence values it receives from the golden record process
- BPDM Gate: Fix not correctly updating business partner output data from golden record updates in the Pool.
- JAVA version to 21
- BPDM API Permissions: Overhaul of the permissions needed to access the BPDM API endpoints.
Permissions are now more fine-granular and differentiate more clearly between read or write.
For more details consult the Arc42, API documentation and properties files of the respective applications.
- BPDM App Configuration: Now all applications are secured (authenticated and authorized) by default.
You can still deactivate security in the BPDM apps for testing or development purposes though.
- BPDM Pool: Fix Pool trying to update golden records which the golden record process indicated to have no changes
- BPDM Orchestrator: The business partner data for golden record process tasks has been completely overhauled.
Now business partner data is clearly divided into `uncategorized`, `legal entity`, `site` and `additonal address` data.
This model is less verbose and contains less duplicate data.
Additionally, both Pool and Gate can write and read from it making it unnecessary for a cleaning service to provide the data in two different models.



## [5.0.0] - [2024-02-10]

## Added

- Golden Record Process Use Case: Update sharing member business partner from update in golden record
- BPDM Gate: Stats endpoints
- BPDM Gate: Additional possible roles to business partner
- BPDM Cleaning Service Dummy: Duplicate check based on business partner name
- Confidence criteria for all data models

### Changed

- Increase Spring Boot version to 3.1.8
- Changed generic business partner model to include LSA typed properties
- Addresses can now be legal and site main addresses at the same time
- BPDM Gate: Refuse request if token is not issued for owner BPNL

### Deleted

- BPDM Pool: Opensearch component

## [4.1.0] - 2023-11-03

### Added

- Golden record sharing process with dummy cleaning (see points below for details)
- BPDM Orchestrator: New BPDM application managing golden record tasks
- BPDM Cleaning Service Dummy: New BPDM application creating dummy cleaning results from golden record tasks
- BPDM Gate: Endpoints for sharing generic business partner input
- BPDM Gate: Endpoints for querying generic business partner output
- BPDM Gate: Service logic for creating golden record tasks from business partner input and writing result in output
- BPDM Pool: Service Logic for creating golden records from tasks
- BPDM Pool: Service logic for assigning BPNs to golden record tasks
- BPDM Pool: Search for name on address and legal entity level
- Swagger: Bearer token authorization flow
- Workflows: latest-alpha tag for Docker images
- Docker: Healthcheck for images

### Changed

- Apps: Increase Spring Boot version to 3.1.5
- BPDM Gate: New business partner type 'GENERIC' for changelog
- BPDM Gate: New business partner type 'GENERIC' for sharing state
- Workflows: Trivy now targets the latest alpha Docker image instead of the latest release version
- Apps: Increase projectreactor.netty version to fix Trivy vulnerability 


## [4.0.1] - 2023-08-28

### Changed

- BPDM Pool API: Adjust API text descriptions to BPDM Standard
- BPDM Gate API: Adjust API text descriptions to BPDM Standard

### Added

- BPDM Apps: Add legal files to packaged Jar files: LICENSE, NOTICE and DEPENDENCIES
- BPDM Bridge Dummy: Add missing tests for updating business partners

### Fixed

- BPDM Pool: Fix duplicate identifier validation on creating new legal entities

## [4.0.0] - 2023-08-15

### Note

This version introduces breaking changes. Migration files will DELETE existing data in order to perform migration.
Please create a back-up of your business partner data before updating.

### Changed

- BPDM Pool API: Adapt new data model for easier and more intuitive usage, independent of SaaS data model.
- BPDM Gate API: Adapt new data model for easier and more intuitive usage, independent of SaaS data model.
- BPDM: Update dependencies to mitigate vulnerabilities in old versions.

### Added

- BPDM bridge dummy: As new application module.
- BPDM: Umbrella Chart with BPDM Bridge Dummy.

### Fixed
  - BPDM: Deprecated endpoints for retrieving business partners in legacy format.
  - Endpoint for retrieving changelog entries has now improved filtering (breaking API change)

## [3.2.2] - 2023-05-12

### Changed

- Move license "header" of ingress under metadata
- Increase chart versions and adapt changelogs on each chart folder
  * [bpdm-gate](https://github.com/eclipse-tractusx/bpdm/commit/3139a201e78345f2233a24da6ed9cb444ac12f4b#diff-9d1af39984002e7b571d7b1ab9cd19064d00128c3506bf773c718277099e150a)
  * [bpdm-pool](https://github.com/eclipse-tractusx/bpdm/commit/3139a201e78345f2233a24da6ed9cb444ac12f4b#diff-cf14cb4bb6951fd450b91b159c9bb90afc282ea13493c0e5bd317ab011537909)

- Increase version release to 3.2.2

## [3.2.1] - 2023-04-20

### Changed

- Changed increase to spring boot starter version 3.0.5
- Override spring expression transitive dependency to versiomn to 6.0.8
- Increase version release to 3.2.1

## [3.2.0] - 2023-03-17

### Added

- BPDM Pool API: client library for accessing BPDM Pool API application
- BPDM Gate API: client library for accessing a BPDM Gate API application

### Fixed

- BPDM Gate: internal server error when invoking the POST business-partners/type-match endpoint
- BPDM Gate: output endpoints could miss returning any information for Business Partners in some cases
- BPDM: security issue CVE-2022-1471
- BPDM: applications returning 403 status code on internal errors

## [3.1.0] - 2023-03-08

### Changed

- BPDM Gate: Endpoints returning input versions of legal entity, site and address now provide processStartedAt timestamp.
- BPDM Gate: Endpoints for output versions of legal entity, site and address now return error infos and pending entries

### Fixed

- BPDM Gate: For a business partner with a child relation, this relation could be returned as parent relation erroneously. 
- BPDM Gate: When a business partner with a child relation was updated, this relation was erroneously deleted, rendering the previous child invalid.

## [3.0.3] - 2023-02-23

### Security

- BPDM Pool: Update dependencies to mitigate vulnerabilities in old versions

### Changed

- Replaced manual JSON deserializer implementations for various DTOs by generic DataClassUnwrappedJsonDeserializer.

## [3.0.2] - 2023-02-15

### Changed

- BPDM Pool: SaaS Sharing Service Importer now also adds missing import entries (SaaS-ID to BPN) when encountering Business Partners that already have BPNs in
  the SaaS storage (possible due to legacy imports done before)
- BPDM Pool: Business Partner searches have now limited pagination length. Limit is adjustable in configuration.

### Fixed

- BPDM Gate: Now possible to startup without supplying any environment variables or property overwrites
- BPDM Pool: Now possible to deep paginate over business partners (>10000 entries)
- Fixed various vulnerabilities by upgrading affected libraries

## [3.0.1] - 2023-01-24

### Security

- Fixed various vulnerabilities by upgrading affected libraries

## [3.0.0] - 2022-11-30

### Added

- New endpoint to search for addresses in pool
- New endpoint to get valid/mandatory identifiers per country

### Changed

- Importer in pool now supports Legal Entities, Sites and Addresses
- Update helm charts to align with best practices
- Update logic for fetching data from SaaS provider via gate

## [2.0.2] - 2022-11-17

### Added

- New component "gate" for the integration into the Golden Record process
- Endpoint for creating and retrieving legal entities via gate
- Endpoint for type matching via gate

## [2.0.1] - 2022-10-20

### Fixed

- Fixed issue in legal entity import for missing "thoroughfare" values
- Fix issue when elliptic curve signing key is configured in keycloak

### Security

- Update dependencies with CVEs

## [2.0.0] - 2022-09-21

### Added

- Added the possibility to get BusinessPartner-Legal Entities, BusinessPartner-Sites and BusinessPartner-Addresses as additional information
- Added OpenSearch functionality to search Business Partners by different parameters
- Added reference integration for one SaaS controller
- Helm Charts available via Helm repository
- Swagger UI now integrated with Portal authentication
- BPDM data model

### Deprecated

- Endpoints for retrieving business partners in legacy format
