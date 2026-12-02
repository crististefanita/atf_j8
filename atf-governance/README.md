# Governance

Source boundaries, physical artifact hashes and readable documentation are checked with independent negative controls and repair hints.

```mermaid
flowchart LR
    Source["Owned inputs"] --> Rules["Boundary rules"]
    Rules --> Finding["Finding + repair hint"]
    Finding --> Proof["Verified repair"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows trace owned inputs to an exact finding and an independently checked repair.
- Negative controls must name the rule, source and useful repair hint.
- Structural checks do not certify every business claim, translation or rendered diagram.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/governance/BoundaryRules.java); [Verification](src/test/java/com/atf/governance/ProjectGovernanceTest.java).

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/test/java/com/atf/governance/ProjectGovernanceTest.java) | Rejects source, dependency and documentation drift with repair hints |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |
| [Best practices](../docs/BestPractices.md) | Documentation and test authoring standard |
| [Java structure](src/main/java/com/atf/governance/JavaStructureRules.java) and [repair probes](src/test/java/com/atf/governance/JavaSeparationRulesTest.java) | AST physical budgets and declaration separation; comments and literals cannot supply false evidence |
| [Technology controls](src/main/java/com/atf/governance/TechnologyRules.java) | Visible overview, closed technology table and selected declarations |

## Shared library and local policy

Jupiter wrappers retain native discovery. The pinned publication executes common mechanics; [consumer policy](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) declares scope, ownership and budgets.

| Owner | Contract |
|---|---|
| Shared library | Java/XML/Markdown parsing, anchors, graph projection, structure and explicit admission |
| Local adapters | Package identities, module graph, legend budgets, languages and stable hints |
| Native tests | Existing identities, negative/repaired controls and loaded-JAR qualification |
| Application and RAG | Scenarios, business authority and retained evidence provenance |

Empty required scope, missing files and omitted rules are refused. The [library guide](../docs/ATF_Governance_Library.md) explains the publication boundary; [adoption controls](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verify the actual loaded pair.

## Acceptance boundary

Retained browser evidence remains historical. The changed root POM and publication catalog invalidate current-source acceptance: the gate explicitly requires `RAG-STALE` for `pom.xml` while preserving original bytes. Library qualification and the EN/RO audit do not constitute a new browser execution.

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>
