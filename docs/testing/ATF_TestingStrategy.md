# ATF testing strategy

[Choose the test level](#choose-test-level) · [Module matrix](#module-test-matrix) · [Native selections](#native-selections) · [UI proof](#ui-operation-proof)

## Scope

The same Practice Shop contract runs through Playwright and Selenium.

The application owns the expected product, order and invoice values. The test runner and reporting library carry the observations and verdict.

<a id="choose-test-level"></a>

## Select the lowest useful level

Choose the smallest level that can observe the failure you need to distinguish.

| Level | What it verifies |
| --- | --- |
| Unit | Configuration and independent business comparisons on fixed inputs. |
| Component | Account readiness, checkout refusals and browser adapters with controlled inputs. |
| Integration | The real Jupiter launcher and reporting lifecycle through recording ports. |
| E2E | Catalog identity and existing purchase flows against the configured Shop. |

Use the [verification map](README.md) to choose the existing cases. Keep the two browser providers on the same expectations.

<details>
<summary><strong>Verification by type of change</strong></summary>

| Changed owner | Required verification | Keep unchanged |
|---|---|---|
| Executable runtime, scenario or public settings | Owner controls and affected existing engine selections | Independent expectations and original failure causes |
| RAG or governance algorithm | Relevant negative/repair probes and framework verification | Original application evidence, when every executable input digest still matches |
| Documentation | Source review, structural controls and the actual paired audit | Technical facts, recipe semantics and EN/RO path correspondence |
| Shared governance publication | Producer proof, loaded JAR, admitted scope and preserved native discovery | Local policy and historical evidence; a changed POM cannot reaccept an old execution |
| Reporting publication | Producer proof, consumer controls and original rendered review | The exact published pair and source-authored audit values |

</details>

<a id="module-test-matrix"></a>

## Detailed module × test level matrix

The matrix follows the modules declared in [pom.xml](../../pom.xml).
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
| `description`, `close`, `releasePhases` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) and [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java) verify phase timing and repeated close. [Provider controls](../../atf-selenium/src/test/java/com/atf/selenium/ProviderTest.java) check transport policy. [Jupiter controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java#L102-L112) check cause preservation | [Catalog](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) and [each selected invocation](../../atf-governance/contracts/shop/evidence-contract.json) record engine identity and release timing | Provider resources and Jupiter lifecycle |

The [matrix check](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) flags missing or repeated operations and missing links to component or Shop tests. Its diagnostic names the row, operation and repair.

<details>
<summary><strong>Execution recipe — opt-in local browser components</strong></summary>

- **Playwright.** Set `PLAYWRIGHT_BROWSERS_PATH` to the prepared cache for the selected SDK.
- **Selenium.** Set `ATF_CHROME_BINARY` and `ATF_CHROMEDRIVER_BINARY` to the matching [Chrome for Testing](https://developer.chrome.com/docs/chromedriver/downloads/version-selection) pair.
- Use a Chrome milestone covered by the reactor's Selenium CDP packages. The recipe passes both executables as public binary properties.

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

## Interpret and retain evidence

`UI_ONLY` compares the visible application state. `UI_API` also correlates the selected browser exchanges with the independent expectations.

Keep the native verdict, original Extent report and same-run audit when qualifying Shop. A local fixture or a standalone report cannot establish public Shop acceptance.

A controlled component check covers its fixture. Each real Shop engine selection supplies its own native result.

Governance checks source, documentation and evidence structure. Review original HTML, audit and native results together, then verify rendering separately.

[Result interpretation](Results.md) · [Retained reports](../../artifacts/README.md) · [Test change register](../governance/ATF_Test_Changes_Baseline.md)
