# Playwright

This provider owns Playwright, Chromium, context and page resources. SDK types remain package-local behind UiEngine.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Action["Click or fill"] -->|locates| Match["First CSS match"]
    Match -->|checks| Ready["SDK actionability"]
    Ready -->|acts in| Browser["Chromium"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- Playwright uses the first CSS match. The SDK waits for the conditions required by click or fill.
- The adapter acquires and releases the runtime, browser, context and page.
- After the action, the scenario waits for application state and makes the comparison.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/playwright/PlaywrightProvider.java); [Verification](src/test/java/com/atf/playwright/ProviderTest.java).

</details>

<a id="ui-provider-behavior"></a>

## UI adapter behavior

Start with the [shared catalog](../atf-ui/README.md#ui-interactions). Use the [product search](../atf-ui/README.md#ui-catalog-example) for click and result checking or the [native selection](../atf-ui/README.md#ui-select-example) for choosing by label.

| Operation | Browser behavior |
|---|---|
| Navigation | Waits for `DOMContentLoaded`. Use a DOM observation to check when the application is ready. |
| Click and fill | Playwright waits for the actionability required by the operation on the first CSS match. |
| Read and select | Text waits for visibility. Selection uses the option’s visible label. A DOM snapshot can show an absent first match. |

When an action succeeds while the UI is still updating, wait on a state observation. For an ambiguous target, check the match count and narrow the selector.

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

Passive event dispatch uses a browser-scoped CDP read, independent of the JavaScript context destroyed during navigation.

Page capture becomes active once both CDP sessions are ready. If startup fails, the adapter detaches the page session and leaves capture available for a later attempt.

A component control rejects page evaluation and verifies one-time session release.

The provider reads completed responses from a bounded durable CDP buffer through the [Network contract](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable). It avoids synchronous body waits inside response callbacks.

Missing buffers remain explicit capture gaps; no replacement login reconstructs the original exchange. Component controls cover retention, redaction and rejected reads.

URL reads first dispatch queued navigation events.

Cached SDK metadata cannot keep a wait on the old route; a component control verifies that transition without evaluating the page JavaScript context.

A DOM read invalidated by navigation returns an absent observation once. The existing caller-owned budget may observe again; no action is replayed.

Browser closure and unrelated evaluation failures propagate unchanged, as the [navigation controls](src/test/java/com/atf/playwright/NavigationTrafficTest.java) verify.

JUnit records `context-close`, `browser-close` and `playwright-stop`. Use `DEBUG=pw:browser` to follow the close request, process exit and temporary-directory cleanup within the browser phase.

The [shutdown component](src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java) stalls graceful close in the bundled driver and checks forced exit and profile cleanup. [Component evidence](../artifacts/README.md#browser-release-component)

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
