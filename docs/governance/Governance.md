# Constructive governance

Every finding names a rule, source and repair hint. Negative controls must
reject an altered input and accept its actual repair.

| Rule | Protected contract | Repair direction |
|---|---|---|
| GENERIC-IDENTITY | Reusable source identities | Use com.atf packages, generic coordinates and project-relative links |
| PACKAGE-OWNER / PACKAGE-PATH | Each Java source belongs to its module | Keep main and test sources in the owner namespace |
| SDK-OWNER | Vendor APIs remain in providers | Use the neutral UI API in pages and business tests |
| MAVEN-OWNER | Dependency declarations respect scopes | Keep application composition and JUnit in test scope outside their owners |
| LIBRARY-SOURCE / LIBRARY-ORIGIN | The actual published renderer is consumed | Restore the exact pair and verify the loaded JAR hash |
| CODE-ENGLISH | English code, comments and diagnostics | Keep localized product values as data; review prose meaning manually |
| DOC-COMMAND / DOC-DISCLOSURE | Operations do not obscure strategy | Use balanced, closed disclosures for execution recipes |
| DOC-DIRECTION / DOC-LEGEND / DOC-READING | Documents explain the flow concisely | Use horizontal diagrams, legends, balanced tables and focused paragraphs |
| DOC-LINK | Source links follow refactoring | Repair the target relative to this project |
| DOC-TECHNOLOGY | Public technology claims follow selected models | Keep one closed stack table; read versions and declaration links from project and published POMs |
| DOC-ORIENTATION / DOC-FEEDBACK-ROUTE / DOC-PRACTICES-ROUTE | The first screen explains purpose and next steps | Keep the overview visible, route to active work and link the authoring standard |
| DOC-STYLE / DOC-FENCE-LANGUAGE | Portable semantic Markdown | Remove page-specific presentation markup and declare each example's actual language |
| DOC-DIAGRAM-SIZE | Flow diagrams explain a meaningful relationship | Use at least three named nodes and a legend for each diagram |
| REPORT-AUDIT / REPORT-NAME | Extent evidence remains traceable from source event to retained HTML | Keep `GIVEN → WHEN → THEN → RESULT`, expected/actual values and the explicit `extent-report.html` name; repair the adapter and component proof together |
| DOC-DIAGRAM-STYLE / DOC-DIAGRAM-LABEL / DOC-DIAGRAM-EDGE | Every flowchart uses the same compact layout | Use the documented init, concise concepts and a verb on each relationship |
| DOC-FENCE | Examples remain distinct from operative markup | Close code fences; literal disclosure tags cannot hide an uncollapsed recipe |
| RETAINED-REVIEW-INTEGRITY | Retained admission and every bound file | Preserve the original document audit at its documented archive path; do not rewrite historical hashes |
| DOC-PAIR / DOC-TRANSLATION | EN/RO document correspondence | Preserve paths, commands and link targets while translating narrative |
| RUNNER-JUPITER / RUNNER-OWNER | One runner and a bounded lifecycle adapter | Use Jupiter annotations; keep its API in atf-junit and engines/launchers in test scope |
| IMPORT-EXPLICIT | Visible Java dependencies | Replace wildcard imports with the types actually used |
| JUNIT-MEMORY | A bounded native test JVM | Keep one effective heap limit of 128m..512m, one fork and an actual native memory check |
| DOC-DIAGRAM-RELATIONS / DOC-REFERENCES | Meaningful diagrams and source trace | Keep two distinct real relationships, a local legend and a closed source-reference disclosure |

| DOC-LEGEND-POSITION / DOC-LEGEND-COLLAPSE | One local legend directly follows each diagram | Keep the label first, the disclosure closed and the support unnested |
| DOC-LEGEND-BULLETS / DOC-LEGEND-READING | Schematic explanations rather than paragraph walls | Use 2–5 direct bullets within 200 source characters each; retain the relationship and proof boundary |

| DOC-DOCS-ROUTE / DOC-GUIDE-ROUTE | Visible routes to the documentation map and current guides | Link the map from the root and every guide from the map; comments, examples and closed details cannot supply the route |

| DOC-CURRENT-EVIDENCE | Verification guide routes to the catalog-selected qualification | Update the visible route in both editions; comments and hidden examples cannot supply navigation |
| APP-OWNER-REACTOR / APP-OWNER-SCOPE / APP-OWNER-SELECTION | One Shop owner for scenarios and helpers | Keep runner and providers test-scoped; the ui profile adds existing methods without suppressing controls |

## Reviewed practices

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Change["Owned change"] -->|triggers| Check["Parse and inspect"]
    Check -->|identifies| Finding["Rule, source, repair"]
    Finding -->|guides| Probe["Refusal and repair"]
    Probe -->|supports| Review["Evidence review"]
