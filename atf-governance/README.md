# Governance

This module owns project policy and governance tests. The pinned Governance Kit supplies reusable checks.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: From review inputs to an owned finding
    accDescr: The project applies Governance Kit rules to review inputs. A finding guides verification of the repair.
    Input["Review inputs"] -->|feed| Rules["Project checks"]
    Kit["Governance Kit"] -->|supplies rules| Rules
    Rules -->|report| Finding["Owned finding"]
    Finding -->|guides| Decision["Verified repair"]
```

<details>
<summary><strong>Legend — responsibility and limits</strong></summary>

- Review inputs include code, documentation and original execution evidence. RAG provides citations for inspection.
- The project owns policy and its negative controls. Runtime modules stay independent of governance.
- Source review establishes meaning. Rendered review checks the browser evidence, including readability.

</details>

<details>
<summary><strong>References — rules and process</strong></summary>

- [Module boundaries](src/main/java/com/atf/governance/BoundaryRules.java)
- [Ownership tests](src/test/java/com/atf/governance/OwnershipRulesTest.java)
- [Review process](../docs/RAG.md)

</details>

## Find the owner

| Need | Start with |
|---|---|
| Dependencies, SDK ownership and source budgets | [Consumer policy](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) |
| Document structure, legends and feedback | [Governance profiles](src/main/java/com/atf/governance/GovernanceProfiles.java) |
| Test strategy routes and cross-engine audit | [Testing documentation rules](src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java) |
| Required Java and SPI roots | [Source-owner profile](src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java) |
| Admission, parity, retention and rendering | [Review CLI](src/main/java/com/atf/governance/review/GovernanceReview.java) |
| Protected test changes | [Control register](../docs/governance/ATF_Test_Changes_Baseline.md) · [Qualification command](src/main/java/com/atf/governance/changes/TestChangeReceipt.java) |
| Shop selection and evidence policy | [Shop contract](contracts/shop/evidence-contract.json) |

- [Reporting](../atf-reporting/README.md) owns the runtime self-checks invoked when a report closes.
- [Shop](../atf-shop/README.md) owns the money, account and order component tests.

<a id="shop-receipt-admission"></a>

### Admit a captured Shop run

- Find the original Shop report in the [Results catalog](../docs/testing/Results.md#match-original-shop-run). The [receipt verifier](src/main/java/com/atf/governance/review/receipts/ReportRunReview.java#L59-L65) binds the observed Reporting JAR and native report to the requested execution.
- The caller supplies the expected ID with `verify-captured <root> <bundle> --execution <id>`. The [review CLI](src/main/java/com/atf/governance/review/GovernanceReview.java) forwards it to the verifier.
- [`shopCaptureAdmitsOnlyItsObservedOriginAndItsRequestedExecution`](src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43-L57) admits the original proof under its own Shop execution ID. The test refuses a receipt from another run with a different ID even when both used the same Reporting library (JAR).

## Shared library and local policy

The [library guide](../docs/governance/ATF_Governance_Library.md) identifies the pinned publication and its integration checks.

<details>
<summary><strong>Consumer checks and producer coverage</strong></summary>

- [Adoption tests](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) check the owner, line and repair hint for a blank table header.
- [Source boundaries](src/main/java/com/atf/governance/BoundaryRules.java) report the file, line and repair for a missing declaration gap.
- [Project tests](src/test/java/com/atf/governance/ProjectGovernanceTest.java) pass module order and excluded directories to the shared source inventory. The admitted Java sources are parsed in one batch.
- [Shop alignment](src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) verifies the declared entry points, business titles and engine-neutral source.
- The documentation check, paired-edition audit and receipt validation share one Markdown inventory. [Receipt review](src/main/java/com/atf/governance/review/receipts/DocumentationReceiptReview.java)
- The [transfer inventory](src/test/resources/governance/producer-owned-tests.tsv) locates the producer checks for table syntax, decorative legends and declaration spacing.

</details>

## Acceptance boundary

Editing a Shop guide preserves the [execution inputs](src/main/java/com/atf/governance/review/ExecutionInputs.java) of an existing report.
A changed Java source in a declared owner invalidates the report for current execution.

- Historical review uses the inputs recorded at capture.
- Current-source acceptance uses a fresh selection, source-bound native evidence and rendered review. The final cohort has its own admission.
- Protected Shop, test and build changes use the project register and original Surefire evidence. [Test-change review](../docs/governance/ATF_Test_Changes_Baseline.md#test-change-review)

## Verification

<details>
<summary><strong>Run the owner and its required reactor dependencies</strong></summary>

```powershell
$workspace = Split-Path -Parent (Get-Location).Path
$runId = [DateTime]::UtcNow.ToString('yyyyMMdd-HHmmssfff') + '-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
$native = Join-Path $workspace ('artifacts/test-results/governance/' + $runId)
mvn -B -ntp -pl atf-governance -am "-Datf.governance.reportsDirectory=$native" verify
```

Use [Testing](../docs/testing/README.md) for the existing application selection and [Best practices](../docs/architecture/BestPractices.md) for authoring.

</details>
