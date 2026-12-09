# Best practices — documentation and tests

Write for the reader's decision, then prove the contract at its owner. This guide
owns authoring practices; [governance](../governance/Governance.md) maps executable rules,
[testing](../testing/README.md) owns selection and [reporting](../Reporting.md) owns evidence.

## A useful first screen

| Reader asks | Keep visible | Put detail here |
|---|---|---|
| What does this project do? | Purpose, outcome and business boundary | Owner README |
| How is it composed? | Main relationship and module owners | Architecture |
| What produces trustworthy evidence? | Expectations, observations and verdict owner | Reporting contract |
| Which tools are used? | A technology route with a clear label | Closed stack table linked to declarations |
| How do I verify a change? | Required proof and its limits | Testing strategy; collapsed recipes |

The root starts with At a glance. Its technology disclosure explains runtime, reporting and verification with selected versions, short roles and declaration links.

A producer's test dependency is not the consumer's selected runner.

## Diagrams, tables and reading flow

- Give each diagram one question: composition, lifecycle or evidence ownership.
- Use a horizontal flow with meaningful actors and relationships. Short labels
  describe the role; nearby prose explains the boundary.
- Put the diagram's own closed Legend disclosure immediately below it, followed
  by a separate closed References disclosure with real source links.
- Write 2–5 unindented Markdown bullets in each legend, one idea per bullet:
  relationship, responsibility or proof limit. Keep each item within 200 source
  characters; indent only wrapped continuation lines.
- Replace explanatory paragraphs with those bullets. Comments, fenced examples,
  nested sections and decorative bullets cannot supply the actual explanation.
- Use tables for parallel facts and bullets for review decisions. Move long
  explanations out of narrow cells instead of forcing page widths or fonts.
- Use semantic Markdown and typed fences. Page presentation belongs to the
  renderer; examples and comments cannot supply operative document structure.
- Keep commands and secondary detail collapsed by default. Keep purpose,
  ownership and the principal diagram visible.

Apply the flowchart rules in every maintained Markdown file. Use 3–8 concepts, short arrow labels of 2–16 characters, and the compact init shown below.

Keep node labels within 24 characters, or 18 in the root README.

- Check the rendered text in wide and compact document columns. Shorten labels or group runtime steps when the diagram scales them down.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Claim["Required behavior"] -->|belongs to| Owner["Live owner"]
    Owner -->|selects| Proof["Scoped verification"]
    Proof -->|supports| Review["Evidence review"]
    Review -->|confirms| Guide["Current contract"]
    Review -->|records| Gap["Active gap"]
    Gap -->|routes to| Owner
