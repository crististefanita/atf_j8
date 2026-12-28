# Constructive governance

Every finding names a rule, source and repair hint. Negative controls must
reject an altered input and accept its actual repair.

## Reviewed practices

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From an owned change to a reviewed repair
    accDescr: Inspect the change, reproduce the specific refusal, and verify the repair before updating evidence.
    Change["Owned change"] -->|triggers| Check["Parse and inspect"]
    Check -->|identifies| Finding["Rule, source, repair"]
    Finding -->|guides| Probe["Refusal and repair"]
    Probe -->|supports| Review["Evidence review"]
```

<details>
<summary><strong>Legend — decisions and limits</strong></summary>

- Each arrow advances the review of one owned change.
- A useful failure identifies the exact rule, source location and repair.
- Passing structure does not prove business correctness, translation quality or rendered readability.

</details>

<details>
<summary><strong>References — implementation and negative controls</strong></summary>

- [Java source rules](../../atf-governance/src/main/java/com/atf/governance/BoundaryRules.java) · [Code probes](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java)
- [Markdown structure](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) · [Document probes](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java)

</details>

<details>
<summary><strong>Rule index — find the protected contract and repair</strong></summary>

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

</details>

| Practice | Local application | Observable refusal |
|---|---|---|
| An unrelated failure is not the expected negative control | Match the exact rule, source path and repair hint | A legacy runner import fails even when a string example passes |
| Source relationships precede diagram styling | Separate module composition from runtime order | Repeated edges and decorative nodes fail the graph control |
| Every graph owns its explanation | Put legend and source references immediately below it | A legend from another section cannot repair missing local references |
| Existing behavior remains visible during migration | Execute the same scenario and native lifecycle controls | Setup, cleanup, abort and missing comparisons retain distinct outcomes |

## Source and artifact ownership

Source rules share one JavaSourceContext for the admitted inventory. The project declares module boundaries for the shared checks.

| Check | Executable boundary | Repair |
|---|---|---|
| GOV-SOURCE-OWNER | Authored Java belongs to a declared reactor module | Move the reported file to the owner's `src/main/java` or `src/test/java` |
| JAVA-SYNTAX | A complete Java parse precedes other source checks | Repair syntax; partial trees cannot qualify source |
| GOV-SOURCE-BATCH / GOV-LEGACY-TYPE | One source task and one owner for common algorithms | Restore shared delegation; retain the copied-engine negative input and its actual repair |
| RAG-OWNER-ROOT / REPORT-SOURCE-SCOPE | Declared current source and SPI owners exist and contain actual files | Restore the missing owner; preserve historical receipts and never reduce the profile to make a new capture pass |
| CODE-METHOD-SEPARATION | Adjacent method or constructor declarations have a blank physical line | Keep documentation and annotations with their declaration; comment-internal lines cannot supply separation |
| CODE-METHOD-SIZE / CODE-CLASS-SIZE | AST declarations span at most 100 / 320 physical lines | Split responsibilities, keeping the oracle and failure cause intact |
| [`CODE-TEST-NESTED-CONDITIONAL`](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java#L68-L84) | In Java tests, a ternary cannot be the condition or a branch of another ternary | Name the expected values or use a switch for the cases |
| RUNNER-JUPITER / RUNNER-OWNER | Imports and fully qualified references obey the same owner | Keep Jupiter API in its adapter; retain component-only engines and launchers |
| DOC-SUMMARY / DOC-COMMENT | Visible, balanced markup supplies disclosure labels | Close comments and label every collapsed detail |
| DOC-TABLE-SHAPE | Header, separator and body have corresponding columns | Repair the row; preserve escaped and inline-code pipes |

- **Document checks.** Use operative Markdown for technology roles and link them to the selected declarations. Each diagram has its own legend and references. [Authoring rules](../architecture/BestPractices.md)
- **Source checks.** The consumer probe reports the file, line and repair for a missing blank line. The sealed producer suite covers whitespace, annotations and declaration forms. [Consumer controls](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) · [Library qualification](ATF_Governance_Library.md)
- **Project identity.** Java 21 and Jupiter form the baseline. Use `com.atf.<owner>` packages and local `com.atf` coordinates. Preserve third-party versions and original publication provenance.
- **Reporting.** The producer owns the renderer and its tests. The consumer owns event mapping, lifecycle, adapter checks and browser acceptance. A business comparison supplies the verdict.

## Configuration and provenance

| Path | Content | Path rule |
|---|---|---|
| config/atf.properties | UI and application settings | Omit optional binary keys when no override is supplied |
| config/atf.yaml | Reporting policy | outputDirectoryBase: project keeps output relative to the project |
| lib/library-provenance.json | Published pair identity | Recorded paths remain relative to the project root |

- Verify module-level YAML discovery, the output base and the physical published pair.
- Keep provenance at its declared path and configuration with its owner.

## Evidence and edition integrity

| Contract | Executable control | Proof limit |
|---|---|---|
| Selected-owner inputs | REPORT-SOURCE-MISSING / REPORT-SOURCE-SCOPE / REPORT-STALE | Exact declared inputs, not an execution trace or complete supply-chain qualification |
| Paired editions | DOC-PAIR-EXECUTABLE / DOC-PAIR-GRAPH / DOC-PAIR-STRUCTURE | Code, topology, numeric table facts and reading structure; translated meaning still needs review |
| Local navigation | DOC-ANCHOR | A Markdown file must also declare the requested fragment; remote sites are not qualified |
| Feedback | FEEDBACK-ID / FEEDBACK-PRIORITY / FEEDBACK-OWNER / FEEDBACK-ACTIVE / FEEDBACK-CONTENT | Active local work only; no ratings, comparisons, completed rows or execution history |

<details>
<summary><strong>Evidence scope and retention</strong></summary>

- **Current run.** Retain the selected POMs, production sources and resources, configuration, selected tests and resources, and the published Reporting pair. The other provider and governance implementation sit outside that selection.
- **Changed owner inputs.** Added, removed or altered runtime inputs require new qualification.
- **Historical review.** Prove byte identity with the recorded source before extending provenance. Keep the original HTML and XML and record the retrospective method.
- **Storage.** Keep accepted Extent HTML in the catalog and native receipts in the external evidence directory.

</details>

The [feedback index](../feedback/README.md) records active work with an ID, priority, local owner link and observable closure criterion.

- Use P1 for correctness blockers, P2 for material issues and P3 for minor issues. Remove the entry when its criterion passes.
- Keep ratings with cited reviews, comparative research outside the backlog and stable practices with their owner.

| Document or evidence question | Executable rule |
|---|---|
| Which inputs belong to the run? | [Input inventory](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java) |
| Do the paired editions agree? | [Edition parity](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java) |
| Do source links and feedback resolve? | [Local anchors](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) · [Feedback profile](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java) |

## Translation and language limits

- **Paired audit.** Check maintained paths, narrative, commands, fence languages and relative targets. Shared runtime files stay identical.
- **Native probes.** Untranslated English and altered recipes cause refusals. The source scanner checks English comments outside data literals.
- **Editorial review.** Compare English and Romanian meaning with the live code, including diagrams and the limits of each claim.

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

- **Historical scope.** Verify declared inputs against pinned sources. The [library contract](ATF_Governance_Library.md) owns the producer probes and evidence limits.
- **Rendered review.** Expand long selector disclosures and check horizontal clipping. The [RAG process](../RAG.md) also checks the meaning of the evidence.
- **Structural review.** [Document probes](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java) exercise borrowed legends, paragraph padding, hidden examples and oversized items. Findings identify the rule, file, repair and recheck.

## Shared-library admission

- [Library adoption](ATF_Governance_Library.md#library-adoption) defines producer qualification and local acceptance of the loaded pair.
- [Protected-change approval](ATF_Test_Changes_Baseline.md#test-change-review) defines the reviewed paths, owner approval and native proof.

| Diagnostic | Repair hint | Native proof |
|---|---|---|
| `GOV-ROOT` / `GOV-INVENTORY-EMPTY` / `GOV-SCOPE` | Use a canonical project root and restore the complete required inventory. | [Scope admission](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L109-L114) |
| `GOV-COVERAGE-MISSING` | Execute every shared rule required by the local profile. | [Missing rule refusal](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L140-L141) |
| `GOV-ORIGIN` | Match the loaded JAR to its published pair. | [Runtime identity](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) |
| `GOV-NATIVE-DISCOVERY` | Restore every prior native Jupiter identity. | [Jupiter discovery](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L155) |

- Budgets remain local: 2–5 legend bullets, 200 characters each, 224-character prose after removing link destinations and one 128–512 MiB fork.

- Requalify application execution when executable inputs change. Historical browser evidence keeps the captured files and input identities.
- Shared components, paired documentation and application evidence each have their own acceptance scope.
