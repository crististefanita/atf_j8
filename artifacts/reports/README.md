# Accepted Extent reports

<a id="shop-pliers-20261209"></a>

## Six Shop scenarios on Playwright and Selenium

The December 9, 2026 cohort passed 6/6 on each engine at revision `a882c8b`. The isolated Toolshop Sprint 5 deployment used in-stock Pliers, a quantity of two and a fresh synthetic account for each run. The [manifest](shop-pliers-20261209/manifest.json) binds the original files, revision and execution inputs.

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
