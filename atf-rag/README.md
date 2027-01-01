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

## Read source context

Ordinary prose and links in a README explain where to find the contract, implementation, test and evidence. Retrieval uses a relevant passage and its readable destinations in the admitted inventory.

When a single question is followed by a comment, the question and its introduction guide the README route. The full query supplies lexical citations and serves as fallback for route selection.

With a limit of at least four citations, two questions ending in `?` each get a README route in question order. The second gets room for its README and first link. Scores use the full query.

Linked excerpts may have zero direct word matches. The [Shop README](../atf-shop/README.md#find-a-check) shows how the links support a review.

A README link to `#L2-L4` cites that inclusive line range. For Markdown, a standalone anchor or an unambiguous heading opens a bounded excerpt from that section.

An unresolved fragment leaves the file available to lexical search. Indented code examples remain searchable as source text.

A [local vocabulary](src/main/resources/com/atf/rag/romanian-terms.properties) maps Romanian terms to English. Equivalent forms count once. Common question connectors are skipped. Citations show the original source.

For a legacy console, send the UTF-8 question to standard input with `GovernanceReview retrieve <root> --stdin`.

After the README route, retrieval offers the best matching passage from each remaining source before adding more excerpts from the same file.

Malformed UTF-8 in a discovered file produces a diagnostic with its path and preserves the other citations. A declared source must be readable as UTF-8 before review proceeds.

The [source retrieval controls](src/test/java/com/atf/rag/SourceRetrievalTest.java) check discovered and declared cases. The [bilingual route tests](src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java) check the links from an owner README.

The [native review CLI control](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) checks the original citations and diagnostics in real JVMs with UTF-8 and legacy output encodings.

Only retrieval component tests stay in src/test here. Policy, retention, rendering admission and quality-review tests belong to atf-governance.