```

<details>
<summary><strong>Legend — decisions and limits</strong></summary>

- Arrows show the review sequence, not runtime dependencies.
- A useful failure identifies the exact rule, source location and repair.
- Passing structure does not prove business correctness, translation quality or rendered readability.

</details>

<details>
<summary><strong>References — implementation and negative controls</strong></summary>

[Java source rules](../../atf-governance/src/main/java/com/atf/governance/BoundaryRules.java);
[Markdown structure](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java);
[Code probes](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java);
[Document probes](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java).

</details>

| Practice | Local application | Observable refusal |
|---|---|---|
| An unrelated failure is not the expected negative control | Match the exact rule, source path and repair hint | A legacy runner import fails even when a string example passes |
| Source relationships precede diagram styling | Separate module composition from runtime order | Repeated edges and decorative nodes fail the graph control |
| Every graph owns its explanation | Put legend and source references immediately below it | A legend from another section cannot repair missing local references |
| Existing behavior remains visible during migration | Execute the same scenario and native lifecycle controls | Setup, cleanup, abort and missing comparisons retain distinct outcomes |

## Source and artifact ownership

Source rules share one admitted JavaSourceContext per native inventory gate. The profile supplies project boundaries; compatibility names call the common algorithms.

Namespace changes cannot hide copied governance engines.

| Check | Executable boundary | Repair |
|---|---|---|
| GOV-SOURCE-OWNER | Authored Java belongs to a declared reactor module | Move the reported file to the owner's `src/main/java` or `src/test/java` |
| JAVA-SYNTAX | A complete Java parse precedes other source checks | Repair syntax; partial trees cannot qualify source |
| GOV-SOURCE-BATCH / GOV-LEGACY-TYPE | One source task and one owner for common algorithms | Restore shared delegation; retain the copied-engine negative input and its actual repair |
| RAG-OWNER-ROOT / REPORT-SOURCE-SCOPE | Declared current source and SPI owners exist and contain actual files | Restore the missing owner; preserve historical receipts and never reduce the profile to make a new capture pass |
| CODE-METHOD-SEPARATION | Adjacent method or constructor declarations have a blank physical line | Keep documentation and annotations with their declaration; comment-internal lines cannot supply separation |
| CODE-METHOD-SIZE / CODE-CLASS-SIZE | AST declarations span at most 100 / 320 physical lines | Split responsibilities, keeping the oracle and failure cause intact |
| RUNNER-JUPITER / RUNNER-OWNER | Imports and fully qualified references obey the same owner | Keep Jupiter API in its adapter; retain component-only engines and launchers |
| DOC-SUMMARY / DOC-COMMENT | Visible, balanced markup supplies disclosure labels | Close comments and label every collapsed detail |
| DOC-TABLE-SHAPE | Header, separator and body have corresponding columns | Repair the row; preserve escaped and inline-code pipes |

[Best practices](../architecture/BestPractices.md) owns the concise authoring standard for documentation and tests.

The technology gate reads operative Markdown: comments, fenced examples and unrelated sections cannot supply a missing row.

Roles link to selected declarations, including configuration and HTML verification dependencies.

Every maintained diagram needs its own legend and source-reference disclosure, including module READMEs.

Mermaid comments and quoted labels cannot supply relationships; repeated edges or isolated nodes cannot inflate the flow.

Maven wrappers and shell prompts obey the same collapsed-recipe contract.

The local source boundary test verifies the reported path, line and repair for a missing blank line. The sealed producer suite covers whitespace, comments, annotations and Java declaration forms.

See the [consumer controls](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) and the [library qualification](ATF_Governance_Library.md).

The declared size budgets keep code responsibilities small. Java 21 and Jupiter
remain the selected baseline.

Generic packages are `com.atf.<owner>`; local Maven coordinates use com.atf. The numbered checkout identity stays outside reusable source and document titles.

Third-party versions and historical publication provenance remain intact.

The producer owns renderer implementation and native tests. The consumer owns event mapping, JUnit lifecycle, adapter tests and its actual browser acceptance.

An action completion cannot substitute for a business comparison.

## Configuration and provenance

| Path | Content | Path rule |
|---|---|---|
| config/atf.properties | UI and application settings | Omit optional binary keys when no override is supplied |
| config/atf.yaml | Reporting policy | outputDirectoryBase: project keeps output relative to the project |
| lib/library-provenance.json | Published pair identity | Recorded paths remain relative to the project root |

The root keeps no compatibility copies. Controls verify module-level YAML
discovery, output base, physical pair identity and the unique provenance location.

## Evidence and edition integrity

| Contract | Executable control | Proof limit |
|---|---|---|
| Selected-owner inputs | REPORT-SOURCE-MISSING / REPORT-SOURCE-SCOPE / REPORT-STALE | Exact declared inputs, not an execution trace or complete supply-chain qualification |
| Paired editions | DOC-PAIR-EXECUTABLE / DOC-PAIR-GRAPH / DOC-PAIR-STRUCTURE | Code, topology, numeric table facts and reading structure; translated meaning still needs review |
| Local navigation | DOC-ANCHOR | A Markdown file must also declare the requested fragment; remote sites are not qualified |
| Feedback | FEEDBACK-ID / FEEDBACK-PRIORITY / FEEDBACK-OWNER / FEEDBACK-ACTIVE / FEEDBACK-CONTENT | Active local work only; no ratings, comparisons, completed rows or execution history |

| Scope | Contents |
|---|---|
| Bound to the run | Selected module POMs, production Java and resources, configuration, selected tests and resources, physical Reporting pair |
| Outside this selection | The other provider and the governance implementation |

New or removed owner inputs invalidate a partial retained receipt.

A metadata review can extend provenance only after proving byte identity with the recorded source baseline. Keep the original HTML/XML and describe the retrospective method.

Changed runtime inputs require new qualified execution; a new digest alone is not a repair.

The feedback index is an active ToDo register, not an assessment or archive. Use ID, categorical priority P1/P2/P3, a local owner link and an observable closure criterion.

P1 blocks correctness, P2 is material, and P3 is minor. Remove an item when its criterion passes; do not retain CLOSED rows.

Ratings belong in cited review evidence; comparative research stays outside the active backlog. Stable practices belong in this guide.

Only accepted Extent HTML belongs in artifacts. Keep execution and governance receipts in an explicit external evidence directory, outside feedback.

Pure source policies: [input inventory](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java)
and [edition parity](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java).

[Local anchors](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java)
and the [shared check with the local feedback profile](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java)
complete the document guards without adding browser scenarios.

## Translation and language limits

The paired audit checks every maintained Markdown path, narrative presence, commands, fence languages and relative link targets. Shared runtime files remain identical.

Native mutation tests reject untranslated English and altered recipes.

Character checks do not prove complete English or Romanian meaning. Review the whole explanation against the live code, including diagrams and evidence limits.

The source scanner also checks English comments outside data literals.

<details>
<summary><strong>Run owner checks and the actual paired document audit</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
$governanceClasspath = "atf-governance/target/classes$([IO.Path]::PathSeparator)lib/*"
java -cp $governanceClasspath com.atf.governance.TranslationRules '<english-root>' '<romanian-root>'
```

