# Governance

This module owns project policy, thin adapters and annotated governance tests. The pinned common library owns reusable mechanisms. Component behavior stays with the component it verifies.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Code and documentation"] -->|feeds| Rules["Owned governance rules"]
    Context["RAG citations"] -->|grounds| Rules
    Proof["External execution proof"] -->|corroborates| Rules
    Shared["Pinned common mechanisms"] -->|powers| Rules
    Rules -->|emit| Finding["Owned finding"]
    Finding -->|guides| Decision["Verified repair"]
```

<details>
<summary><strong>Legend — responsibility and limits</strong></summary>

- All policy decisions and their negative controls share one governance owner.
- Retrieval supplies cited data; runtime modules do not import governance.
- A passing structural check cannot certify semantic completeness or replace an actual browser review.

</details>

<details>
<summary><strong>References — rules and process</strong></summary>

- [Module boundaries](src/main/java/com/atf/governance/BoundaryRules.java)
- [Ownership tests](src/test/java/com/atf/governance/OwnershipRulesTest.java)
- [Review process](../docs/RAG.md)

</details>

| Location | Responsibility |
|---|---|
| src/main/java/com/atf/governance | Project profiles, stable diagnostics and thin rule adapters |
| src/main/java/com/atf/governance/review | Evidence admission, source pins, parity, retention, rendering and review CLI |
| src/main/java/com/atf/governance/evidence | Artifact catalog and original input ownership |
| src/test/java/com/atf/governance | Annotated governance tests, synthetic fixtures and negative/repair probes |
| [contracts/shop](contracts/shop/evidence-contract.json) | Shop selection and policy data; no runtime dependency |

Runtime report self-checks remain in atf-reporting because ReportRun invokes them while finalizing a report.

Shop money, account and order validation tests remain in atf-shop because they verify application components.

## Shared library and local policy

The [library guide](../docs/governance/ATF_Governance_Library.md) explains the pinned publication and the tests that prove its integration. The module defines these project-specific decisions.

| Policy | Local declaration |
|---|---|
| Code | Module dependencies, SDK owners and source budgets in [consumer policy](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) |
| Documentation | Edition languages, diagram legends and feedback format in [profiles](src/main/java/com/atf/governance/GovernanceProfiles.java) |
| Testing | Visible strategy links and cross-engine audit coverage in [testing rules](src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java) |
| Evidence | Required Java and SPI roots in the [source-owner profile](src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java) |

Keep the smallest local test that proves each policy uses the published rule and reports an actionable finding. The producer qualifies generic parser and validation cases.

The [transfer inventory](src/test/resources/governance/producer-owned-tests.tsv) records where those cases now run.

The adoption test checks how the consumer reports a blank table header. The source boundary test checks the file, line and repair for a missing blank line.

The producer covers table syntax, decorative legends and declaration spacing.

`MavenSourceOwnership` admits required Java source sets and rejects files outside them. The project sets module order and excluded directories.

The local check parses the admitted inventory in one batch.

The Shop alignment test reads executable declarations and verifies the contracted entry points, business titles and engine-neutral source.

The documentation check, paired-edition audit and receipt validation share one Markdown inventory.

Current evidence validates the required source owners, and historical verification uses the inputs recorded at capture.

The separate JUnit review applies the library to the protected Shop, test and
build inputs. It uses the project register and original Surefire evidence.
[Test-change register and selected verification](../docs/governance/ATF_Test_Changes_Baseline.md)

## Acceptance boundary

Current-source acceptance requires fresh execution of the existing selection, source-bound native evidence and actual rendered review. The final cohort is admitted separately from library and documentation checks.

Historical reports remain external and cannot substitute for current qualification.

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
