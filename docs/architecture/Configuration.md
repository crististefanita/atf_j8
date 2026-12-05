# Configuration contract

[config/atf.properties](../../config/atf.properties) supplies the immutable configuration captured when the first invocation opens the engine-selection report.

The adapter reloads the settings before each invocation and rejects changes within that selection.

JVM properties override its supported keys. Invalid values fail before acquiring a browser; an unknown ui-prefixed property identifies the misspelled setting.

| Key | Default | Admission |
|---|---|---|
| ui.engine | playwright | playwright / selenium |
| ui.headless | true | true / false |
| ui.timeout.seconds | 20 | 1..300 seconds |
| ui.viewport.width | 1440 | 320..3840 CSS pixels |
| ui.viewport.height | 900 | 200..2160 CSS pixels |
| ui.browser.binary | not set | Optional existing browser file |
| ui.driver.binary | not set | Optional Selenium driver file |
| app.base.url | https://practicesoftwaretesting.com | HTTP(S), without embedded credentials |
| reports.directory | target/atf-reports | Project-relative or explicitly absolute output |

Optional binary keys are absent from the default file. JVM overrides `-Dui.browser.binary` and `-Dui.driver.binary` remain available for explicitly prepared executables.

A missing key and a blank value have the same meaning.

Relative paths resolve from the captured project root. Relative output cannot escape it through parent traversal.

The optional atf.project.root JVM property selects that root explicitly when launching outside its hierarchy.

| Boundary | Budget |
|---|---|
| Playwright launch | Captured UI timeout |
| Selenium service startup and connection establishment | Captured UI timeout |
| Normal UI observations | Captured UI timeout |
| Selenium transport read, including session creation and quit | SDK read budget; independent of the action timeout |
| Shop account preparation over HTTPS | 30 seconds per POST through response body reading |
| Entire setup callback or OS process termination | No whole-callback deadline is claimed |

Each validation captures a complete viewport PNG.
The [Reporting configuration](../../config/atf.yaml) preserves the 240-character preview;
full comparisons reach the library before presentation.

## One admission boundary

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    File["Properties"] -->|enter| Check["Shared validation"]
    Caller["Direct caller"] -->|enters| Check
    Check -->|admits| Browser["Browser allocation"]
```

<details>
<summary><strong>Legend — configuration admission</strong></summary>

- Both inputs validate URLs, binary paths and output paths.
- Relative paths resolve from the captured project root. Allocation starts after validation.

</details>

<details>
<summary><strong>References — validation source</strong></summary>

[Configuration implementation](../../atf-core/src/main/java/com/atf/core/RunConfiguration.java).

</details>

CDP capture and URL refresh calls use the same positive ui.timeout.seconds.

The Playwright SDK and CLI-installed browser must belong to the same release; the [CDP contract](https://playwright.dev/java/docs/api/class-cdpsession#cdp-session-send) documents the explicit limit.

<details>
<summary><strong>Override the engine and existing executables</strong></summary>

```powershell
mvn -B -ntp -Pui '-Dui.engine=selenium' '-Dui.browser.binary=<browser-file>' '-Dui.driver.binary=<driver-file>' verify
```

Keep machine-specific paths in local overrides, never in maintained defaults.

Playwright tests require prepared browser binaries. The provider disables automatic browser installation only for its owned driver process; it does not change the shell environment.

Prepare Chromium with the command in [provider preparation](../../atf-playwright/README.md#browser-preparation), or supply an existing binary explicitly.

```powershell
mvn -B -ntp -Pui '-Dui.engine=playwright' '-Dui.browser.binary=<browser-file>' verify
```

</details>

## Application fixtures

[practice-shop.properties](../../config/practice-shop.properties) separates application fixtures from browser settings. Missing or unknown keys reject preparation before navigation.

| Family | Values | Contract |
|---|---|---|
| shop.api.url | HTTPS API origin | No credentials, query, fragment or service path |
| shop.product.name / shop.quantity | Combination Pliers / 2 | Explicit product and quantity 1..99 |
| shop.payment.method | Cash on Delivery | Only the selected demo method |
| shop.guest.* | Synthetic email and names | Configured test data, no real identities |
| shop.billing.* | Country, postal code, number, street, city and state | Fill after asynchronous lookup settles |
| shop.account.file | config/practice-shop-account.local.properties | Project-relative and Git-ignored; independent of test ordering |

[Explicit preparation](../PracticeShop.md) creates the existing account once. New-account registration remains a UI action in its scenario. No workspace path belongs in maintained defaults.

The public demo may reset its data and invalidate the local account.

Run explicit preparation before qualification. Verify sign-in and retain a stale fixture outside the project before creating a replacement.

Tests never silently recreate the account or replay mutations.
