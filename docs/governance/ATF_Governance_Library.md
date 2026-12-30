# Governance library — distribution and acceptance

The Governance Kit supplies reusable checks. The project supplies local policy and verifies the publication it actually loads. See the [binary and Maven guide](../../lib/README.Governance.md) for installation.

<a id="library-adoption"></a>

## From publication to local acceptance

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Producer["Producer cases"] -->|qualify| Pair["JAR/POM"]
    Pair -->|supplies rules| Wrapper["Local JUnit"]
    Profile["Local profile"] -->|sets scope| Wrapper
    Wrapper -->|checks| Proof["Refusal and repair"]
```

<details>
<summary><strong>Legend — who decides and what counts</strong></summary>

- **Producer** qualifies the shared rule and publishes the pair with its native cases.
- **Consumer** supplies the inventory, protected paths, local thresholds and selected scenarios. The consumer project owns approved files, Extent cohort membership and each Shop scenario's evidence.
- **Native proof** checks the loaded pair, then exercises the affected rule with an accepted case and a refusal or repair.

</details>

<details>
<summary><strong>References — adoption contract and tests</strong></summary>

- [Project POM](../../pom.xml) owns bootstrap and the selected publication.
- Use separate Maven caches for parallel runs. With a shared cache, finish bootstrap before starting native JVMs and serialize reinstalls on Windows.
- [Loaded-pair test](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) checks runtime identity. The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) connects retired local tests to qualified producer cases.
- The [adoption test suite](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L155) verifies producer qualification and local Jupiter discovery. Keep the scope of each historical receipt.

</details>

<a id="library-ownership"></a>

## Local decisions and executable proof

| What the kit supplies | What the project owns | Native proof |
|---|---|---|
| Markdown, feedback and identity rules | [Documentation profile](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java) | [Project documentation checks](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L187) · [Evidence tables](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) |
| Java, Maven and copy detection | [Module direction, SDK boundaries and budgets](../../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) | [Broken boundary and repair](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L67) · [Ownership](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java) |
| Java test declarations and native XML | [Six Shop scenarios and cross-engine evidence](../../atf-governance/contracts/shop/evidence-contract.json) | [Scenario alignment](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) · [Refusal of another execution](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43) |
| Protected change gate | [Paths, approvals and receipts](ATF_Test_Changes_Baseline.md#test-change-review) | [Protected change control](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java#L17) |
| Publication identity | Loaded Governance Kit and Extent pairs | [Kit test](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) · [Reporting pair test](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L94) |

<details>
<summary><strong>Evidence boundaries — native XML, analyzers and producer cases</strong></summary>

| Evidence | What it establishes |
|---|---|
| [Native XML reader](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) | A single read keeps original counters, outcomes and repeated properties. Admission requires exactly one `ui.engine` directly on the original suite and checks the named selection. |
| [Producer cases](https://github.com/crististefanita/atf_j0/blob/1b69c44033ad642e1c1a554c6c121e2d8135be9f/atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java) · [Java spacing](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java) | The producer covers exact inventories and Java declaration forms. Consumer tests check local module scope and file-and-line diagnostics. |
| [Static analyzer reader](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeAnalyzerReports.java) · [Quality profile](https://github.com/crististefanita/atf_j0/blob/c3a0986fdf98ea27303ec6061aa634d65503bd33/atf-governance-kit/toolkit/README.md#profiles-and-native-checks) | Keep original XML, the tool version and source inventory. Missing files fail coverage even with zero findings. Keep component results separate and review rules by module before making them blocking. |
| [Optional Node cross-check](https://github.com/crististefanita/atf_j0/blob/db44704c/atf-governance-kit/toolkit/README.md) | Cross-checks Surefire identities and numerical results. Record the version, scope and outcome of the independent check. |

</details>

<a id="library-review-handoff"></a>

## Where LangGraph hands off

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Context["Cited context"] -->|saves| Checkpoint["Checkpoint"]
    Checkpoint -->|checks inputs| Inputs{"Same inputs?"}
    Inputs -->|needs verdict| Native["Native verifier"]
    Inputs -->|already settled| Saved["Saved verdict"]
    Inputs -->|changed| Stop["Stop resume"]
```

<details>
<summary><strong>Legend — context and authority</strong></summary>

- **Context** guides the review. The checkpoint carries retrieval and input identity into resume.
- **Native verifier** owns evidence admission. Matching inputs allow the pilot to reuse a saved verdict or call the verifier. Changed inputs stop the resume first.

</details>

<details>
<summary><strong>References — replay contract and checks</strong></summary>

- [LangGraph replay contract](../RAG.md#langgraph-review) owns the execution and retry rules.
- [Pilot adapter](../../atf-rag/pilot/pilot.mjs#L81) restores the checkpoint and checks inputs. [Negative test](../../atf-rag/pilot/pilot.test.mjs#L118) verifies the early stop.

</details>

<a id="library-feedback"></a>

## Report a finding

| Change belongs to | Where to record it | What closes it |
|---|---|---|
| Reusable rule or tool reader | [Producer feedback](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) · [Producer register](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) | Rule ID, affected file or report, minimal violation and repair, qualified pair |
| Local policy or adoption | [Local feedback](../feedback/README.md) · [Governance selection](../../atf-governance/README.md) | Source-bound native test, refusal and repair, paired documentation |
