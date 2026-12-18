# Active feedback

Only pending work, ordered P1, P2, P3. The owner and observable closure criterion determine when the row is removed.

Stable contracts belong in [governance](../governance/Governance.md). Use the [test-change register](../governance/ATF_Test_Changes_Baseline.md) for protected test changes.

Route reusable checks through the [library contract](../governance/ATF_Governance_Library.md). The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) records producer-qualified replacements.

| ID | Priority | Owner | ToDo and closure criterion |
|---|---|---|---|
| F-081 | P2 | [Governance](../governance/Governance.md) | Retain native refusal and repair evidence for the testing matrix and profile checks. [Review scope](Testing_Selection_Review.md) |
| F-082 | P2 | [Governance](../governance/Governance.md) | Retain the native refusal and repair for the shared RAG selector profile. [Review scope](Testing_Selection_Review.md#rag-selection-scope) |
| F-091 | P2 | [Governance](../governance/Governance.md) | Retain newly qualified J8 receipts in the originating Actions run. Record the source run and keep the original reports under their receipt digest. [Receipt review](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-092 | P2 | [Shop](../../atf-shop/README.md) | Read the product name independently from the ECO badge in the detail heading. The Wood Saw card and API return the exact name, while the detail heading adds ECO on a separate line. A component probe should accept the same name with its badge and reject a different name. Preserve the selected route and API identity checks. [Catalog stage](../../atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java) |
| F-069 | P3 | [Reporting](../../atf-reporting/README.md) | Match the original Extent reports to their saved execution evidence. Verify that Selenium report closure stays within 60 seconds. Route renderer defects to the library owner |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Add a path-specific diagnostic for malformed UTF-8. A mixed-corpus check must preserve valid citations and reject malformed sources selected explicitly |

<details>
<summary><strong>Closure evidence for test ownership and changes</strong></summary>

- **F-078.** The six cases passed on each engine. Verification bound each native XML to its own report and rejected XML from a different run on the same source. [Original evidence](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)

</details>

<a id="shop-order-id-type"></a>

F-090 closed. The contract accepts a nonblank JSON string order ID and rejects numeric and Boolean values. [Shared fixture](../../atf-governance/contracts/shop/shop-acceptance.json)
