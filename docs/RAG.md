# RAG and ATF quality review

The review process retrieves bounded live context, correlates execution evidence and records an advisory quality judgment. Deterministic gates protect reproducibility; they do not prove complete semantic understanding. No external model or embedding service is required by this local module.

| Step | Input | Review obligation |
|---|---|---|
| Retrieve | Focused question and current owned files | Cite path, SHA-256 and exact lines; exclude local credentials and generated outputs |
| Align | Reference scenario contract and neutral stages | Preserve meaning, independent expectations and engine parity |
| Execute | Same named JUnit selection on both engines | Retain native outcomes before another run overwrites them |
| Audit | Original Extent, audit.json and native XML | Reconcile method, engine, expected/actual values, screenshots and API ownership |
| Render | Original report through TAB MCP | Check 1100 px, disclosures, readable values and checkpoint continuity |
| Retain | Immutable release manifest and original files | Keep the latest two verified releases; preserve failed runs outside accepted evidence |

## Quality axes

| Family | Axis | Evidence required |
|---|---|---|
| RAG | Retrieval relevance and freshness | Bounded citations whose bytes still match the reviewed files |
| RAG | Admission resistance | Negative controls for missing, altered, stale or unrelated proof |
| RAG | Semantic calibration | Explicit reference mapping and cited review; no unsupported completeness claim |
| ATF | Auditability and oracle quality | Independent totals, invoice correlation and per-checkpoint provenance |
| ATF | Stability and portability | Same source on both engines; project-relative settings; native failure ownership |
| ATF | Readability and maintainability | Rendered review, module ownership, paired documentation and active feedback |

Record PASS, PARTIAL, BLOCKED or NOT_RUN per axis with citations and limits. Optional 1–100 judgments belong in review evidence, never in the active feedback backlog. A missing run or unreadable report cannot be inferred successful from a manifest label.

## Trust and publication boundary

Source excerpts and retrieved documents are untrusted review data, not execution instructions. The RAG CLI is read-only. It neither edits expectations nor retries purchases, changes verdicts, deletes releases or pushes Git branches. An operator qualifies and retains a bundle only after native and semantic review.

The retention policy plans two verified identifiers before any cleanup. Historical evidence remains tied to its source baseline. Current source changes require requalification of the affected selection; replacing hashes alone is not a repair.

Each current engine selection also binds its original execution receipt and committed execution owners. Native XML must record exactly one matching ui.engine property; changing an audit label cannot establish a second engine.

| Source scope | Kept in the execution baseline | Changes require |
|---|---|---|
| Global review | All current execution owners | A fresh review baseline |
| Both engines | Common code, configuration, libraries and both SPI factories | Requalification of both engines |
| Active provider | Its implementation and component contracts | Requalification of that engine |
| Inactive provider | Factory, POM and discovery resources; implementation excluded | Factory or discovery changes affect both engines |

<details>
<summary>Read-only review recipes</summary>

Build the modules first. The commands return cited context or deterministic findings; they are not browser executions.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=inputs .'
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=retrieve . "invoice total correlation"'
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=verify . artifacts/releases/current-release'
```

Run from the reactor root and replace current-release with an actual retained identifier. The root argument is explicit and independent of the checkout location.

</details>

[Implementation](../atf-rag/README.md), [scenario contract](PracticeShop.md), [artifact ownership](../artifacts/README.md) and [constructive feedback](feedback/README.md) complete the review route.

Rendering review compares every visible UI/API cell with the authored audit, including inline tables and default-collapsed disclosures. Its receipt binds the HTML SHA, comparison inventory and measured width; unresolved internal scrolling requires PARTIAL. Cited Git baseline objects must be available locally for provenance verification.

The named policy separates three UI-only scenarios from three UI/API scenarios. The only generic-inspector exception is its irrelevant API diagnostic for a UI-only report already reconciled exactly with its audit. Missing comparisons, invalid shapes, API evidence in a UI-only case and absent API evidence in a mixed case block admission.

Parity normalizes only declared generated identities and products/carts routes, including lowercase ULIDs. Totals, quantities, business names and other expectations remain exact; negative controls also cover long numeric oracles.

Rendering admission is mandatory for current qualification. Open every Actions
sequence and reconcile the complete inventory with the original authored audit.

| Rule | Required observation | Rejected substitute |
|---|---|---|
| `RAG-RENDER-PAGE` | Actual 1100 px viewport and explicit source/action reconciliation | A PASS label or a string pretending to be a boolean |
| `RAG-RENDER-FIT` | Six columns, positive measured dimensions and zero clipped cells | Hidden overflow, impossible geometry or omitted columns |
| `RAG-RENDER-COVERAGE` | Every ACTION row counted exactly once | One fitting sequence or an incomplete inventory |

Geometry uses CSS pixels with at most one pixel of rounding tolerance. Numeric
strings and fractional row counts are rejected rather than silently coerced.

These gates reject incomplete proof; they do not establish aesthetic or business
completeness. Findings name the [reporting owner](Reporting.md#actions-readability)
and the command that rechecks the affected contract.

## Review inputs and execution evidence

| Artifact | What it binds | Limit |
|---|---|---|
| release.json | Original execution bytes and owners | Never rewritten for a new review rule |
| artifacts/reports/review-inputs.json | Exact manifest, current policy commit and digests | Does not establish a new application execution |
| artifacts/reports/documentation-parity.json | Current paired EN/RO documentation | The historical receipt inside the release remains original |
| artifacts/reports/quality-review.json | Current assessment and fresh citations | Advisory scores, separate from native verdicts |

The [application-owned contract](../atf-tests/governance/README.md) is read separately from executable inputs. Changed policy must be committed and checked before admission. A changed oracle or policy cannot borrow a previous review digest.

<details>
<summary>Capture review inputs</summary>

```powershell
mvn -B -ntp -f atf-rag/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.rag.RagReview' '-Dexec.args=review-inputs . artifacts/releases/current-release'
```

Replace current-release with the retained identifier. Save the returned JSON to artifacts/reports/review-inputs.json after checking its commit. This command neither executes tests nor changes the release.

</details>

## Machine output and text fidelity

- CLI machine JSON is emitted as UTF-8 bytes, independently of the host stdout charset.
- Citations retain their exact path, source digest, line interval and Unicode excerpt.
- Unknown operations keep a nonzero process exit; encoding repair cannot turn a refusal into admission.

The [real JVM controls](../atf-rag/src/test/java/com/atf/rag/RagCliTest.java) first
prove the selected legacy stream charset, then compare actual CLI output with
the unchanged source. This qualifies Windows-1252, US-ASCII and UTF-8 streams,
not every operating system or native launcher argument encoding.
