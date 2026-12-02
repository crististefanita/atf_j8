# Governance

This module owns all cross-project governance helpers, policy data and annotated governance tests. Component behavior stays with the component it verifies.

```mermaid
flowchart LR
    Source["Code and documentation"] --> Rules["Owned governance rules"]
    Context["RAG citations"] --> Rules
    Proof["External execution proof"] --> Rules
    Rules --> Finding["Finding · owner · repair hint"]
    Finding --> Decision["Verified repair and review"]
```

<details>
<summary>Legend — responsibility and limits</summary>

- All policy decisions and their negative controls share one governance owner.
- Retrieval supplies cited data; runtime modules do not import governance.
- A passing structural check cannot certify semantic completeness or replace an actual browser review.

</details>

<details>
<summary>References — rules and process</summary>

[Boundaries](src/main/java/com/atf/governance/BoundaryRules.java); [ownership probes](src/test/java/com/atf/governance/OwnershipRulesTest.java); [review process](../docs/RAG.md).

</details>

| Location | Responsibility |
|---|---|
| src/main/java/com/atf/governance | Reusable source, dependency and documentation rules |
| src/main/java/com/atf/governance/review | Evidence admission, source pins, parity, retention, rendering and review CLI |
| src/main/java/com/atf/governance/evidence | Artifact catalog and original input ownership |
| src/test/java/com/atf/governance | Annotated governance tests, synthetic fixtures and negative/repair probes |
| [contracts/shop](contracts/shop/README.md) | Shop selection and policy data; no runtime dependency |

Runtime report self-checks remain in atf-reporting because ReportRun invokes them while finalizing a report. Shop money, account and order validation tests remain in atf-shop because they verify application components.

## Verification

<details>
<summary>Run the owner and its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
```

Use [Testing](../docs/Testing.md) for the existing application selection and [Best practices](../docs/BestPractices.md) for authoring.

</details>
