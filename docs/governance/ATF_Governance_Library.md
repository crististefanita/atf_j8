# Governance library — distribution and acceptance

## At a glance

The Governance Kit is consumed as a pinned JAR/POM with an explicit local profile. Native tests verify a violation and its repair against the published API. See the [binary guide](../../lib/README.Governance.md).

| Shared mechanism | Local decision | Consumer proof |
|---|---|---|
| Markdown, feedback and identity rules | Language, legend limits, pending feedback format and published names | [Project checks](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |
| Markdown evidence tables | Visible headers, tracked operations and permitted test roots | [Testing guide checks](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) |
| Java source, Maven and copy detection | Required source sets, module direction and SDK ownership | [Ownership tests](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java) |
| Java test declarations | Shop scenario identities and one test source for both engines | [Scenario alignment](../../atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java) |
| Inventory and native XML | Source owners, browser engine and report identity | [Evidence admission](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Test-change control | Protected paths, governed tests and owner register | [JUnit gate](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java) · [Test-change register](ATF_Test_Changes_Baseline.md) |
| Publication identity | Loaded Governance Kit and Extent JAR/POM pairs | [Kit adoption](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) · [Extent pair](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |

The active publication is `atf.api:atf-governance-kit:1.0.0-g12` with neutral `atf.api:atf-core:1.0.0-c6`. Recorded historical evidence keeps its original versions and hashes.

## Verification flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Policy["Local profile"] -->|configures| Scan["Governance Kit<br/>shared rules"]
    Input["Explicit inventory"] -->|supplies| Scan
    Scan -->|explains| Finding["Findings + hints"]
    Finding -->|informs| Wrapper["Local JUnit wrapper"]
    Wrapper -->|verifies| Verdict["Verdict + evidence"]
```

<details>
<summary><strong>Legend — responsibilities and result</strong></summary>

- Inventory supplies the reviewed files.
- The project profile sets scope and limits.
- Native tests verify the finding and its repair.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

- The [project POM](../../pom.xml) declares bootstrap and delivered versions.
- The [integration guide](../../lib/README.Governance.md) separates shared mechanisms from local ownership.
- The [shared native reader](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) reconciles Surefire identities, counters and outcomes.
- The [consumer adoption example](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java#L32) exercises a shared rule with an invalid input and its repair.
- The [local test-change register](ATF_Test_Changes_Baseline.md) applies this project's protected paths and native testing-documentation proof. The [reference register](https://github.com/crististefanita/atf_j1/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) connects owner feedback, exact Git paths and native proof. [Producer feedback](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) · [Local feedback](../feedback/README.md)
- The [producer evidence cases](https://github.com/crististefanita/atf_j0/blob/1b69c44033ad642e1c1a554c6c121e2d8135be9f/atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java) cover pinned Git files and exact catalog inventories.
- The [local admission test](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) applies that pattern to native reports and engine ownership.

</details>

## Boundaries and customization

The [consumer policy](../../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) owns the module graph and diagnostic budgets. The [Shop evidence policy](../../atf-governance/contracts/shop/evidence-contract.json) owns the selected scenario identities and their cross-engine proof. Native tests exercise the published mechanisms against these local decisions.

The producer tests Java annotation resolution and XML parser behavior. The Shop wrapper checks the six selected methods and the engine stamp. Evidence admission requires exactly one `ui.engine` occurrence in the document, directly owned by the original suite.

Native tests invoke the shared rules directly for feedback, naming and copied-source ownership. Source and artifact fingerprints use the same published inventory mechanism. The local decisions specify approved files, Extent cohort membership and the evidence required for each Shop scenario.

| Feedback scope | Owner | Closure evidence |
|---|---|---|
| Reusable rule or tool report defect | Governance Kit producer | Minimal violation and repair, preserved rule ID, qualified JAR/POM |
| Project policy or adoption | This project | Source-bound local test, negative case, repair and both documentation editions |

Use the [producer feedback register](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) for shared mechanisms. Include the native rule ID, affected file or report, and the expected finding. In this project, keep the actionable adoption work in [active feedback](../feedback/README.md).

Accept a new publication after producer qualification, loaded-binary verification and consumer tests. Recheck local policies on the current source, including the negative case and its repair.

The evidence review reads each native suite once. The shared reader returns original counters, test outcomes and repeated properties. The local wrapper requires one engine label and checks the named scenario against its execution contract.

## Distribution and portability

The JAR/POM pairs in `lib/` retain transitive dependencies. Maven bootstraps them from project-relative paths. Tests verify the origin and hash of the classes actually loaded.

For parallel consumer runs, use distinct owned Maven local repositories through `-Dmaven.repo.local`. With a shared cache, finish bootstrap before native JVMs start and serialize reinstalls; Windows can lock loaded JARs.

## Verification and limits

The published pair includes shared documentation, Java and evidence rules. Its receipt records the exact binary, sealed inputs and case identities from the original Surefire reports.

- The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) links each retired consumer test to its qualified producer case.
- The [adoption test](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) checks the source seal, the producer cases, the loaded JAR and local discovery.

- `MavenSourceOwnership` checks conventional Java source roots in the modules declared directly in the Maven reactor. The local test keeps module order, package paths and SDK boundaries. [Source ownership check](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

- The producer covers declaration forms, comments and annotation formatting. [Producer spacing tests](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java)
- The consumer checks the selected blank-line policy, file and line diagnostics, and a repaired input in its source boundary test. [Consumer boundary checks](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

Run the local wrappers for current consumer qualification. Historical receipts retain their original scope, inputs and artifact hashes.

For static analysis, preserve the original XML, pinned tool version and selected source files. The shared reader validates report coverage against that inventory. [Published analyzer reader](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeAnalyzerReports.java)

- Treat missing files as a failed review, even when the analyzer reports zero findings.
- Rerun the affected module’s component tests. Keep their results and the analyzer receipt as separate evidence.
- Review shared Checkstyle findings by rule and module before making a rule blocking. [Published quality profile](https://github.com/crististefanita/atf_j0/blob/c3a0986fdf98ea27303ec6061aa634d65503bd33/atf-governance-kit/toolkit/README.md#profiles-and-native-checks)

The optional published Node reader cross-checks Surefire identities and numerical results. The Java admission gate verifies direct suite ownership, exact counter text and browser engine evidence. Record the tool version, report scope and result when using the independent check. [Producer tool contract](https://github.com/crististefanita/atf_j0/blob/db44704c/atf-governance-kit/toolkit/README.md)

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>
