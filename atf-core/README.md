# Core

Configuration, immutable comparisons and neutral evidence ports. No browser, JUnit runner or renderer is required by its runtime.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Settings["Settings"] -->|admitted by| Capture["Capture once"]
    Capture -->|produces| Values["Typed values"]
    Values -->|configure| Consumers["Consumer modules"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Arrows show settings becoming validated, immutable values for consumers.
- Invalid configuration fails before browser acquisition.
- This module supplies no browser, runner or renderer.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/core/RunConfiguration.java); [Verification](src/test/java/com/atf/core/ConfigurationTest.java).

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/core/RunConfiguration.java) | Captures validated, immutable settings before resources are acquired |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>
