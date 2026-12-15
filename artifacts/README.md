# Extent report catalog

Published artifacts include accepted Extent originals, reading guides and the Reporting library adoption receipt.

[Accepted reports](reports/README.md) retains one accepted cohort, with one original report per engine for the entire existing six-method selection.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Native["Native execution"] -->|feeds| Review["Audit and render review"]
    Review -->|retains| HTML["HTML per engine"]
    Review -->|stores| Proof["External proof"]
    HTML -->|indexes| Catalog["Accepted report · engine"]
```

<details>
<summary><strong>Legend — reading and proof</strong></summary>

- Published HTML keeps the original steps, comparisons and embedded screenshots.
- JSON, XML, viewport captures and EN/RO or governance receipts stay in an explicit external evidence directory.
- Reading a passed report does not establish a fresh execution of later source changes.

</details>

| Location | Content | Lifecycle |
|---|---|---|
| reports/engine/extent-report.html | One original report for the complete engine selection | One accepted final cohort |
| `artifacts/runs/` | Local reports and audit files | Ignored generated output |
| `artifacts/runs/quality-*/` | [Java code quality evidence](../docs/governance/Code_Quality.md) | One original bundle per run |
| [`reporting-j34/`](reporting-j34/README.md) | Verification of the adopted Reporting package | Bound to the library provenance |
| `artifacts/test-results/governance/<run-id>` in the external workspace | Original Surefire XML and text results | One directory per run; preserve the tested revision and selection |
| External evidence directory | Original audit, native XML, measurements, manifests and review receipts | Preserve before cleanup; outside this catalog |

The public catalog retains one original HTML per engine. The date and revision are recorded with the [results](reports/README.md).

The directory is portable: no machine path is required to browse retained HTML. External evidence paths are supplied explicitly to the [governance CLI](../docs/RAG.md).

<details>
<summary><strong>References — retention and verification</strong></summary>

[Catalog rules](../atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java); [verification strategy](../docs/testing/README.md); [review process](../docs/RAG.md).

</details>

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).
