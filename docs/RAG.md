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

- Retain accepted original HTML in the report catalog. Keep raw runtime output under `target/atf-reports` until review.
- Keep `release.json`, original audit and XML, HTML and rendering captures in the external release directory. Store current input, parity and quality review receipts in the supplied review directory.
- Bind each native case to the selected method and engine. Preserve totals and quantities when normalizing generated identities.
- Match `UI_ONLY` and `UI_API` proof to its own case. Each case supplies its own comparisons and browser API ownership.
- Review all six Actions columns, screenshot evidence and measured geometry. Use lifecycle measurements to diagnose acquisition, preparation, release and publication.
- Use `verify-captured` for historical bytes, native identities and parity. It reports `CAPTURED_EVIDENCE_ONLY`. A current review pins the committed selector, policy and execution inputs.
- Preserve exact UTF-8 JSON. Run the existing CLI checks when changing output encoding.

</details>

For a review score, record the verdict, rationale and limits beside its citations. Recheck the file bytes and line ranges before using a citation from an earlier review.

[Active feedback](feedback/README.md)

## Run the checks you need

Choose the row that owns the changed behavior. Review a protected test change against its exact Git base and original native evidence.

[Test-change register](governance/ATF_Test_Changes_Baseline.md) · [Lifecycle measurements](testing/Performance.md)

| Review need | Native selector | Test source |
|---|---|---|
| Change retrieval, scope or citation ranges | `SourceRetrievalTest` | [Source](../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) |
| Change admission, native identity or comparisons | `EvidenceAdmissionTest` | [Source](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Change CLI output or captured-evidence mode | `ReviewCliTest` | [Source](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) |
| Change this guide, its links or diagrams | `ProjectGovernanceTest` | [Source](../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |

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

## Optional LangGraph pilot

A pilot can run alongside the current workflow to compare decisions on the same saved inputs. Use deterministic nodes for input validation, citations and native verification. Route the result to human review.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Inputs["Pinned inputs"] -->|retrieve| Cite["Citations"] -->|feed| Verify["Native check"]
    Verify -->|pass| Human["Human review"]
    Verify -->|refuse| Stop["Refusal"]
```

<details>
<summary><strong>Legend — pilot checkpoint</strong></summary>

- Record the bundle reference, commit, selection, policy digest and evidence hashes.
- Save a run ID and stage results in an external checkpoint. Revalidate input hashes before resuming.
- Route missing proof, changed inputs or native refusal to review. A passing result supplies evidence for the operator.

</details>

<details>
<summary><strong>References — pilot patterns</strong></summary>

- [LangGraph graph and routing](https://docs.langchain.com/oss/python/langgraph/graph-api)
- [LangGraph checkpoints](https://docs.langchain.com/oss/python/langgraph/persistence)

</details>

<details>
<summary><strong>Pilot acceptance cases</strong></summary>

| Scenario | Expected observation |
|---|---|
| Original inputs | Route and verdict match the native review |
| Changed evidence or source | Resume stops and identifies the changed input |
| Interrupted stage | Completed receipts are reused after validation. A retried stage produces one logical result |

Retain the comparison receipt with the external evidence before considering the pilot for routine use.

</details>
