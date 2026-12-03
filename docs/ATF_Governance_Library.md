# Governance library — distribution and acceptance

## At a glance

The shared library separates mechanism from policy: maintain an algorithm fix once while each project verifies its own requirements. The [binary guide](../lib/README.Governance.md) describes the coordinate and integration.

| Layer | Shared | Local |
|---|---|---|
| Documentation | Structure, style, prose, diagrams and links | Language, inventory and approved exceptions |
| Sources | Lexical models and structural facts | Module graph and application rules |
| Acceptance | Required inputs and actionable diagnostics | JUnit wrappers and suite selection |
| Native XML | Test identities, counters and outcome markers | Engine property and correlation with the audit |
| Distribution | Identified JAR/POM and versioned guide | Integration and loaded-binary verification |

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

- Arrows follow data: inventory and profile enter the algorithm; findings reach the local test.
- The library describes the violation and repair; the wrapper decides the verdict with local requirements.
- The diagram describes governance, rather than application scenario execution.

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

This project consumes the binary and retains native JUnit wrappers. Do not copy library sources or producer tests into the project.

- The profile explicitly declares language and orientation requirements; an absent root must not select a smaller rule set.
- Modules, releases, thresholds and approved exceptions belong to the project. Application rules and evidence authority remain with the consumer.
- A wrapper may add documented checks. It must not drop required rules, hide violations or treat an empty inventory as success.

## Distribution and portability

Reusable mechanisms and authority have separate owners:

| Mechanism | Common execution | Local authority |
|---|---|---|
| Source admission | One admitted Java batch, spacing and namespace facts | Module graph, SDK owners and source budgets |
| Documentation | Shared Markdown projection, diagram support and feedback schema | Labels, priorities, languages and legend limits |
| Evidence identity | Canonical exact inventories and bounded Git reads | Required owners and current versus historical mode |
| Native discovery | Required IDs and loaded publication checks | Existing tests, negative inputs and real repairs |

Compatibility names remain thin facades. Renaming a copied implementation does not make it project policy; the shared ownership guard checks those sources through the same wrapper used by its negative control.

Physical pairs in `lib/` and published POMs retain transitive dependencies. Bootstrap runs from the project root using relative paths; it requires no neighboring checkout or personal directory.

For parallel consumer runs, use distinct owned Maven local repositories through `-Dmaven.repo.local`. With a shared cache, finish bootstrap before native JVMs start and serialize reinstalls; Windows can lock loaded JARs.

| Control | Required evidence | Failure to detect |
|---|---|---|
| Identity | Coordinate and SHA-256 for JAR/POM | Altered pair or wrong version |
| Loading | Class origin and loaded-binary hash | Source class or another cached binary |
| Inputs | Explicit, real, nonempty inventory | Wrong root, missing file, duplicate or escape |
| Coverage | Required IDs and discovered JUnit tests | Omitted rule or empty test selection |
| Compatibility | Bad and repaired fixtures in native wrappers | Changed verdict or lost diagnostic |

## Verification and limits

For release `1.0.0-g2`, each edition passed 110 governance tests and 20 tests from the other reactor modules. The 27 JUnit reports per edition record zero failures, errors or skips. The [GOV-006 measurements](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/evidence/GOV-006/README.md) describe the cost of analyzing the sources in one batch.

| Library release | Producer | Consumer evidence at g3 adoption, per edition |
|---|---|---|
| `1.0.0-g3` | 128 tests; no failures, errors or skips | 110 governance tests + 20 tests in the other reactor modules; 27 original reports |

The 130 adoption-run case identities matched the accepted g2 selection. Documentation and library qualification remain separate from application execution evidence.

- The `JavaSourceFacts.references` projection contains identifiers and member selections; method-reference names require the exposed AST or `codeOnly`.
- The wrapper retains its local rule and negative fixture for the syntax it governs.
- Release `1.0.0-g3` repairs logical identities for package-free annotation fragments. Local wrappers still decide consumer acceptance; the producer's 128 passing tests qualify the shared release separately.

Run local wrappers after installing the distributed pair. A producer report does not count as this project executing its tests.

Historical evidence retains its original inputs and limits. A POM or documentation change requires fresh verification of that scope; recalculating hashes is not reexecution.

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>
