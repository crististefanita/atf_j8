# Playwright

This provider owns Playwright, Chromium, context and page resources. SDK types remain package-local behind UiEngine.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    UI["UI contract"] -->|binds to| Provider["PlaywrightProvider"]
    Provider -->|calls| SDK["Playwright SDK"]
    SDK -->|drives| Browser["Desktop Chromium"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Arrows trace provider acquisition through the SDK to prepared desktop Chromium.
- The provider owns runtime, browser, context and page release.
- SDK operations do not decide whether a business expectation passed.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/playwright/PlaywrightProvider.java); [Verification](src/test/java/com/atf/playwright/ProviderTest.java).

</details>

<a id="ui-provider-behavior"></a>

## UI adapter behavior

Scenarios use the [shared interaction catalog](../atf-ui/README.md#ui-interactions). The adapter below executes those operations in the browser.

| Operation | Browser behavior |
|---|---|
| Navigation | Waits for `DOMContentLoaded`. Use a DOM observation to check when the application is ready. |
| Click and fill | Playwright waits for the actionability required by the operation on the first CSS match. |
| Read and select | Text waits for visibility. Selection uses the option’s visible label. A DOM snapshot can show an absent first match. |

[Adapter implementation](src/main/java/com/atf/playwright/PlaywrightEngine.java).

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/playwright/PlaywrightProvider.java) | Owns Playwright runtime, browser, context and page cleanup |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

Actual request and completion events feed the neutral journal. An unavailable body stays unavailable; no separate request reconstructs it. The [API contract](../atf-api/README.md) separates capture from application validation.

Passive event dispatch uses a browser-scoped CDP read, independent of the JavaScript context destroyed during navigation. A component control rejects page evaluation and verifies one-time session release.

The provider reads completed responses from a bounded durable CDP buffer through the [Network contract](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable). It avoids synchronous body waits inside response callbacks. Missing buffers remain explicit capture gaps; no replacement login reconstructs the original exchange. Component controls cover retention, redaction and rejected reads.

URL reads first dispatch queued navigation events. Cached SDK metadata cannot keep a wait on the old route; a component control verifies that transition without evaluating the page JavaScript context.

A DOM read invalidated by navigation returns an absent observation once. The existing caller-owned budget may observe again; no action is replayed. Browser closure and unrelated evaluation failures propagate unchanged, as the [navigation controls](src/test/java/com/atf/playwright/NavigationTrafficTest.java) verify.

<a id="browser-preparation"></a>

## Prepare the managed browser

The SDK and installed Chromium must belong to the same selected release. Keep
the SDK-selected Node runtime; use an explicit executable only according to
[configuration](../docs/architecture/Configuration.md).

<details>
<summary><strong>One-time preparation — local artifacts and Chromium</strong></summary>

The first command prepares dependencies without executing tests; it is not a
qualification. The second installs the SDK-owned browser. Run from the reactor root.

```powershell
mvn -B -ntp -pl atf-playwright -am '-DskipTests' install
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.microsoft.playwright.CLI' '-Dexec.args=install chromium'
```

Then run the selected layer's verification from [testing strategy](../docs/testing/README.md).

</details>
