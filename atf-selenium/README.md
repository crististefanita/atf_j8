# Selenium

This provider owns ChromeDriver and its browser session. Selenium Manager resolves a driver when no explicit executable is supplied.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    UI["UI contract"] -->|binds to| Provider["SeleniumProvider"]
    Provider -->|calls| Driver["ChromeDriver"]
    Driver -->|drives| Browser["Desktop Chrome"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Arrows trace WebDriver acquisition from the neutral contract to desktop Chrome.
- The provider owns the driver service, explicit waits and resource release.
- The UI action budget remains separate from the SDK transport read budget used by session creation and quit.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/selenium/SeleniumProvider.java); [Verification](src/test/java/com/atf/selenium/ProviderTest.java).

</details>

<a id="ui-provider-behavior"></a>

## UI adapter behavior

Scenarios use the [shared interaction catalog](../atf-ui/README.md#ui-interactions). The adapter below executes those operations in the browser.

| Operation | Browser behavior |
|---|---|
| Navigation | WebDriver opens the URI. Use a DOM observation to check application readiness. |
| Click and fill | Explicit waits check visibility and enablement. Filling also requires an editable input. |
| Read and select | Text waits for visibility and native selection uses the option’s visible label. A DOM snapshot inspects the first match. |

[Adapter implementation](src/main/java/com/atf/selenium/SeleniumEngine.java).

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/selenium/SeleniumProvider.java) | Owns WebDriver startup, explicit waits and browser release |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

Performance logs and generic CDP commands read the actual Chrome session traffic. No version-specific generated CDP classes or request replay are used. Durations come from CDP timestamps. The [API contract](../atf-api/README.md) preserves the same semantics as Playwright.

The passive Network buffer is bounded and retained outside the renderer to survive navigation. Evidence remains the original browser response; authentication is never replayed to reconstruct a lost body. The [CDP contract](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) explains this preservation.
