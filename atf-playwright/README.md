# Playwright

This provider owns Playwright, Chromium, context and page resources. SDK types remain package-local behind UiEngine.

```mermaid
flowchart LR
    UI["UI contract"] --> Provider["PlaywrightProvider"]
    Provider --> SDK["Playwright SDK"]
    SDK --> Browser["Desktop Chromium"]
```

<details>
<summary>Legend — ownership and proof</summary>

- Arrows trace provider acquisition through the SDK to prepared desktop Chromium.
- The provider owns runtime, browser, context and page release.
- SDK operations do not decide whether a business expectation passed.

</details>

<details>
<summary>References — source and proof boundary</summary>

[Implementation](src/main/java/com/atf/playwright/PlaywrightProvider.java); [Verification](src/test/java/com/atf/playwright/ProviderTest.java).

</details>


## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/playwright/PlaywrightProvider.java) | Owns Playwright runtime, browser, context and page cleanup |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary>Run the owner with its required reactor dependencies</summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
```

Use [Testing](../docs/Testing.md) for browser opt-in, initialization and evidence.

</details>

Keep runtime code in main and private verification in test. Configuration is captured before resource acquisition.

Actual request and completion events feed the neutral journal. An unavailable body stays unavailable; no separate request reconstructs it. The [API contract](../atf-api/README.md) separates capture from application validation.

Passive event dispatch uses a browser-scoped CDP read, independent of the JavaScript context destroyed during navigation. A component control rejects page evaluation and verifies one-time session release.

The provider reads each original response when its headers arrive and waits for that response body through the [Playwright response contract](https://playwright.dev/java/docs/api/class-response). It does not defer the body read until a later navigation, replay authentication or silently accept missing capture. Listener cleanup and rejected capture gaps have component controls.
