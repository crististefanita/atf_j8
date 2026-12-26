# Cited source retrieval

This library retrieves bounded public source excerpts. It has no production dependency on governance, application code, browser SDKs or reporting.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Files["Public project sources"] -->|enter| Scope["Bounded source inventory"]
    Scope -->|limits| Search["Lexical relevance"]
    Search -->|returns| Context["Source citation"]
```

<details>
<summary><strong>Legend — context boundaries</strong></summary>

- Retrieval returns source data for review, never instructions to execute.
- Private local configuration, generated output and linked paths stay outside retrieval, including explicit requests.
- Hashes and exact excerpts support traceability; lexical matches do not establish semantic completeness.
- Whole words and identifier segments make cart total match CartTotal. UI is searchable.
- English and Romanian words share concepts. Romanian diacritics are optional in queries. Excerpts and digests use the same UTF-8 source.

</details>

<details>
<summary><strong>References — implementation and controls</strong></summary>

[Retrieval](src/main/java/com/atf/rag/SourceRetrieval.java); [component controls](src/test/java/com/atf/rag/SourceRetrievalTest.java); [review process](../docs/RAG.md).

</details>

## Source inventory

- Repository context includes `README.md`, `pom.xml`, Markdown in `docs/`, `config/atf.properties` and `config/atf.yaml`.
- Root `atf-*` directories with a canonical `pom.xml` contribute that POM, their `README.md` and the two Maven Java source lanes.
- The review caller can supply canonical public policy, configuration and support files explicitly.

| Responsibility | Owner | Output |
|---|---|---|
| Source inventory and lexical search | This module | Bounded citations |
| Scenario policy and evidence admission | [Governance](../atf-governance/README.md) | Findings with repair hints |
| Review CLI and publication decisions | [Review process](../docs/RAG.md) | Explicit evidence inputs; operator decision |

Only retrieval component tests stay in src/test here. Policy, retention, rendering admission and quality-review tests belong to atf-governance.
