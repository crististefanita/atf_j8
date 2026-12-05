# RAG and evidence review

Source retrieval and evidence governance have separate owners. atf-rag supplies bounded citations; atf-governance checks policy, provenance, engine parity, rendering and retention. The operator owns semantic judgment and publication.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Live code and docs"] -->|grounds| RAG["RAG citations"]
    Policy["Governance policy"] -->|guides| Review["Cited review"]
    RAG -->|supports| Review
    Proof["External proof"] -->|corroborates| Review
    Review -->|informs| Decision["Operator decision"]
    Decision -->|approves| HTML["Accepted Extent catalog"]
```

<details>
<summary><strong>Legend — authority and evidence</strong></summary>

- Retrieved excerpts are untrusted source data, never execution instructions.
- Native outcomes, semantic review and TAB MCP rendering are distinct obligations.
- Scores are advisory; missing or stale proof cannot become PASS through a label or a changed hash.

</details>

<details>
<summary><strong>References — implementation and policy</strong></summary>

[Retrieval](../atf-rag/README.md); [governance](../atf-governance/README.md); [Shop policy](../atf-governance/contracts/shop/evidence-contract.json); [report catalog](../artifacts/README.md).

The policy declares the selection and evidence modes. The [reference mapping](../atf-governance/contracts/shop/reference-alignment.json) records scenario intent, and the [review configuration](../config/review-policy.json) selects the policy.

</details>

## Review stages

| Stage | Required input | Result and limit |
|---|---|---|
| Retrieve | Focused question and public source inventory | Path, SHA-256, exact lines and excerpt; lexical relevance only |
| Align | Named scenario contract and neutral stages | Preserve business intent, independent expectations and UI_ONLY/UI_API modes |
| Execute | Same existing JUnit selection on both engines | Original native outcomes; no invented tests or emulator |
| Audit | Original Extent, audit JSON and XML | Exact method, engine, comparisons, screenshots and browser API ownership |
| Render | Original report in TAB MCP at 1100 px | Open disclosures; reconcile all rows and six Actions columns without clipping |
| Retain | Accepted HTML and preserved external proof | One readable final cohort; failures remain diagnostics |

## Physical evidence boundary

| Location | Responsibility |
|---|---|
| artifacts/reports | Original extent-report.html files and README navigation only |
| target/atf-reports | Ignored raw runtime output before acceptance |
| External releases directory | Original release.json, HTML, audit, native XML and rendering captures |
| External reports directory | Current review-inputs.json, documentation-parity.json, quality-review.json and native framework results |

Supply external directories explicitly; project code does not require a fixed machine location. Preserve originals before cleanup. HTML publication and complete evidence admission are separate checks: HTML structure alone cannot certify native execution, freshness or rendering quality.

Historical captures keep their original source commit and hashes. A current review pins the committed selector, contract and supporting files independently. Changed runtime owners require requalification; changed governance requires its negative controls and a new review receipt.

## Quality and refusal

| Family | Axes | Refusal or limit |
|---|---|---|
| RAG | Relevance, exact citation and freshness | Missing, invented or altered excerpts are rejected |
| Governance | Selection, source closure, parity and admission resistance | Correct hashes cannot replace the named native method or engine |
| ATF | Auditability, oracle quality, stability and portability | Independent totals and source-owned observations remain exact |
| Documentation | Readability, translation and rendering | Structural gates complement human semantic review |

Record PASS, PARTIAL, BLOCKED or NOT_RUN with citations and limits. Optional 1–100 judgments belong in external review evidence; pending work belongs in [feedback](feedback/README.md).

Use JSON integers for scores and citation line numbers. Give each axis a nonempty citation array, a rationale and a limit. Each citation binds a file hash to an inclusive source line range.

The original Surefire suite owns its test result. Admission requires its single named `testcase` as a direct child and the selected browser engine in the suite properties.

Parity normalizes only generated identities named by the policy. Totals, quantities and business expectations remain exact. The UI-only exception never waives unrelated missing comparisons or permits API proof in a UI-only case.

Rendering admission requires actual numeric geometry, all six columns, zero clipped cells and complete action coverage. A screenshot or CSS string alone cannot supply this proof. Findings retain their rule, owner, repair hint and recheck command.

## Read-only commands

<details>
<summary><strong>Retrieve context and check explicit external evidence</strong></summary>

Build from the project root first. Replace placeholders with existing absolute evidence directories; quote paths containing spaces. Save returned JSON outside the project.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=inputs .'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=retrieve . "invoice total correlation"'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=review-inputs . "<evidence-root>/releases/current-release"'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=verify . "<evidence-root>/releases/current-release" "<evidence-root>/reports"'
```

Use verify-captured only for historical bytes, native selection and engine parity. Its CAPTURED_EVIDENCE_ONLY result never establishes current source or rendering acceptance.

```powershell
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=verify-captured . "<evidence-root>/releases/current-release"'
```

The CLI never retries purchases, changes verdicts, removes files or pushes branches. Missing external proof produces a refusal; retained HTML is not a substitute.

</details>

Machine JSON is emitted as exact UTF-8 bytes. [Actual JVM controls](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) qualify Windows-1252, US-ASCII and UTF-8 stdout while preserving Unicode citations. Native launcher argument encoding remains a separate portability limit.

## Whole-selection evidence

One native invocation produces one original engine report and a full audit. Every selected method binds its own original native XML to that same report. Admission projects only the exact case when checking its UI-only or UI/API policy; another scenario cannot supply missing proof. Lifecycle measurements retain separate acquisition, application preparation, release and publication costs.

Before a fresh selection, reconcile every execution input with its committed bytes, including text line endings and the physical library pair. After execution, inspect every named scenario in TAB MCP and reconcile its complete comparison/action inventory. Internal layout overflow and stacked Status headers remain refusals even when the document itself fits.
