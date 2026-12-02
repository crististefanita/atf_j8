# Application evidence contract

This module owns the cohort, UI/API policy and generated-identity rules. The RAG algorithm stays shared; changing this contract requires a new review without rewriting execution evidence.


```mermaid
flowchart LR
    Owner["Application contract"] -->|declares| Gate["Shared algorithm"]
    Pin["Commit and digests"] -->|verifies| Gate
    Gate -->|decides| Review["Review admission"]
```

<details>
<summary>Legend — authority and limits</summary>

- Arrows carry application policy and committed digests into the shared admission algorithm.
- The application owns the selected methods, evidence modes and identifier rules.
- Admission checks provenance and selection; it neither executes scenarios nor decides business correctness.

</details>

<details>
<summary>References — contract and algorithm</summary>

[Contract](evidence-contract.json); [Reference](reference-alignment.json); [Parser](../../atf-rag/src/main/java/com/atf/rag/ReviewContract.java); [Review](../../docs/RAG.md).

</details>

| Field | Rule |
|---|---|
| scenarios | Six unique native identities and the UI_ONLY or UI_API policy |
| parity.expectedValues | Only declared labels and evidence owners may normalize identifiers; other oracles stay exact |
| parity.routeSegments | Literal segments for ULID identifiers; quantities and parameters remain exact |
| executionConfiguration | Public application configuration included in execution inputs |
| supportingSources | Reference JSON under the same owner, bound by digest |

Accepted formats are ULID and PREFIXED_TOKEN with a literal prefix. Contract-supplied regular expressions never execute. Application governance preserves the qualified cohort and rejects substituted policies or oracles.
