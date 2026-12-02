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

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>
