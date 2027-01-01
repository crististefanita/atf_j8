# RAG and evidence review

## At a glance

Use retrieval to find exact source excerpts and governance to check the original evidence for a claim. The operator reads both when deciding what to publish.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Sources["Sources"] -->|retrieve| Cite["Citations"] -->|inform| Review["Review"]
    Proof["Native evidence"] -->|validate| Verdict["Verdict"] -->|informs| Review
    Review -->|supports| Human["Human decision"]
```

<details>
<summary><strong>Legend — evidence and authority</strong></summary>

- Citations preserve the path, SHA-256, inclusive lines and original excerpt. Lexical matching helps locate relevant material.
- The native runner supplies the outcome. The evidence verifier checks that the original proof belongs to the selected run.
- The operator checks meaning and presentation before publication.

</details>

<details>
<summary><strong>References — source, review and publication</strong></summary>

- [Source retrieval](../atf-rag/README.md)
- [Evidence governance](../atf-governance/README.md)
- [Report catalog](../artifacts/README.md)
- [Shop evidence policy](../atf-governance/contracts/shop/evidence-contract.json)

</details>

## Review stages

| Stage | What to use | Result |
|---|---|---|
| Retrieve | A focused question and the public source inventory | Exact UTF-8 citations |
| Align | The named Shop contract and its evidence mode | A clear scenario and independent expectations |
| Admit | The original Surefire XML, Extent, audit and lifecycle data | A verdict for the exact method, engine and owned comparisons |
| Inspect | The original report in TAB MCP at 1100 px | Complete Actions coverage and measured geometry |
| Retain | The reviewed evidence and the operator decision | Accepted HTML in the published catalog |

<details>
<summary><strong>What counts as evidence</strong></summary>

- Retain accepted original HTML in the report catalog. Keep local runs in the generated evidence directory.
- Keep `release.json`, original audit and XML, HTML and rendering captures in the external release directory. Store current input, parity and quality review receipts in the supplied review directory.
- Bind each native case to the selected method and engine. Preserve totals and quantities when normalizing generated identities.
- Match `UI_ONLY` and `UI_API` proof to its own case. Each case supplies its own comparisons and browser API ownership.
- Review all six Actions columns, screenshot evidence and measured geometry. Use lifecycle measurements to diagnose acquisition, preparation, release and publication.
- Use `verify-captured` for historical bytes, native identities and parity. It reports `CAPTURED_EVIDENCE_ONLY`. A current review pins the committed selector, policy and execution inputs.
- Preserve exact UTF-8 JSON. Run the existing CLI checks when changing output encoding.

</details>

For a review score, record the verdict, rationale and limits beside its citations. Recheck the file bytes and line ranges before using a citation from an earlier review.

[Active feedback](feedback/README.md)

<a id="report-evidence"></a>

## Before and after a refactoring

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Before["Baseline run"] -->|admits| Compare["Compare evidence"]
    After["Refactored run"] -->|admits| Compare
    Compare -->|matches| Retain["Retain both originals"]
    Compare -->|differs| Review["Review the finding"]
```

<details>
<summary><strong>Legend — equivalence and originals</strong></summary>

- The two executions use distinct revisions with the same native selector and browser. Keep both originals when the results match.
- The verifier reconciles each run with its own Surefire, audit and Extent before comparing them.
- The comparison uses the ordered checkpoints, authored expectations, routes and observed HTTP statuses. Generated identities follow the Shop normalization policy.
- **Admission.** `verify-captured --execution <id>` checks the receipt before publication to `artifacts/runs/<id>`. A failed capture keeps `.partial` for diagnosis.
- **Windows.** Cleanup follows publication. If the log is still open after retries, the launcher warns, keeps it in `.partial` and returns the archive. Close the log before removing `.partial`.

</details>

<details>
<summary><strong>References — evidence owners</strong></summary>

- [Retained comparison](../artifacts/README.md)
- [Capture launcher](../scripts/Run-ReportEvidence.ps1)
- [Receipt verifier](../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java)
- [Shop normalization policy](../atf-governance/contracts/shop/evidence-contract.json)

</details>

