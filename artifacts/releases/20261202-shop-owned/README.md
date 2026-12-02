# Shop-owned scenario qualification

The same six JUnit methods executed from atf-shop on each real engine. Each link opens original HTML; adjacent audit.json and native-results.xml preserve comparisons and execution identity.

| Scenario | Playwright | Selenium |
|---|---|---|
| Catalog identity | [HTML](playwright/CatalogUiIT/extent-report.html) | [HTML](selenium/CatalogUiIT/extent-report.html) |
| Guest · UI + API | [HTML](playwright/ShopPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopPurchaseUiIT/extent-report.html) |
| Guest · UI only | [HTML](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |
| Guest · one UI checkpoint | [HTML](playwright/ShopSingleFlowUiIT/extent-report.html) | [HTML](selenium/ShopSingleFlowUiIT/extent-report.html) |
| New customer · UI + API | [HTML](playwright/ShopNewAccountUiIT/extent-report.html) | [HTML](selenium/ShopNewAccountUiIT/extent-report.html) |
| Existing customer · UI + API | [HTML](playwright/ShopAuthenticatedUiIT/extent-report.html) | [HTML](selenium/ShopAuthenticatedUiIT/extent-report.html) |

In Tests, open the scenario and THEN nodes. Compare Expected, Actual and Result; open actions, capture and API exchanges under the same checkpoint.

The 1100 px TAB MCP review covers every action and comparison in the twelve original reports. Actions columns fit without horizontal scrolling. Repeated indentation remains a readability limit; functional outcome and rendering quality are distinct conclusions.

<details>
<summary>Qualification limits</summary>

- Both engines use an explicit 60-second observation budget.
- The initial Selenium selection stopped before registration submission: the address did not populate within 20 seconds.
- Diagnostics were preserved separately and inspected in TAB MCP before one controlled rerun; code and assertions did not change.
- The public demo may reset its data. These results describe the retained execution.

</details>

[The manifest](release.json) and [rendering review](render-review.json) identify execution. [The report catalog](../../reports/README.md) routes to current verification, the EN/RO audit and cited assessment. That review does not rewrite historical proof.
