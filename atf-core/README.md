# Core

Configuration, immutable comparisons and neutral evidence ports. No browser, JUnit runner or renderer is required by its runtime.

```mermaid
flowchart LR
    Settings["Settings"] --> Capture["Capture once"]
    Capture --> Values["Typed values"]
    Values --> Consumers["Consumer modules"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows show settings becoming validated, immutable values for consumers.
- Invalid configuration fails before browser acquisition.
- This module supplies no browser, runner or renderer.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/core/RunConfiguration.java); [Verification](src/test/java/com/atf/core/ConfigurationTest.java).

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
