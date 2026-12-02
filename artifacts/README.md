# Extent report catalog

Only accepted original Extent HTML and reading guides are published here. [Releases](releases/README.md) groups the existing six scenarios by engine and publishes one accepted final cohort.

```mermaid
flowchart LR
    Native["Native execution"] --> Review["Audit and render review"]
    Review --> HTML["Accepted Extent originals"]
    Review --> Proof["Auxiliary proof outside project"]
    HTML --> Catalog["Dated cohort · engine · scenario"]
```

<details>
<summary>Legend — reading and proof</summary>

- Published HTML keeps the original steps, comparisons and embedded screenshots.
- JSON, XML, viewport captures and EN/RO or governance receipts stay in an explicit external evidence directory.
- Reading a passed report does not establish a fresh execution of later source changes.

</details>

<details>
<summary>References — retention and verification</summary>

[Catalog rules](../atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java); [verification strategy](../docs/testing/README.md); [review process](../docs/RAG.md).

</details>

| Location | Content | Lifecycle |
|---|---|---|
| releases/YYYYMMDD-HHMMSS/engine/extent-report.html | Original application report | One accepted final cohort |
| target/atf-reports | Local raw reports and audit files | Ignored build output; never automatic acceptance |
| External evidence directory | Original audit, native XML, manifests and review receipts | Preserve before cleanup; not part of this catalog |

The directory is portable: no machine path is required to browse retained HTML. External evidence paths are supplied explicitly to the [governance CLI](../docs/RAG.md).

Each engine has one original report for its complete existing selection. Its navigation retains the named scenarios and independent outcomes. The date-time folder has no topic or final suffix; auxiliary proof and older reports remain external.