<details>
<summary><strong>Run the same selection and compare it</strong></summary>

Use clean checkouts of the baseline and refactored revisions. Preserve the baseline path through the second run. Initialize `$review` from [read-only commands](#read-only-commands).

```powershell
# In the baseline checkout
$before = .\scripts\Run-ReportEvidence.ps1 -Kind e2e -Engine playwright
# In the refactored checkout
$after = .\scripts\Run-ReportEvidence.ps1 -Kind e2e -Engine playwright
mvn @review "-Dexec.args=compare-captured . `"$before`" `"$after`""
```

The existing component selection uses `-Kind component` and shows an expected Extent failure when the native probe passes.

</details>

## Run the checks you need

Choose the row that owns the changed behavior. Review a protected test change against its exact Git base and original native evidence.

[Test-change register](governance/ATF_Test_Changes_Baseline.md) · [Lifecycle measurements](testing/Performance.md)

| Review need | Native selector | Test source |
|---|---|---|
| Change retrieval, scope or citation ranges | `SourceRetrievalTest` | [Source](../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) |
| Change admission, native identity or comparisons | `EvidenceAdmissionTest` | [Source](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Change CLI output or captured-evidence mode | `ReviewCliTest` | [Source](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) |
| Change this guide, its links or diagrams | `ProjectGovernanceTest` | [Source](../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |
| Change graph routing, checkpoint or native parity | `node --test pilot.test.mjs` | [Source](../atf-rag/pilot/pilot.test.mjs) |

<details>
<summary><strong>Native test selections</strong></summary>

Install the reactor dependencies once in a fresh checkout. The documentation check uses the same setup as evidence review.

```powershell
# Retrieval
mvn -B -ntp -pl atf-rag -am -DskipTests install
mvn -B -ntp -pl atf-rag '-Dtest=SourceRetrievalTest' test

# Evidence admission and review CLI
mvn -B -ntp -pl atf-governance -am -DskipTests install
mvn -B -ntp -pl atf-governance '-Dtest=EvidenceAdmissionTest,ReviewCliTest' test

# Documentation
mvn -B -ntp -pl atf-governance '-Dtest=ProjectGovernanceTest#documentationKeepsOwnerRoutesLegendsAndCollapsedCommands' test
```

</details>

## Read-only commands

<details>
<summary><strong>Retrieve context and review existing evidence</strong></summary>

Run from the repository root. Replace the evidence placeholders with explicit paths to existing files or directories. Save review output outside the checkout.

```powershell
mvn -B -ntp -DskipTests install
$review = @('-B', '-ntp', '-f', 'atf-governance/pom.xml', 'org.codehaus.mojo:exec-maven-plugin:3.5.0:java', '-Dexec.mainClass=com.atf.governance.review.GovernanceReview')
mvn @review '-Dexec.args=inputs .'
mvn @review '-Dexec.args=retrieve . "invoice total correlation"'
mvn @review '-Dexec.args=review-inputs . "<evidence-directory>"'
mvn @review '-Dexec.args=verify . "<evidence-directory>" "<review-directory>"'
mvn @review '-Dexec.args=verify-captured . "<evidence-directory>"'
```

</details>

<a id="langgraph-review"></a>

## LangGraph pilot

LangGraph saves the citations at pause. On resume, a new process can verify the same evidence.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: LangGraph pause and resume
    accDescr: The pilot saves citations and checks the inputs on resume. The native verifier supplies the verdict for a pending review.
    Retrieve["Native retrieval"] -->|pause| State["Checkpoint"]
    State -->|inputs changed| Changed["Resume stopped"]
    State -->|completed| Reuse["Saved result"]
    State -->|pending| Verify["Native verifier"]
```

<details>
<summary><strong>Legend — pause, resume and verdict</strong></summary>

- **Pause.** The checkpoint records citation paths, digests and line ranges. It binds the commit, selection, policy, evidence and prepared runner.
- **Resume.** Changed inputs stop verification with `PILOT-INPUT-CHANGED`. A completed review with matching inputs returns its saved result.
- **Verdict.** Acceptance leads to `HUMAN_REVIEW`. Refusal remains `NATIVE_REFUSAL`. Without a valid verdict, the checkpoint can be retried.
- **Capture scope.** `verify-captured` returns `CAPTURED_EVIDENCE_ONLY` with or without `--execution`.
- **Execution selection.** Omit `--execution` for archive replay. For a requested run, use the same ID at pause and resume. [Native check](../atf-governance/README.md#shop-receipt-admission).

</details>

<details>
<summary><strong>References — implementation and checkpoint pattern</strong></summary>

- [Pilot implementation](../atf-rag/pilot/pilot.mjs)
- [Native verification adapter](../atf-rag/pilot/native-review.mjs)
- [Replay and native refusal tests](../atf-rag/pilot/pilot.test.mjs)
- [LangGraph](https://docs.langchain.com/oss/javascript/langgraph/persistence)

</details>

<a id="pilot-admission"></a>

### Pilot admission cases

| Scenario | Expected observation |
|---|---|
| Original evidence | The graph and the native command agree on the verdict and exit status |
| Evidence or execution selection changed after pause | Resume exits with `PILOT-INPUT-CHANGED` before native verification · [Changed evidence test](../atf-rag/pilot/pilot.test.mjs#L118-L130) · [Changed selection test](../atf-rag/pilot/pilot.test.mjs#L65-L93) |
| Saved bundle belongs to another execution | Native [`RAG-RUN-EXECUTION`](../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java#L59-L65) → `NATIVE_REFUSAL`, with adapter reason [`EXECUTION_MISMATCH`](../atf-rag/pilot/native-review.mjs#L63-L69). The originals stay intact. [Same-JAR test](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43-L57) · [Originals test](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java#L83-L109) |
| No valid native verdict | `PILOT-NATIVE-NO-VERDICT` leaves the checkpoint intact. Retry reuses it and records the native verdict. [Real JVM retry test](../atf-rag/pilot/pilot.test.mjs#L191) |
| Interrupted process | A new process reuses the saved citations. A completed retry returns the saved result |

[Shop Quick](../.github/workflows/shop-quick.yml) retains the TAP result, the accepted replay receipt and the refusal checkpoint in one artifact. The replay verifies the archived Shop capture.

<details>
<summary><strong>Prepare the runtime, run component checks, then pause and resume</strong></summary>

- Use Node.js 22 or later.
- Run the commands from a clean Git checkout.
- Use a fresh external directory for the copied pilot, checkpoint and result. Keep the original reports separate.
- For a specific Shop execution, append `--execution <id>` to `$inputs` for both commands.

```powershell
$runDir = (Resolve-Path '<existing-external-work-directory>').Path
$pilot = Join-Path $runDir 'pilot'
Copy-Item 'atf-rag/pilot' -Destination $pilot -Recurse
npm --prefix $pilot ci --ignore-scripts
npm --prefix $pilot test

$checkpoint = Join-Path $runDir 'review.checkpoint.json'
mvn -B -ntp -pl atf-governance -am -DskipTests install
$cpFile = Join-Path $runDir 'runtime-classpath.txt'
mvn -B -ntp -pl atf-governance org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath '-DincludeScope=runtime' "-Dmdep.outputFile=$cpFile"
$runtime = (Get-Command java).Source
$inputs = @('--runtime', $runtime, '--classpath', $cpFile, '--evidence', '<original-capture-directory>', '--query', 'order total browser api')
node "$pilot/pilot.mjs" pause --checkpoint $checkpoint @inputs
node "$pilot/pilot.mjs" resume --checkpoint $checkpoint @inputs
```

</details>

<details>
<summary><strong>Replay against original native evidence</strong></summary>

Set `ATF_PILOT_NATIVE_CASE` to a JSON descriptor in the external review directory. Run the same component command with this variable set to add the cross-process native comparison.

- `root`, `runtime` and `nativeArgs` identify the checkout and direct native verification command.
- `pilotArgs` holds the same review inputs. `expectedExitCode` records the native expectation.
- `checkpoint` and `changedCheckpoint` name unused files. `changedFile` is the relative path of an original file to alter in a test-owned copy.

</details>
