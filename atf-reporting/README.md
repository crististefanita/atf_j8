# Reporting adapter

ATF maps neutral events into the published Reporting API. It supplies full comparisons, measured evidence and original failures; the shared library owns Extent and every asset. Each retained file is named `extent-report.html` so the audit artifact is recognisable without inspecting a generic index file.

`ReportRun.REPORT_FILE_NAME` is the consumer source of truth for the filename;
`atf.yaml` records the same value as the reviewable external contract. A change
must update both the adapter proof and the artifact guidance.

```mermaid
flowchart LR
    Events["Neutral events"] --> Adapter["ATF adapter"]
    Adapter --> Library["Published Reporting"]
    Library --> HTML["Standalone Extent"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently. The local contract follows the established Reporting publication shape: setup (`GIVEN`), mechanics (`WHEN`), a comparison checkpoint (`THEN`) and a terminal result (`RESULT`).

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/reporting/ReportRun.java) | Maps comparisons and checkpoint actions into the published renderer |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

The local Maven group is com.atf; the shared renderer coordinate is atf.api:atf-reporting. Similar artifact names do not imply copied code. Actions record completion; validators decide business acceptance. The component tests inspect the original HTML and reject missing labels, altered expected/actual evidence or a generic report filename.
