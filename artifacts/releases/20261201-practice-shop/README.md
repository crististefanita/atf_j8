# Practice Shop qualification

Six named JUnit methods executed on each real engine. Each link opens original HTML; adjacent audit.json and native-results.xml preserve comparisons and execution identity.

| Scenario | Playwright | Selenium |
|---|---|---|
| Catalog identity | [HTML](playwright/CatalogUiIT/extent-report.html) | [HTML](selenium/CatalogUiIT/extent-report.html) |
| Guest · UI + API | [HTML](playwright/ShopPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopPurchaseUiIT/extent-report.html) |
| Guest · UI only | [HTML](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |
| Guest · one UI checkpoint | [HTML](playwright/ShopSingleFlowUiIT/extent-report.html) | [HTML](selenium/ShopSingleFlowUiIT/extent-report.html) |
| New customer · UI + API | [HTML](playwright/ShopNewAccountUiIT/extent-report.html) | [HTML](selenium/ShopNewAccountUiIT/extent-report.html) |
| Existing customer · UI + API | [HTML](playwright/ShopAuthenticatedUiIT/extent-report.html) | [HTML](selenium/ShopAuthenticatedUiIT/extent-report.html) |

In Tests, open the scenario and THEN nodes. Compare Expected, Actual and Result; open actions, capture and API exchanges under the same checkpoint.

The 1100 px review is partial: the published library’s Actions table still has internal scrolling. Functional outcome and rendering quality are distinct conclusions. The public demo may reset its data; these results describe the retained execution.

[Manifest](release.json), [rendering review](render-review.json), [documentation pair](documentation-parity.json) and [cited assessment](quality-review.json) bound the evidence.

The Playwright execution uses an explicit 60 s UI budget override; Selenium uses the 20 s project default. [Playwright execution](playwright/execution.json) and [Selenium execution](selenium/execution.json) retain the actual commits; native XML properties retain the applied settings.

[Component and governance verification](verification/README.md) is separate from application acceptance.
