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

- Arrows trace WebDriver acquisition from the neutral contract to desktop Chrome.
- The provider owns the driver service, explicit waits and resource release.
- The UI action budget remains separate from the SDK transport read budget used by session creation and quit.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/selenium/SeleniumProvider.java); [Verification](src/test/java/com/atf/selenium/ProviderTest.java).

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

Performance logs and generic CDP commands read the actual Chrome session traffic. No version-specific generated CDP classes or request replay are used. Durations come from CDP timestamps. The [API contract](../atf-api/README.md) preserves the same semantics as Playwright.

The passive Network buffer is bounded and retained outside the renderer to survive navigation. Evidence remains the original browser response; authentication is never replayed to reconstruct a lost body. The [CDP contract](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) explains this preservation.
