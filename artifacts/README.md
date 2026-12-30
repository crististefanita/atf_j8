# Refactoring evidence

| Run | Extent original |
|---|---|
| Before | [Shop guest purchase](before/extent-report.html#test-view) |
| After | [Shop guest purchase](after/extent-report.html#test-view) |

Both runs use Playwright and purchase two Pliers. Each folder keeps the original Extent, audit, Surefire XML and execution receipt.

RAG compares the ordered checkpoints, authored expectations and observed HTTP statuses.

[Run and compare evidence](../docs/RAG.md#report-evidence) · [Library verification](../lib/README.md)

<a id="shop-original-run"></a>

The [original F-078 run](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json) keeps the native results and reports for both engines.

<a id="shop-shared-pliers"></a>

## Pliers on both engines

One ToolShop instance, one product and a fresh account per engine. The manifest connects all 12 verdicts to the original files and producing source. [Run manifest](https://github.com/crististefanita/atf_j8/blob/3e0185cddb6b8b64bbdcb5eb520197dc73a558d2/manifest.json)

<a id="shop-pliers-driver-trace"></a>

## Pliers and browser shutdown

[Run manifest](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/manifest.json) · [Playwright driver traces](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/playwright-close.json)

<a id="browser-release-component"></a>

## Browser release at component level

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Browser release evidence
    accDescr: The manifest relates the measured phases and the forced-close verdict to the browser release run.
    Release["Browser release"] -->|times| Phases["Phase samples"]
    Release -->|tests| Forced["Forced close"]
    Phases -->|indexed by| Manifest["Manifest"]
    Forced -->|indexed by| Manifest
```

<details>
<summary><strong>Legend — what the evidence proves</strong></summary>

- **Phase samples.** Local browsers time each release phase. JUnit retains the lifecycle measurements.
- **Forced close.** The probe holds graceful shutdown open in the bundled Playwright driver, then checks process exit and profile removal.
- **Manifest.** Links the native verdicts and lifecycle samples to the producing source.

</details>

<details>
<summary><strong>References — run evidence and test source</strong></summary>

- [Component manifest](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/manifest.json) · [Phase measurements](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/observations.json)
- [Shutdown component test](../atf-playwright/src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java) · [Native forced-close result](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/TEST-com.atf.playwright.PlaywrightShutdownBrowserComponentIT.xml)

</details>

<a id="shop-checkpoint-parity"></a>

## Shop checkpoint parity

In the cohort archived at revision `97883c929`, both engines passed all six Shop cases against the same checkpoint and API contract. [Native receipts](shop-checkpoint-parity/manifest.json)
