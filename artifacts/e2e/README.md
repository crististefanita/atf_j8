# Accepted Extent reports

<a id="read-shop-report"></a>

## How to read a Shop report

Download the Extent report from the [Shop results](#shop-pliers-flow-parity) and open it in your browser. Find the scenario by title.

- **Actions.** Follow the browser steps from setup to the test body. Locate the first failed event when a run is interrupted.
- **Validations.** Compare expected and observed values for each assertion. The single UI-only flow groups its comparisons in one validation.
- **API evidence.** In scenarios with API checks, read the browser request, response and the comparisons made on them.
- **Verdict.** Match the scenario to its entry in JUnit XML. Audit JSON preserves the ordered steps and comparisons for independent inspection.

<a id="shop-pliers-flow-parity"></a>

## Shop flow qualification

The six scenarios passed on each engine. Purchases used two in-stock Pliers and the account scenarios used fresh synthetic accounts. The source of each run was verified.

[Run manifest](shop-pliers-flow-parity/manifest.json)

| Engine | Extent | Native result | Audit and timing |
| --- | --- | --- | --- |
| Playwright | [Extent](shop-pliers-flow-parity/playwright/extent-report.html) | [JUnit XML](shop-pliers-flow-parity/playwright/TEST-junit-jupiter.xml) | [Audit JSON](shop-pliers-flow-parity/playwright/audit.json) · [Lifecycle](shop-pliers-flow-parity/playwright/lifecycle.json) |
| Selenium | [Extent](shop-pliers-flow-parity/selenium/extent-report.html) | [JUnit XML](shop-pliers-flow-parity/selenium/TEST-junit-jupiter.xml) | [Audit JSON](shop-pliers-flow-parity/selenium/audit.json) · [Lifecycle](shop-pliers-flow-parity/selenium/lifecycle.json) |

<a id="shop-pliers-20261209"></a>

## Six Shop scenarios on Playwright and Selenium

The December 9, 2026 cohort passed 6/6 on each engine at revision `a882c8b`. Runs used two in-stock Pliers and a fresh synthetic account in the isolated Toolshop Sprint 5 deployment.

The [manifest](shop-pliers-20261209/manifest.json) binds the original files, revision and execution inputs.

| Engine | Extent report | Comparisons | Native result |
| --- | --- | --- | --- |
| Playwright | [Extent](shop-pliers-20261209/playwright/extent-report.html) | [Audit](shop-pliers-20261209/playwright/audit.json) | [6/6](shop-pliers-20261209/playwright/TEST-junit-jupiter.xml) |
| Selenium | [Extent](shop-pliers-20261209/selenium/extent-report.html) | [Audit](shop-pliers-20261209/selenium/audit.json) | [6/6](shop-pliers-20261209/selenium/TEST-junit-jupiter.xml) |

Retained cohort **20261203-082131** was captured against revision `2395ba2`. For a current qualification, follow the [test strategy](../../docs/testing/README.md) and [results guide](../../docs/testing/Results.md).

The same six existing methods passed on both real engines through one native selection per engine. Each HTML is the engine's complete original report, with scenario navigation and independent outcomes.

| Engine | Original report |
|---|---|
| Playwright | [Extent](playwright/extent-report.html#test-view) |
| Selenium | [Extent](selenium/extent-report.html#test-view) |

| Existing method |
|---|
| `com.atf.shop.ui.CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage` |
| `com.atf.shop.ui.ShopAuthenticatedUiIT#existingAccountCanCompletePurchase` |
| `com.atf.shop.ui.ShopNewAccountUiIT#newAccountCanCompletePurchase` |
| `com.atf.shop.ui.ShopPurchaseUiIT#configuredGuestCanCompletePurchase` |
| `com.atf.shop.ui.ShopSingleFlowUiIT#configuredGuestCompletesOneUiOnlyFlow` |
| `com.atf.shop.ui.ShopUiOnlyPurchaseUiIT#configuredGuestCanCompletePurchaseWithUiEvidenceOnly` |

Publication requires complete native framework results for both editions, with no failures, errors or skipped tests.

Every scenario was reviewed in TAB MCP at 1100 px, with all UI/API comparisons and Actions rows reconciled against the original audit.

Framework qualification and report review remain distinct evidence.

Execution used prepared browser caches and an explicit 60-second UI observation budget. Acquisition, preparation, release and report-session costs are measured separately.

Public-demo availability and host contention remain limits; this selection does not establish universal performance or other viewports.

The two original reports are published here. Native XML, audit data, timings, viewport captures and review receipts remain in the external execution dossier. [Ownership and retention](../README.md).
