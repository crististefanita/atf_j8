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

## Shared library and local policy

Jupiter wrappers retain native discovery. The pinned publication executes common mechanics; [consumer policy](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) declares scope, ownership and budgets.

| Owner | Contract |
|---|---|
| Shared library | Java/XML/Markdown parsing, anchors, graph projection, structure and explicit admission |
| Local adapters | Package identities, module graph, legend budgets, languages and stable hints |
| Native tests | Existing identities, negative/repaired controls and loaded-JAR qualification |
| Application runtime | Domain pages, stages and independent business expectations |

Empty required scope, missing files and omitted rules are refused. The [library guide](../docs/ATF_Governance_Library.md) explains the publication boundary; [adoption controls](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verify the actual loaded pair.

## Acceptance boundary

Current-source acceptance requires fresh execution of the existing selection, source-bound native evidence and actual rendered review. The final cohort is admitted separately from library and documentation checks. Historical reports remain external and cannot substitute for current qualification.

## Verification

<details>
<summary>Run the owner and its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
```

Use [Testing](../docs/testing/README.md) for the existing application selection and [Best practices](../docs/BestPractices.md) for authoring.

</details>
