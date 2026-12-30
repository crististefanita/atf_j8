# Selenium

This provider owns ChromeDriver and its browser session. Selenium Manager resolves a driver when no explicit executable is supplied.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Selenium click and fill
    accDescr: Selenium locates the first CSS match and checks its readiness before acting in Chrome.
    Action["Click or fill"] -->|locates| Match["First CSS match"]
    Match -->|checks| Ready["Explicit wait"]
    Ready -->|acts in| Browser["Chrome"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- WebDriver uses the first CSS match. The wait checks visibility and enablement. Filling also requires an editable input.
- The adapter owns the driver and its temporary profile.
- Release measures `webdriver-quit` for the session and service, then `profile-cleanup` for the profile.
- The UI action timeout is separate from the driver transport.
- After the action, the scenario waits for application state and makes the comparison.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/selenium/SeleniumProvider.java) · [Provider test](src/test/java/com/atf/selenium/ProviderTest.java) · [Browser release evidence](../artifacts/README.md#browser-release-component)

</details>

<a id="ui-provider-behavior"></a>

## UI adapter behavior

Start with the [shared catalog](../atf-ui/README.md#ui-interactions). Use the [product search](../atf-ui/README.md#ui-catalog-example) for click and result checking or the [native selection](../atf-ui/README.md#ui-select-example) for choosing by label.

| Operation | Browser behavior |
|---|---|
| Navigation | WebDriver opens the URI. Use a DOM observation to check application readiness. |
| Click and fill | Explicit waits check visibility and enablement. Filling also requires an editable input. |
| Read and select | Text waits for visibility and native selection uses the option’s visible label. A DOM snapshot inspects the first match. |

When an element remains hidden or disabled, check the state the scenario is waiting for. If WebDriver finds the element but click fails, inspect what is covering the target.

[Adapter implementation](src/main/java/com/atf/selenium/SeleniumEngine.java).

## Ownership

On Windows, the provider passes ChromeDriver an explicit profile inside the private session workspace. The provider enables graceful browser shutdown over a local debugging pipe.

Graceful shutdown requires [ChromeDriver 136 or later](https://developer.chrome.com/docs/chromedriver/downloads).

Headless Chrome on Windows receives the configured desktop viewport directly through CDP.

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/selenium/SeleniumProvider.java) | Owns WebDriver startup, explicit waits and browser release |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

On Windows, the [profile-lock test on main](https://github.com/crististefanita/atf_j8/blob/main/atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java) checks Selenium profile cleanup under a sharing lock. See the [phase measurements](../docs/testing/Performance.md#read-the-timing-record).

For a Windows Selenium selection, the [qualification limits](../docs/testing/Performance.md#qualification-limits) distinguish report publication time from browser release time. The [selection evidence rule](../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) checks the engine and invocation measurements in the original report.

The [release test](src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java) checks both phases and verifies that a second close preserves the measurements. Read the [original component evidence](../artifacts/README.md#browser-release-component).

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

### Passive capture

- **Input.** Performance logs and generic CDP commands read the actual Chrome session. CDP timestamps supply durations through the shared [API contract](../atf-api/README.md).
- **Startup.** Drain the performance log before exposing capture. On failure, disable capture and preserve the original cause.
- **Body.** The bounded [CDP Network buffer](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) survives renderer navigation. Keep the original response and report unavailable bodies as capture gaps.
