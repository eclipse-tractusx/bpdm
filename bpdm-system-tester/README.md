# System Tester

This application performs automated end-to-end tests on an existing golden record process.
For this it needs access to a BPDM Gate application in order to share business partner data and compare the resulting golden records with the expected result.

In order to use this application you first need to [install the BPDM applications](../INSTALL.md).
For a local execution you can follow the following steps:

1. Create a JAR file of the bpdm system tester (Execute from project root)
```bash
mvn -B -U clean package -pl bpdm-system-tester -am -DskipTests
```
2. Install and run the BPDM applications, make sure to use the `system-tester` configuration wherever available.
   That includes the [further Gates](../INSTALL.md#further-gates-for-further-sharing-members) of the second and
   third sharing member: a run with no configuration acts for all three, so a stack running only the first Gate
   fails the scenarios that need the others rather than skipping them.
3. Run the JAR file so the tests will be executed:
```bash
java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

To act for fewer sharing members, clear the base-url of the Gates to leave out — that is what marks a member as
absent, and its scenarios are then reported as skipped:
```bash
BPDM_CLIENT_GATE_3_INPUT_BASE_URL= java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

## Running against a deployed environment

Two profiles are checked in: `int` targets the BPDM deployment on the Catena-X association INT environment
(`business-partners.test.tractus-x.com`), `snapshot` the bpdm-snapshot deployment that runs the development
state of `main` (`business-partners-snapshot.test.tractus-x.com`). Both consist of a core and the Gates of three
test sharing members, sit behind the same Central-IDP realm and take the same variables — swap the profile name
in the commands below.

The tester talks to four clients: Pool, Orchestrator, and one Gate client per side of the Gate API —
`bpdm.client.gate-input` shares input data and drives the sharing process, `bpdm.client.gate-output` reads the
golden record output. The output client defaults to the input client in every setting, so how many credentials
you need depends on the Gate.

A few scenarios need *further* sharing members, each sharing through a Gate of its own. Two of them show what
members see of a golden record they share — the other's master data changes, and the sharing member count
rising. A third is what makes the confidence level itself move, since the count only counts towards that level
from three members on. Each further member takes a pair of clients, `bpdm.client.gate-2-input` /
`gate-2-output` and `bpdm.client.gate-3-input` / `gate-3-output`, configured through the `BPDM_INT_GATE_2_*`
and `BPDM_INT_GATE_3_*` variables below. Naming a Gate is what marks a run as having that member.

Leave them unset and the run acts for a single sharing member: the scenarios tagged `@TwoSharingMembers` and
`@ThreeSharingMembers` are then reported as skipped instead of failing, and the run's exit code stays
unaffected. They are also excluded from the `@Smoke` subset, since each drives two or three golden record round
trips.

**A user per Gate role.** The Gates of both profiles belong to sharing members, whose technical users the
Portal manages and grants one role each, so no single credential covers the whole Gate API. Name the member's
two Gate users; Pool and Orchestrator take `BPDM_INT_CLIENT_*`, an operator user, because the tester reads Pool
metadata and golden records and acts as the cleaning service against the Orchestrator, which no sharing member
user may do:

```bash
SPRING_PROFILES_ACTIVE=int \
BPDM_INT_CLIENT_ID=<operator id> BPDM_INT_CLIENT_SECRET=<operator secret> \
BPDM_INT_GATE_INPUT_CLIENT_ID=<input manager id> BPDM_INT_GATE_INPUT_CLIENT_SECRET=<input manager secret> \
BPDM_INT_GATE_OUTPUT_CLIENT_ID=<output consumer id> BPDM_INT_GATE_OUTPUT_CLIENT_SECRET=<output consumer secret> \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

The first member's Gate is checked in; `BPDM_CLIENT_GATE_INPUT_BASE_URL` points the run at another one, and the
output client follows it. Both Gate users have to belong to the same company — the tester compares the BPNL in
the two tokens before the first scenario and refuses to run on a mismatch, because the Gate would otherwise
answer every output read with an empty page.

**A second sharing member.** Add the Gate and the two users of another sharing member to also run the scenarios
that need two of them. The tester checks before the first scenario that the second member's BPNL differs from
the first's, since two members from one company would neither be told apart by their Gates nor counted as two:

```bash
SPRING_PROFILES_ACTIVE=int \
BPDM_INT_CLIENT_ID=<operator id> BPDM_INT_CLIENT_SECRET=<operator secret> \
BPDM_INT_GATE_2_INPUT_CLIENT_ID=<input manager id> BPDM_INT_GATE_2_INPUT_CLIENT_SECRET=<input manager secret> \
BPDM_INT_GATE_2_OUTPUT_CLIENT_ID=<output consumer id> BPDM_INT_GATE_2_OUTPUT_CLIENT_SECRET=<output consumer secret> \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

The second and third members' Gates are checked in, so only their users are needed; `BPDM_INT_GATE_2_BASE_URL`
overrides the Gate, and blanking it (`BPDM_INT_GATE_2_BASE_URL=`) takes the member out of the run. A third
member follows the same shape, with the four `BPDM_INT_GATE_3_*_CLIENT_*` variables; every member has to act for
a company of its own.

Locally no such variables are needed: the further Gates of a local installation are checked in as the default
configuration. See [INSTALL.md](../INSTALL.md#further-gates-for-further-sharing-members) for how to run them.

**Over the EDC.** A sharing member does not hold credentials for its Gate at all — it reaches it through a data
offer its own connector negotiates with the operator's. The `int-edc` profile is layered on top of `int` and
puts all three Gates on that route:

```bash
SPRING_PROFILES_ACTIVE=int,int-edc \
BPDM_INT_CLIENT_ID=<operator id> BPDM_INT_CLIENT_SECRET=<operator secret> \
BPDM_INT_EDC_API_KEY=<first member's management key> \
BPDM_INT_EDC_2_API_KEY=<second member's management key> \
BPDM_INT_EDC_3_API_KEY=<third member's management key> \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

The three management API keys are the only values the profile leaves open. Everything else — the connector
addresses, the provider's DID and each member's BPNL — defaults to the INT deployment as it stands, and the
Gate base URLs come from the `int` profile, so no `BPDM_INT_GATE_*` variables are needed: an EDC run acts for
all three members by default. `BPDM_INT_CLIENT_*` is still required, because the Orchestrator and the
Pool stay on the direct route.

The Orchestrator is operator-internal, no offer exposes it, and the suite drives it as the cleaning service in
nearly every scenario. The Pool is a deliberate limitation: the only Pool offer the dataspace standardises is
`ReadAccessPoolForDataSpaceParticipant`, whose technical user holds the Pool's `participant` role — member
scoped reads under `/v7/members/**` and metadata. Every Pool read the suite makes to verify a golden record
needs `read_partner`, which that role does not grant, so the Pool is treated like the Orchestrator rather than
given an offer no real sharing member would have. Its `@EdcAccess` scenario reports as skipped.

Each member negotiates through a connector carrying its own identity, since the Gate offers are scoped to the
consumer's BPNL.

Layered on `snapshot` instead of `int`, the profile reaches the snapshot Gates. Their provider connector has the
same identity as the release one and only a host of its own, so point the run at it:

```bash
SPRING_PROFILES_ACTIVE=snapshot,int-edc \
BPDM_INT_EDC_PROVIDER_DATASPACE_API=https://bpdm-snapshot-edc.test.tractus-x.com/api/v1/dsp/2025-1 \
BPDM_INT_CLIENT_ID=... BPDM_INT_CLIENT_SECRET=... \
BPDM_INT_EDC_API_KEY=... BPDM_INT_EDC_2_API_KEY=... BPDM_INT_EDC_3_API_KEY=... \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```

The negotiations happen once while the Spring context starts, one per data offer, and a failed one is recorded
rather than thrown: the run reports every offer it could not reach instead of dying on the first. A client
whose negotiation failed fails on its first call, naming that failure as the cause.

To check an EDC setup without a full round trip, run the `@EdcAccess` scenarios. They read one page per offer
and write nothing, so they can be repeated while offers are still being set up, and each reports on one offer:

```bash
SPRING_PROFILES_ACTIVE=int,int-edc BPDM_INT_EDC_API_KEY=... BPDM_INT_EDC_2_API_KEY=... BPDM_INT_EDC_3_API_KEY=... \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar --tags @EdcAccess
```

A run reuses the agreements earlier runs left on the member connectors, so it can keep calling with the data
address an asset had when its transfer started. After changing an asset on the provider, set
`BPDM_INT_EDC_REUSE_AGREEMENTS=false` for one run: it negotiates every offer anew and uses those agreements
throughout, and later runs reuse them, being the newest. The startup log states for each offer whether its
access was negotiated or reused. A replaced offer still has to be removed from the provider, because the run
takes the first offer the catalog returns.

Any single client can be put back on the direct route from anywhere, for example
`BPDM_CLIENT_POOL_EDC_ENABLED=false`, which is what lets an EDC run be compared against a direct one. Do not
set `security-enabled` for an EDC client: a client on the EDC route derives it as false, because the data plane
holds the credentials it calls the API with.

The offers have to exist on the provider before a run, for every BPNL involved.
See [EDC Provider Setup.postman_collection.json](../docs/admin/EDC%20Provider%20Setup.postman_collection.json)
and [setting up the EDC](../docs/maintainer/environments.md#setting-up-the-edc).
`bpdm-system-tester/src/main/resources/application-int-edc.yml` names the connector and offer of every client.

Note that the profile has to come from the environment — `--spring.profiles.active` is forwarded to the
Cucumber CLI, not to Spring, and aborts the run. The full release procedure is in the
[end-to-end testing guide](../docs/maintainer/e2e-testing.md), including
[running through a sharing member's Gate](../docs/maintainer/e2e-testing.md#testing-through-a-sharing-members-gate).

Add the Cucumber JSON report to any of the commands above whose result is to be documented — a release's
end-to-end run is reported into Jira from that file, and a run without it leaves nothing to upload:
```bash
java -jar bpdm-system-tester/target/bpdm-system-tester.jar --plugin json:target/cucumber-report.json
```

The plugin is off by default, because the CI helm-test pod runs on a read-only filesystem and cannot write it,
so a run against a deployed environment has to ask for it. The upload is described in
[upload the test execution](../docs/maintainer/e2e-testing.md#3-upload-the-test-execution).

To run only the fast round-trip smoke scenarios, filter by tag:
```bash
java -jar bpdm-system-tester/target/bpdm-system-tester.jar --tags @Smoke
```

The tester checks on the golden record process every 10 seconds and gives a golden record 35 seconds to settle its
confidence criteria after its sharing state reports Success. Against an environment whose services poll faster, lower
these too — CI runs the whole suite on every pull request this way, with Gate and Pool polling every second:
```bash
BPDM_POLLING_INTERVAL=1s BPDM_POLLING_OUTPUTSYNCINTERVAL=1s BPDM_POLLING_CONFIDENCESETTLEDELAY=5s \
  java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```
One scenario shares a business partner in a country the Pool does not support and expects the golden record process
to reject it. It uses `ZZ`, which the seeded country catalogue does not list. An environment whose operator added
`ZZ` to its catalogue names another unsupported code instead:
```bash
BPDM_TEST_DATA_UNSUPPORTED_COUNTRY=QZ java -jar bpdm-system-tester/target/bpdm-system-tester.jar
```
