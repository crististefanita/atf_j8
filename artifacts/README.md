# Extent report catalog

Only accepted original Extent HTML and reading guides are published here. [Releases](releases/README.md) retains one accepted cohort, with one original report per engine for the entire existing six-method selection.

```mermaid
flowchart LR
    Native["Native execution"] --> Review["Audit and render review"]
    Review --> HTML["One original HTML per engine"]
    Review --> Proof["Auxiliary proof outside project"]
    HTML --> Catalog["Dated cohort · engine"]
```

<details>
<summary><strong>Legend — reading and proof</strong></summary>

- Published HTML keeps the original steps, comparisons and embedded screenshots.
- JSON, XML, viewport captures and EN/RO or governance receipts stay in an explicit external evidence directory.
- Reading a passed report does not establish a fresh execution of later source changes.

</details>

| Location | Content | Lifecycle |
|---|---|---|
| releases/YYYYMMDD-HHMMSS/engine/extent-report.html | One original report for the complete engine selection | One accepted final cohort |
| target/atf-reports | Local raw reports and audit files | Ignored build output; never automatic acceptance |
| External evidence directory | Original audit, native XML, measurements, manifests and review receipts | Preserve before cleanup; outside this catalog |

The public directory contains exactly two HTML reports and three navigation README files. The cohort name uses YYYYMMDD-HHMMSS only, without a suffix. Older reports and all auxiliary proof remain external.

The directory is portable: no machine path is required to browse retained HTML. External evidence paths are supplied explicitly to the [governance CLI](../docs/RAG.md).

<details>
<summary><strong>References — retention and verification</strong></summary>

[Catalog rules](../atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java); [verification strategy](../docs/testing/README.md); [review process](../docs/RAG.md).

</details>
