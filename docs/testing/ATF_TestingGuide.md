# Testing guide

## At a glance

The matrix follows the modules declared in [pom.xml](../../pom.xml). [Test strategy](README.md) · [Retained evidence](../../artifacts/reports/README.md).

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

[Test strategy](README.md) · [Evidence admission](Results.md) · [Test change register](../governance/ATF_Test_Changes_Baseline.md).
