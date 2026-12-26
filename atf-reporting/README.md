# Reporting adapter

The Reporting adapter maps actions, comparisons and original failures into the published Extent renderer.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Events["Neutral events"] -->|feed| Adapter["ATF adapter"]
    Adapter -->|calls| Library["Published Reporting"]
    Library -->|renders| HTML["Standalone Extent"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Arrows turn neutral observations into an original Extent artifact.
- The adapter owns event mapping; the selected library owns HTML, assets and interaction.
- Component controls qualify audit structure. Responsive readability requires a separate rendered review.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/reporting/ReportRun.java); [Verification](src/test/java/com/atf/reporting/ReportAdapterTest.java).

</details>


<a id="reporting-to-shop"></a>

## Ownership

The [published Reporting package](../lib/README.md) identifies the adopted library. The [consumer verification](../lib/reporting-verification.json) records what its Maven selection loaded.

Shop owns the [purchase flow](../atf-shop/README.md#shop-execution-receipt). Results explains how to [verify the receipt for the requested Shop execution](../docs/testing/Results.md#match-original-shop-run), including the JAR observed in that run.

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/reporting/ReportRun.java) | Maps comparisons and checkpoint actions into the published renderer |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

- `ReportRun.REPORT_FILE_NAME` owns the `extent-report.html` name. `config/atf.yaml` exposes the same value for review.
- Update adapter proof and the artifact guidance together when the report contract changes.

## Verification


For Extent report publication, the [lifecycle measurements](../docs/testing/Performance.md#qualification-limits) explain how to read report close time.
The [selection evidence rule](../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) owns the limit for the full selection.

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

The local Maven group is com.atf; the shared renderer coordinate is atf.api:atf-reporting. Similar artifact names do not imply copied code.

Actions record completion; validators decide business acceptance. The component tests inspect the original HTML and reject missing labels, altered expected/actual evidence or a generic report filename.
