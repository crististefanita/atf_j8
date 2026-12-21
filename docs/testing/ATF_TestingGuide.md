# Testing guide

## At a glance

The matrix follows the modules declared in [pom.xml](../../pom.xml). [Test strategy](README.md) · [Retained evidence](../../artifacts/README.md).

## Detailed module × test level matrix

✅ marks default coverage for the module. A dash means no declared check at that level.
Read the [native selection declarations](#native-selections) to choose the required proof.

| Module | Unit | Component | Integration | E2E | Main verification boundary |
|---|:---:|:---:|:---:|:---:|---|
| [atf-core](../../atf-core/README.md) | ✅ | ✅ | — | — | Configuration, root-relative paths and preserved failures |
| [atf-api](../../atf-api/README.md) | ✅ | ✅ | ✅ | — | Transport deadlines, redaction and passive evidence |
| [atf-ui](../../atf-ui/README.md) | — | ✅ | — | — | Observations, validation and passive traffic diagnostics |
| [atf-playwright](../../atf-playwright/README.md) | — | ✅ | [Local](#native-selections) | — | Playwright capture, resource release and browser operations |
| [atf-selenium](../../atf-selenium/README.md) | — | ✅ | [Local](#native-selections) | — | Selenium capture, driver ownership and browser operations |
| [atf-reporting](../../atf-reporting/README.md) | — | ✅ | ✅ | — | Extent publisher, audit values and terminal outcomes |
| [atf-junit](../../atf-junit/README.md) | ✅ | ✅ | ✅ | — | Native runner, setup, skip and deferred cleanup |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | ✅ | — | — | — | Order expectations, totals and API evidence rules |
| [atf-shop](../../atf-shop/README.md) | — | ✅ | — | [Shop](#native-selections) | Account and checkout components, deployed purchase journeys |
| [atf-rag](../../atf-rag/README.md) | — | ✅ | — | — | Source scope, byte identity and citation ranges |
| [atf-governance](../../atf-governance/README.md) | ✅ | ✅ | ✅ | — | Ownership, documentation and retained evidence admission |

- `Local` selects browser integration against a controlled page.
- `Shop` selects the application scenarios on one of the two engines.
- The module owns its parameterized checks and fixtures. The runner selection determines which cases execute.

<a id="native-selections"></a>

## Existing selections

| Purpose | Selection | Evidence |
|---|---|---|
| Local contracts | [Default Maven selection](../../pom.xml) | Native module results |
| Browser integration | `*BrowserComponentIT` | [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) · [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) |
| Shop application | [The `ui` profile](../../atf-shop/pom.xml) | Native result, audit and Extent report for the engine |

The [selection check](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) verifies the module inventory and the routes to these declarations.

<a id="ui-operation-proof"></a>

## Map UI operations to proof

- Real-browser components verify provider mechanics on controlled pages and traffic.
- Shop cases verify application wiring and the provider lifecycle.
- Each exposed `UiEngine` operation and `await` appears once in the matrix.

| Operation and source | Component proof | Existing E2E observation | Owner |
|---|---|---|---|
| `navigate`, `click`, `text`, `currentUrl`, `screenshot` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) local-browser controls: local URL, click/text and PNG signature | [Catalog selection](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) exercises the [journey](../../atf-shop/src/main/java/com/atf/shop/flow/ShopJourney.java); [shared actions](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) retain checkpoint screenshots | UI contract; provider mechanics |
| `fill`, `select`, `observe` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) local controls: editable text/date, disabled/read-only refusal and repair, first match and total count | [Registration](../../atf-shop/src/test/java/com/atf/shop/ui/ShopNewAccountUiIT.java) and [checkout](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) use shared controls | UI contract; provider mechanics |
| `captureTraffic`, `trafficMarker`, `trafficSince`, `trafficDiagnosticsSince` — [journal](../../atf-api/src/main/java/com/atf/api/TrafficJournal.java) | [Journal](../../atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java), [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/DurableTrafficTest.java) controls: origin, request-start fence, late/unavailable body and failed request | [UI+API purchase](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) correlates independently expected order evidence and explains capture gaps | API journal; provider capture |
| `await` — [named observation](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) | [UI controls](../../atf-ui/src/test/java/com/atf/ui/UiContractTest.java) and [report controls](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java): timeout, observation exception and interruption | [Sign-in](../../atf-shop/src/test/java/com/atf/shop/ui/ShopAuthenticatedUiIT.java) and purchase preparation wait for declared application states | UI failure semantics; Reporting presentation |
| `description`, `close`, `releasePhases` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) and [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java) verify phase timing and repeated close. [Provider controls](../../atf-selenium/src/test/java/com/atf/selenium/ProviderTest.java) check transport policy. [Jupiter controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java) check cause preservation | [Catalog](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) and [each selected invocation](../../atf-governance/contracts/shop/evidence-contract.json) record engine identity and release timing | Provider resources and Jupiter lifecycle |

The [matrix check](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) flags missing or repeated operations and missing links to component or Shop tests. Its diagnostic names the row, operation and repair.

<details>
<summary><strong>Execution recipe — opt-in local browser components</strong></summary>

- **Playwright.** Set `PLAYWRIGHT_BROWSERS_PATH` to the prepared cache for the selected SDK.
- **Selenium.** Set `ATF_CHROME_BINARY` and `ATF_CHROMEDRIVER_BINARY` to the prepared matching executables. The recipe passes them as public binary properties.

Run the engines separately from the reactor root so the Selenium binary property does not override the Playwright cache.

These local fixtures do not navigate to the application or qualify full provider startup.

```powershell
mvn -B -ntp '-DskipTests' install
mvn -B -ntp -pl atf-selenium `
  '-Dtest=*BrowserComponentIT' `
  "-Dui.browser.binary=$env:ATF_CHROME_BINARY" `
  "-Dui.driver.binary=$env:ATF_CHROMEDRIVER_BINARY" test
mvn -B -ntp -pl atf-playwright '-Dtest=*BrowserComponentIT' test
```

</details>

[Test strategy](README.md) · [Evidence admission](Results.md) · [Test change register](../governance/ATF_Test_Changes_Baseline.md).
