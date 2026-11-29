# Selenium

This provider owns ChromeDriver and its browser session. Selenium Manager resolves a driver when no explicit executable is supplied.

```mermaid
flowchart LR
    UI["UI contract"] --> Provider["SeleniumProvider"]
    Provider --> Driver["ChromeDriver"]
    Driver --> Browser["Desktop Chrome"]
```

<details>
<summary>Legend — ownership and proof</summary>

Arrows describe this owner’s calls or evidence. Native component checks protect its local contract; real browser acceptance is selected independently.

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/selenium/SeleniumProvider.java) | Owns WebDriver startup, explicit waits and browser release |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

Keep runtime code in main and private verification in test. Configuration is captured before resource acquisition.