```

<details>
<summary><strong>Legend — review decisions</strong></summary>

- Arrows show the review sequence and the correction loop.
- An accepted result updates the stable owner contract. An unmet criterion
  remains active feedback with a local owner and an observable closure condition.
- Static checks establish structure. Human source and rendered review establish
  meaning and observed readability within the inspected scope.

</details>

<details>
<summary><strong>References — executable authoring controls</strong></summary>

[Overview and technologies](../../atf-governance/src/main/java/com/atf/governance/TechnologyRules.java);
[Markdown contracts](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java);
[Negative controls](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java).

</details>

## Test intent and ownership

| Practice | Review question | Proof owner |
|---|---|---|
| One readable business intent | Does the method explain the outcome without an engine branch? | Application test |
| Neutral helpers | Do pages keep selectors and use the shared UI contract? | Application helpers and source boundaries |
| Explicit oracle | Is the expected value independent of the observation being checked? | Consumer comparison |
| Owned mechanics | Do SDK types stay inside their selected provider? | Provider components |
| Truthful lifecycle | Are setup, abort, body and cleanup outcomes distinguishable? | JUnit adapter components |
| Auditable evidence | Can a checkpoint explain expected, actual and result together? | Reporting adapter and original HTML |

Keep annotated tests in `src/test`; reusable page helpers stay in their owner's `src/main`. Write code, comments and diagnostics in English.

Localized product values remain test data. Bounded waits observe the required condition; sleeps and weakened expectations do not repair an unstable test.

Separate adjacent method and constructor declarations with a blank physical line, including bodyless interface methods. Keep documentation and annotations with their method.

Comment-only and comment-internal blank lines cannot replace the separator; the rule uses the syntax tree rather than matching Java-like example text.

Choose the smallest layer that can observe the failure. A negative control must reject the intended defect with its rule, source and repair hint, then accept the actual repair.

Recording ports qualify components, not application acceptance.

## Review evidence and maintain both editions

- Compare the live source, selected POMs and owner documentation before making a claim.
- Inspect the original Extent artifact, expand Actions and Assert, and correlate
  the displayed rows with their source-authored checkpoint.
- Review text wrapping, table balance, image context and interaction in TAB MCP.
  A DOM marker or a page that fits does not establish that an internal table fits.
- Preserve original HTML, native results and input identity. Changed runtime
  inputs require qualified execution; a replacement digest is not a new run.
- Keep corresponding EN/RO paths, technical facts, recipes, links and diagram
  relationships. Translate the explanation and review its meaning.
- Remove completed ToDos. Keep stable rules at their owner, accepted original HTML
  in artifacts and auxiliary run evidence outside the project. The feedback index
  only routes remaining work.

The [source controls](../../atf-governance/README.md),
[edition audit](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java)
and [report components](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java)
protect different boundaries. None alone certifies the entire project.

## Scenario transfer and grounded review

- Transfer checkpoint meaning and independent oracles before runner syntax.
- Keep the same test and stages on both engines; isolate mechanics in providers.
- Separate explicit fixture preparation from evidence of requests observed in the browser.
- Never replay a mutation to obtain a more convenient response. Preserve the cause and unsuccessful evidence.
- Cite live source by path, digest and lines; reassess when retrieved bytes change.
- Verify external references against committed primary source. The local link gate checks project-relative targets, not remote path availability.
- Evaluate RAG and ATF quality with explicit limits. A score replaces neither evidence nor an active ToDo.

The [application contract](../PracticeShop.md) and [RAG process](../RAG.md) define concrete responsibilities.

For reports, measure opened content in the actual viewport and retain its source inventory. A refusal must identify the exact rule, file, owner and recheck command.

A negative control must reject its intended defect and accept a real repair; an unrelated failure is not proof.

The [documentation map](../README.md) routes each guide to its owner. Legend checks enforce a bounded reading structure; authors still verify that each bullet explains the actual diagram and its live source.

## Business intent and OOP boundaries

| Owner | Contract | Independent proof |
|---|---|---|
| JUnit scenario | One named business proposition, independent of engine | Frozen six-method selection and native identity |
| ShopJourney and stages | Compose account, catalog and checkout responsibilities | Repeated preparation and scenario substitution are rejected before browser actions |
| Pages and neutral UI | Return observations through the selected port | Provider and UI component controls |
| Domain validation | Decide independent money, product and invoice expectations | Negative order and evidence controls |
| Reporting adapter | Preserve authored actions and comparisons | Original HTML/audit reconciliation and actual TAB MCP review |

[Journey component controls](../../atf-shop/src/test/java/com/atf/shop/flow/ShopJourneyTest.java) check the existing object lifecycle without a browser. [Shared purchase intent](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) remains small because pages, stages and domain rules own the details.

Keep each invocation's mutable journey private to that invocation. Do not repair a failure by changing expected values, replacing a prepared scenario or repeating a mutation.

Report mechanics never decide business acceptance.

## Document the UI operations

Keep one row per public page operation on `UiActions` in the [UI catalog](../../atf-ui/README.md#ui-interactions). Explain the purpose and keep provider mechanics in the adapter README.

`DOC-UI-OPERATIONS` flags missing, duplicate or unsupported method entries.

## Keep prose easy to scan

`DOC-READING` flags paragraphs above 224 characters after excluding link destinations.

- Use a table for comparisons and ownership.
- Put steps in a list.
- Show a flow in a horizontal diagram with a legend.

## The opening diagram

The opening README map answers one question. It uses at most six concepts and five left-to-right stages.

- Group observations on the diagram and explain their sources in the legend.
- Place the legend and references in separate closed sections after the diagram.
- Route the full inventory to its owner and review the render at the width readers use.