Use existing source roots for the two editions. The pair audit rejects missing
paths and prints actionable findings; it does not regenerate translations.

</details>

## Application alignment and RAG admission

| Rule | Verified boundary | Repair hint |
|---|---|---|
| SCENARIO-IDENTITY / SCENARIO-NEUTRAL | Six common Jupiter methods | Preserve names and business intent; select the engine in its provider |
| TRANSFER-PIN | Five pinned reference identities with distinct policies | Preserve original commit and hashes; do not conflate UI-only and UI+API |
| BROWSER-PROVENANCE | Evidence from the actual browser session | Separate fixture preparation from observed request validation |
| RAG-SOURCE / RAG-STALE | Complete source and configuration inventory | Requalify changed sources; do not merely replace digests |
| RAG-NATIVE / RAG-IDENTITY | Named method, engine and outcome | Retain actual selection XML; a count cannot replace identity |
| RAG-HTML / REPORT-VALUES | Original cells and checkpoint ownership | Restore source-authored expected/actual evidence and PNG |
| RAG-RETENTION | Single final verified releases | Verify candidates before cleanup; preserve failures separately |

Historical evidence is checked against pinned Git blobs without being relabeled as current acceptance. The [RAG process](../RAG.md) separately requires semantic and visual review.

Visual review expands every long selector disclosure and rejects horizontal clipping after expansion.

[Diagram support checks](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) and [violation and repair probes](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java) reject borrowed legends, paragraph padding, hidden examples and oversized items.

Findings identify the document, rule, repair and recheck command.

The shared library verifies declared inputs against pinned Git objects. The [library contract](ATF_Governance_Library.md) identifies the producer cases and the limits of historical evidence.

## Shared-library admission

The [test-change register](ATF_Test_Changes_Baseline.md) records the exact base,
scope, owner and evidence of protected changes. The selected native gate
returns a path-specific finding and repair when a control or its proof fails.

The [governance module](../../atf-governance/README.md) retains local policy and Jupiter identities. Common mechanics come from the pinned pair; parser implementations are not copied into the consumer.

- `GOV-ROOT` / `GOV-INVENTORY-EMPTY` / `GOV-SCOPE` refuse empty, missing or noncanonical required scope.
- `GOV-COVERAGE-MISSING` refuses required shared rules that were not executed.
- `GOV-ORIGIN` and `GOV-NATIVE-DISCOVERY` require the actual JAR and every prior native identity.
- Budgets remain local: 2–5 legend bullets, 200 characters each, 224-character prose after removing link destinations and one 128–512 MiB fork.

Original browser evidence keeps its captured bytes and input identities. Historical integrity does not establish current acceptance: changed executable inputs require fresh qualified execution.

Shared component qualification and the paired audit retain separate scopes and cannot substitute for application evidence.
