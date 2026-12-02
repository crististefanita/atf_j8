# Final release — 20261202-175848-final

The same six existing application scenarios passed on both real browser engines. Each original Extent report retains the authored checkpoints, expected/observed comparisons, actions and complete viewport captures.

| Scenario | Playwright | Selenium |
|---|---|---|
| Catalog identity | [Extent](playwright/CatalogUiIT/extent-report.html) | [Extent](selenium/CatalogUiIT/extent-report.html) |
| Existing customer purchase | [Extent](playwright/ShopAuthenticatedUiIT/extent-report.html) | [Extent](selenium/ShopAuthenticatedUiIT/extent-report.html) |
| New customer purchase | [Extent](playwright/ShopNewAccountUiIT/extent-report.html) | [Extent](selenium/ShopNewAccountUiIT/extent-report.html) |
| Guest purchase with UI/API proof | [Extent](playwright/ShopPurchaseUiIT/extent-report.html) | [Extent](selenium/ShopPurchaseUiIT/extent-report.html) |
| Consolidated UI flow | [Extent](playwright/ShopSingleFlowUiIT/extent-report.html) | [Extent](selenium/ShopSingleFlowUiIT/extent-report.html) |
| UI-only purchase | [Extent](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [Extent](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |

| Qualification | Scope |
|---|---|
| Components and governance | 161 passing tests per edition; no failures, errors or skips |
| Application | Six named methods per engine, from the committed execution baseline |
| Rendering | Every report reviewed in TAB MCP at 1100 px; all comparison/action rows reconciled |
| Documentation | Paired EN/RO paths, facts, commands and navigation |

Execution used an explicit 60-second UI observation budget. The project default remains documented in configuration; public-demo availability and startup budgets remain limits.

Only this final cohort is published. Original XML, audit JSON, source pins, rendering measurements and governance receipts stay in the external evidence directory. [Catalog ownership](../../README.md) defines the boundary.
