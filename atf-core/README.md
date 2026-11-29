# Core

Configuration, immutable comparisons and neutral evidence ports. No browser, TestNG runner or renderer is required by its runtime.

```mermaid
flowchart LR
    Settings --> Capture["Capture once"]
    Capture --> Values["Typed values"]
    Values --> Consumers["Consumer modules"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/core/RunConfiguration.java) | Captures validated, immutable settings before resources are acquired |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-core -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

Keep runtime code in main and private verification in test. Configuration is captured before resource acquisition.
