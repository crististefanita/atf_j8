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

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/test/java/com/atf/governance/ProjectGovernanceTest.java) | Rejects source, dependency and documentation drift with repair hints |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

Keep runtime code in main and private verification in test. Configuration is captured before resource acquisition.
