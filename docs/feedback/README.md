# Active feedback

Only pending work, ordered P1, P2, P3. The owner and observable closure criterion determine when the row is removed.

Stable contracts belong in [governance](../governance/Governance.md). Use the [test-change register](../governance/ATF_Test_Changes_Baseline.md) for protected test changes.

Route reusable checks through the [library contract](../governance/ATF_Governance_Library.md). The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) records producer-qualified replacements.

| ID | Priority | Owner | ToDo and closure criterion |
|---|---|---|---|
| F-081 | P2 | [Governance](../governance/Governance.md) | Retain native refusal and repair evidence for the testing matrix and profile checks. [Review scope](Testing_Selection_Review.md) |
| F-082 | P2 | [Governance](../governance/Governance.md) | Retain the native refusal and repair for the shared RAG selector profile. [Review scope](Testing_Selection_Review.md#rag-selection-scope) |
| F-083 | P2 | [Governance](../governance/Governance.md) | Move the [current strategy](../testing/README.md) to `docs/testing/ATF_TestingStrategy.md` in EN and RO. Keep the existing README routes and anchors as pointers. The JUnit documentation check must accept both editions and reject a missing guide, a stale anchor or a test level without its verification owner and evidence |
| F-091 | P2 | [Governance](../governance/Governance.md) | Confirm the first hosted qualification and review from its producing run. Replay the originals and refuse an archive from another run. [Receipt review](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Reporting](../../atf-reporting/README.md) | Match the original Extent reports to their execution evidence. Verify Selenium's selection-wide `reportCloseMillis` against the [publication ceiling](../testing/Performance.md#qualification-limits). Route renderer defects to the library owner |

<a id="shop-order-id-type"></a>
<a id="shop-parity-review"></a>

[Shop parity and closure evidence](Atlas_J8_Parity_Review.md#shop-closure-evidence)

## Active scopes

- [Review the live README routes](Readme_Evidence_Routes.md)

- [F-093 Governance repair](Governance_Repair.md)
- [F-094 Windows Chrome lifecycle](Windows_Chrome_Lifecycle.md)
