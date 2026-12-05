# Test-change register

## At a glance

Protected test changes need an exact Git base, an accountable owner and original
native evidence. The [governance library](ATF_Governance_Library.md) supplies
Git classification, register validation and receipt checks. The project owns
[protected paths](../../atf-governance/contracts/test-change-paths.txt) and the
[JUnit entry point](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java).

The [governance index](README.md) connects these controls to the GAT reactor
and Practice Shop. Follow the [local ownership policy](Governance.md) and
[shared producer controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

## What needs review

| Protected scope | Review focus |
|---|---|
| Reactor test sources and POMs | Selection, assertions, coverage and fixtures |
| Shop and contract sources | Business expectations, fixture ownership and checkpoint meaning |
| JUnit, governance and their contracts | Execution, policy and the audit trail |
| Browser, Shop, Extent, review and build settings | Execution inputs, evidence and visibility |

The Shop or module owner explains the change and approves its exact paths.
The governance owner reviews the native proof before promoting the record.
Use a full ancestor commit. Git includes committed, staged, unstaged and
untracked changes. A move requires approval for both paths and permission to
delete the original.

## From request to verified control

1. Put the `ACTIVE` control in a dedicated [owner feedback](../feedback/README.md)
   document and link it from pending work. Give it a unique ID, immutable base,
   expiry, reason, native selector and exact paths. Declare deletion when needed.
2. Run the selected native tests in an isolated worktree. Keep original
   Surefire XML and the scope receipt outside the checkout. Use the same
   tested source for the refusal and the passing run.
3. Move the control to this register as `VERIFIED` with its evidence digest.
   Recheck with the archived receipt. Match the reviewed base, changed paths
   and tested source. Keep earlier records with their original base and evidence.

A missing, expired or wrong-base control cannot authorize a protected change.
An undeclared deletion requires approval or restoration. For evidence findings,
repeat actual native qualification and retain the original reports.

## Run the review

The JUnit gate is an explicit selection. Ordinary component and governance
runs give their own verdicts. For a test-change review, supply the full Git SHA
or set `ATF_TEST_CHANGE_BASE_REF` in CI. A checkout without the Git history needed
for that base fails the selected review.

Before compiling, check the literal base and exact changed paths. Confirm
the gate selection for the refusal and the declared selection for the pass.

<details>
<summary><strong>Run the selected JUnit gate and governance checks</strong></summary>

```powershell
$base = '<full ancestor Git SHA>'
$archive = '<absolute path to the external evidence directory>'
$stamp = '<scope stamp printed by the Governance Kit>'
mvn -B -ntp -pl atf-governance -am -DskipTests install

$gate = 'com.atf.governance.ProtectedTestChangesIT'
$tests = @(
    $gate
    'com.atf.governance.DocumentationRulesTest'
    'com.atf.governance.GovernanceRulesTest'
    'com.atf.governance.documentation.TestingDocumentationRulesTest'
)
mvn -B -ntp -pl atf-governance "-Dtest=$($tests -join ',')" "-Datf.governance.testChanges.baseRef=$base" "-Datf.governance.testChanges.evidenceDirectory=$archive" "-Datf.governance.testChanges.runStamp=$stamp" test
```

The [producer command contract](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/README.md)
defines scope preparation and receipt recording.

The first command prepares the local reactor dependencies. For the refusal,
withhold the `ACTIVE` entry in the isolated worktree and set `$tests = @($gate)`
before running the second command. The original gate XML
must report `TEST-CHANGE-REQUIRED` with the actual protected path and base.

Restore the entry and retain the original XML for every selected class in the
passing run. The selection covers the changed testing-documentation rules
and their existing native governance checks.

</details>

## Control lifecycle

| State | What it records | Next decision |
|---|---|---|
| `DRAFT` | Original review base, exact paths and native selection | Obtain the original refusal and repair evidence |
| `ACTIVE` | Current approval held by its feedback owner | Review the immutable base and confirm the exact diff |
| `VERIFIED` | Qualified receipt bound to the reviewed scope | Verify the receipt digest and original runner results |

To qualify a historical scope, restore it in an isolated worktree and obtain explicit owner approval for its `ACTIVE` declaration.
A later change needs its own base and approval.
## Verified controls

The archived refusal and repaired pass cover each exact Git scope.

| Control | Tested Git commit | Receipt |
|---|---|---|
| F-080-EN-ADMISSION | [4c0909a70349](https://github.com/crististefanita/atf_j8/tree/4c0909a70349572293aaff2449e525b64494fa7f) | `d8ce9b06689b` |
| F-080-RO-ADMISSION | [08e7db56bbce](https://github.com/crististefanita/atf_j8/tree/08e7db56bbce0578b3cba008c685b580c3d58c0e) | `5858a6b4b9e3` |
| F-080-EN-OWNERS | [141ff27688d8](https://github.com/crististefanita/atf_j8/tree/141ff27688d877022e0eb8597d6330f3fc94f65b) | `d2ce37f382fc` |
| F-080-RO-OWNERS | [c5fcf107b529](https://github.com/crististefanita/atf_j8/tree/c5fcf107b5291a272f4d9deb3399e23d159ce9f3) | `171fb88ed3ed` |

Open `receipts/<evidenceSha256>/receipt.properties` in the external evidence archive.
It identifies `scope.properties` and the original `rejected-*.xml` and `passing-*.xml` reports.
Use the full digest in the register below. Each tested commit links to
the source used for both runs.

<details>
<summary><strong>Surefire refusal and repair receipts</strong></summary>

```yaml
testChanges:
  - id: F-080-EN-ADMISSION
    status: VERIFIED
    evidenceSha256: d8ce9b06689bfc83b4e1b7ac61c481e1e08f185520f65b17dbc0fbedc71a2f68
    base: d84fd8c73ccafbba6d7c74a5b5d2534530f62814
    expires: 2027-01-03
    reason: Bind evidence admission, guide inventory and diagram limits to the exact changed governance sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
  - id: F-080-RO-ADMISSION
    status: VERIFIED
    evidenceSha256: 5858a6b4b9e397be36971d1f45cd4c20245e6a48ac2eb4818ee20a8ac8355a58
    base: 3d12bd998998265edf022f7957d525e05c4b4573
    expires: 2027-01-03
    reason: Bind evidence admission, guide inventory and diagram limits to the exact changed governance sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
  - id: F-080-EN-OWNERS
    status: VERIFIED
    evidenceSha256: d2ce37f382fc3d5459326fee5abdcbb5ef462885b5eeef6cb1bd27a9ae38ebfd
    base: 4c0909a70349572293aaff2449e525b64494fa7f
    expires: 2027-01-03
    reason: Retire producer-owned fixtures and expose a separate native report destination.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    allowDelete: true
    paths:
      - atf-governance/pom.xml
      - atf-governance/src/main/java/com/atf/governance/GovernanceOwnershipRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/evidence/HistoricalEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DiagramSupportRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java
      - atf-governance/src/test/resources/governance/producer-owned-tests.tsv
  - id: F-080-RO-OWNERS
    status: VERIFIED
    evidenceSha256: 171fb88ed3edfb56b578c00c50824fe2927f76a9f2124dceb038ce811fa3f5ab
    base: 08e7db56bbce0578b3cba008c685b580c3d58c0e
    expires: 2027-01-03
    reason: Retire producer-owned fixtures and expose a separate native report destination.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    allowDelete: true
    paths:
      - atf-governance/pom.xml
      - atf-governance/src/main/java/com/atf/governance/GovernanceOwnershipRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/evidence/HistoricalEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DiagramSupportRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java
      - atf-governance/src/test/resources/governance/producer-owned-tests.tsv
```

</details>

The two editions share this register. Each control identifies the exact base
and external receipt of its own edition.

<details>
<summary><strong>Qualified native evidence from initial adoption</strong></summary>

```yaml
testChanges:
  - id: F-079-EN-G12-CURRENT
    status: VERIFIED
    base: d68e129e4759efce371f88c4402034fc89f6f20c
    expires: 2027-01-03
    reason: Wire the shared protected test-change gate and preserve localized governance paired with engine-neutral Shop component proof.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: 4f83bf8d7ab4fdba2a2cd59911f3562e3753c6a5fc262c2d6a4b2b7d39768424
    paths:
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - lib/library-provenance.json
      - pom.xml
  - id: F-079-RO-G12-CURRENT
    status: VERIFIED
    base: bcda856ffafdc02d6000cf14bf8596dd1881e45e
    expires: 2027-01-03
    reason: Wire the shared protected test-change gate and preserve localized governance paired with engine-neutral Shop component proof.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: ba037d464ea4ec395cfcfe715d00a527601d847bc630a75de668dab7bc2a0df6
    paths:
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - lib/library-provenance.json
      - pom.xml
```

</details>
