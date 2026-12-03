# Governance library — distribution and acceptance

## At a glance

The Governance Kit is consumed as a pinned JAR/POM with an explicit local profile. Native tests verify a violation and its repair against the published API. See the [binary guide](../lib/README.Governance.md).

| Shared mechanism | Local decision | Consumer proof |
|---|---|---|
| Markdown and routes | Language, legend limits and required testing links | [Documentation tests](../atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java) |
| Java and Maven facts | Module direction, SDK ownership and source budgets | [Code checks](../atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java) |
| Inventory and native XML | Source owners, browser engine and report identity | [Evidence admission](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Publication identity | Required rule IDs and native JUnit discovery | [Adoption tests](../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) |

The active publication is `atf.api:atf-governance-kit:1.0.0-g3` with neutral `atf.api:atf-core:1.0.0-c6`. Recorded historical evidence keeps its original versions and hashes.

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

- The [project POM](../pom.xml) declares bootstrap and delivered versions.
- The [integration guide](../lib/README.Governance.md) separates shared mechanisms from local ownership.
- The [shared native reader](https://github.com/crististefanita/atf_j0/blob/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) reconciles Surefire identities, counters and outcomes.
- The [consumer adoption example](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java#L32) exercises a shared rule with an invalid input and its repair.
- The [local admission test](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) applies that pattern to native reports and engine ownership.

</details>

## Boundaries and customization

The [consumer policy](../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) owns the module graph, document inventory and diagnostic budgets. The local adapter keeps the published rule IDs and adds the affected file and the recheck command. The adoption test exercises the same adapter used by the project scan.

## Distribution and portability

The JAR/POM pairs in `lib/` retain transitive dependencies. Maven bootstraps them from project-relative paths. Tests verify the origin and hash of the classes actually loaded.

For parallel consumer runs, use distinct owned Maven local repositories through `-Dmaven.repo.local`. With a shared cache, finish bootstrap before native JVMs start and serialize reinstalls; Windows can lock loaded JARs.

## Verification and limits

The producer qualified g3 with 128 native tests. The consumer discovery guard records three transferred cases and verifies the sealed source and producer report name.

- The producer covers declaration forms, comments and annotation formatting. [Producer spacing tests](https://github.com/crististefanita/atf_j0/blob/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java)
- The consumer checks the selected blank-line policy, file and line diagnostics, and a repaired input. [Consumer spacing tests](../atf-governance/src/test/java/com/atf/governance/JavaSeparationRulesTest.java)

Run the local wrappers for current consumer qualification. Historical receipts retain their original scope, inputs and artifact hashes.

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>
