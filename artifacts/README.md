# Refactoring evidence

| Run | Extent original |
|---|---|
| Before | [Shop guest purchase](before/extent-report.html#test-view) |
| After | [Shop guest purchase](after/extent-report.html#test-view) |

Both runs use Playwright and purchase two Pliers. Each folder keeps the original Extent, audit, Surefire XML and execution receipt.

RAG compares the ordered checkpoints, authored expectations and observed HTTP statuses.

[Run and compare evidence](../docs/RAG.md#report-evidence) · [Library verification](../lib/README.md)

<a id="shop-shared-pliers"></a>

## Pliers on both engines

One ToolShop instance, one product and a fresh account per engine. The manifest connects all 12 verdicts to the original files and producing source. [Run manifest](https://github.com/crististefanita/atf_j8/blob/3e0185cddb6b8b64bbdcb5eb520197dc73a558d2/manifest.json)

<a id="shop-pliers-driver-trace"></a>

## Pliers and browser shutdown

[Run manifest](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/manifest.json) · [Playwright driver traces](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/playwright-close.json)

<a id="browser-release-component"></a>

## Browser release at component level

Local browsers measure each release phase. The forced-close probe holds graceful shutdown open in the bundled Playwright driver, then checks process exit and profile removal. The manifest connects the native verdicts and JUnit lifecycle samples to the producing source.

[Component manifest](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/manifest.json) · [Phase measurements](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/observations.json) · [Native forced-close result](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/TEST-com.atf.playwright.PlaywrightShutdownBrowserComponentIT.xml)
