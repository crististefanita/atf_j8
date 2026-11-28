# Reporting adapter

J8 maps neutral events into the published Reporting API. It supplies full comparisons, measured evidence and original failures; the shared library owns Extent and every asset.

```mermaid
flowchart LR
    Events["Neutral events"] --> Adapter["J8 adapter"]
    Adapter --> Library["Published Reporting"]
    Library --> HTML["Standalone Extent"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/atf/j8/reporting/ReportRun.java) | Maintained public contract or owned gate |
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

The local Maven group is atf.j8; the shared renderer coordinate is atf.api:atf-reporting. Similar artifact names do not imply copied code. Actions record completion; validators decide business acceptance.
