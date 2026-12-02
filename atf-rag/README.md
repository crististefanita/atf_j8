# Grounded test alignment and quality review

RAG supplies local retrieval context and deterministic evidence admission for a human or model-assisted review. It evaluates RAG quality and ATF quality; it does not change JUnit outcomes, create tests, publish branches or generate an Atlas.

```mermaid
flowchart LR
    Source["Live source and documentation"] --> Context["Bounded cited context"]
    Context --> Review["Advisory quality review"]
    Native["Native XML + original Extent"] --> Gate["Evidence gates"]
    Gate --> Review
    Review --> Decision["Operator decision"]
```

<details>
<summary>Legend — judgment and evidence</summary>

- Source and native evidence enter different review paths before the operator decides.
- RAG owns bounded citations and deterministic admission; the operator owns interpretation.
- Passing evidence gates does not certify complete semantic understanding.

</details>

<details>
<summary>References — sources</summary>

[SourceRetrieval](src/main/java/com/atf/rag/SourceRetrieval.java); [BundleReview](src/main/java/com/atf/rag/BundleReview.java); [RAG](../docs/RAG.md).

</details>

| Responsibility | Output | Boundary |
|---|---|---|
| Retrieval | Path, SHA-256, exact line range and bounded excerpt | Lexical relevance; no embedding service or autonomous semantic guarantee |
| CLI text | UTF-8 JSON with exact citations | Legacy stdout charsets are tested; native argument encoding remains a separate limit |
| Evidence admission | PASS / BLOCKED with owned repair hints | Source hashes, exact native selection and original artifacts |
| Retention planning | Latest two verified identifiers | Read-only plan; qualification precedes operator cleanup |
| Quality review | Cited RAG and ATF axes with explicit limits | Advisory assessment; missing evidence never becomes PASS |

[Component controls](src/test/java/com/atf/rag/RagContractTest.java) exercise unsafe paths, stale citations, altered artifacts, incomplete selections and unqualified rotation.

## Application policy boundary

The [application contract](../atf-tests/governance/README.md) owns method identities, UI/API policies and generated-value rules. The selector is config/review-policy.json. A review pins the selector, contract and supporting sources to committed bytes; a manifest cannot nominate its own authority.

| Input | Owner | Consequence of change |
|---|---|---|
| Executed Java, provider resources and public configuration | Application runtime | Requalify the affected engine selection |
| Cohort, evidence modes and identifier rules | Application governance | Run component controls and issue a new review receipt |
| Original HTML, audit and native XML | Captured execution | Preserve bytes and the original source baseline |

[Policy controls](src/test/java/com/atf/rag/ReviewContractTest.java) also qualify a different application vocabulary. Default-exact comparisons remain exact unless an owned rule names their precise evidence owner and comparison label.
