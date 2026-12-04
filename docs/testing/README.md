# Testing strategy

Verify a contract at the smallest layer that can observe its failure. Components
and governance protect the framework; the existing six shared scenarios observe
the deployed application through Playwright or Selenium.

```mermaid
flowchart LR
    Case["Shared business test"] --> Choice{"ui.engine"}
    Choice --> PW["Playwright"]
    Choice --> SE["Selenium"]
    PW --> Site["Practice Shop"]
    SE --> Site
    Site --> Facts["Observed UI and passive API"]
    Facts --> Verdict["Independent comparisons"]
    Verdict --> Report["Extent evidence"]
```

<details>
<summary><strong>Legend — selection and proof</strong></summary>

- Provider selection changes browser mechanics while preserving the same method and expected values.
- UI-only scenarios own UI proof; UI+API scenarios correlate passive exchanges from that browser.
- Observing a page or completing an action is not acceptance; an independent comparison decides the verdict.

</details>

<details>
<summary><strong>References — selection and lifecycle</strong></summary>

[Application selection](../../atf-governance/contracts/shop/evidence-contract.json); [Native lifecycle controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Scenario contract](../PracticeShop.md).

</details>

## Detailed module × test level matrix

Rows link to the modules declared in the [Maven reactor](../../pom.xml). The [HTML view](ATF_TestingGuide.html) gives each level its own column.

| Module | Default levels | Opt-in levels | Main verification boundary |
|---|---|---|---|
| [atf-core](../../atf-core/README.md) | Unit, Component | — | Configuration, root-relative paths and preserved failures |
| [atf-api](../../atf-api/README.md) | Unit, Component, Integration | — | Transport deadlines, redaction and passive evidence |
| [atf-ui](../../atf-ui/README.md) | Component | — | Observations, validation and passive traffic diagnostics |
| [atf-playwright](../../atf-playwright/README.md) | Component | Integration · local browser | Playwright capture, resource release and browser operations |
| [atf-selenium](../../atf-selenium/README.md) | Component | Integration · local browser | Selenium capture, driver ownership and browser operations |
| [atf-reporting](../../atf-reporting/README.md) | Component, Integration | — | Extent publisher, audit values and terminal outcomes |
| [atf-junit](../../atf-junit/README.md) | Unit, Component, Integration | — | Native runner, setup, skip and deferred cleanup |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | Unit | — | Order expectations, totals and API evidence rules |
| [atf-shop](../../atf-shop/README.md) | Component | E2E · Shop | Account and checkout components, deployed purchase journeys |
| [atf-rag](../../atf-rag/README.md) | Component | — | Source scope, byte identity and citation ranges |
| [atf-governance](../../atf-governance/README.md) | Unit, Component, Integration | — | Ownership, documentation and retained evidence admission |

<details>
<summary>Legend — levels and selections</summary>

- `—` — the module declares no check for that selection.
- Unit — an isolated rule. Component — the module’s public boundary with controlled inputs and collaborators.
- Integration — a real collaboration, such as a native runner, the reporting library or a browser. The local browser checks require explicit selection.
- `Shop` — explicit E2E selection against the demo application. The same methods run with Playwright or Selenium.

</details>

The catalog records the revision, the six methods and the limits of the accepted execution on both engines. [Evidence catalog](../../artifacts/reports/README.md).

## Select the layer that can observe the failure

| Layer | What it decides | Proof limit |
|---|---|---|
| Components | Configuration, traffic capture, event mapping and lifecycle contracts | Controlled inputs do not qualify the deployed application |
| Governance | Source boundaries, documentation structure and evidence integrity | A valid structure does not prove complete semantic correctness |
| Application | Catalog identity and the five existing purchase intents | Each real engine selection needs its own native results |
| Artifact review | Agreement between original HTML, audit and native outcomes | DOM admission and rendered readability are separate checks |

## Existing application selection

| Scenario | Evidence mode | Acceptance question |
|---|---|---|
| Catalog identity | UI_ONLY | Does the selected product keep its identity on the detail page? |
| Guest purchase | UI_API | Do UI and passive API evidence agree with the independent order expectations? |
| Guest UI-only purchase | UI_ONLY | Does the UI satisfy the declared purchase expectations? |
| Consolidated UI flow | UI_ONLY | Does one consolidated UI checkpoint retain all ordered expectations from the flow? |
| New-account purchase | UI_API | After explicit registration, does purchase evidence remain correlated? |
| Existing-account purchase | UI_API | After explicit sign-in, does purchase evidence remain correlated? |

The [application contract](../PracticeShop.md) owns account preparation and exact
assertions. UI-only does not imply an API verdict. Setup account operations are
distinct from purchase checkpoints; the providers never replay a mutation to repair evidence.

## Map UI operations to proof

The matrix assigns required proof owners. Real-browser components qualify engine mechanics with controlled local pages and traffic. The existing Shop methods check full provider/lifecycle composition and deployed application wiring. [Active feedback](../feedback/README.md) records the remaining verification.

Each exposed `UiEngine` operation has one evidence row. The same rule applies to `await`. Governance Kit reports missing or repeated operations and links outside the allowed test roots. The documentation scan checks that the linked files exist.

| Operation and source | Component proof | Existing E2E observation | Owner |
|---|---|---|---|
| `navigate`, `click`, `text`, `currentUrl`, `screenshot` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) local-browser controls: local URL, click/text and PNG signature | [Catalog selection](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) exercises the [journey](../../atf-shop/src/main/java/com/atf/shop/flow/ShopJourney.java); [shared actions](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) retain checkpoint screenshots | UI contract; provider mechanics |
| `fill`, `select`, `observe` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) local controls: editable text/date, disabled/read-only refusal and repair, first match and total count | [Registration](../../atf-shop/src/test/java/com/atf/shop/ui/ShopNewAccountUiIT.java) and [checkout](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) use shared controls | UI contract; provider mechanics |
| `captureTraffic`, `trafficMarker`, `trafficSince`, `trafficDiagnosticsSince` — [journal](../../atf-api/src/main/java/com/atf/api/TrafficJournal.java) | [Journal](../../atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java), [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java) and [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/DurableTrafficTest.java) controls: origin, request-start fence, late/unavailable body and failed request | [UI+API purchase](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) correlates independently expected order evidence and explains capture gaps | API journal; provider capture |
| `await` — [named observation](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) | [UI controls](../../atf-ui/src/test/java/com/atf/ui/UiContractTest.java) and [report controls](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java): timeout, observation exception and interruption | [Sign-in](../../atf-shop/src/test/java/com/atf/shop/ui/ShopAuthenticatedUiIT.java) and purchase preparation wait for declared application states | UI failure semantics; Reporting presentation |
| `description`, `close` — [neutral port](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Local-browser controls check description and repeated close. [Provider controls](../../atf-selenium/src/test/java/com/atf/selenium/ProviderTest.java) check transport policy. [Jupiter controls](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java) check cause preservation | [Catalog](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) and [each selected invocation](../../atf-governance/contracts/shop/evidence-contract.json) record engine identity and release timing | Provider resources and Jupiter lifecycle |

<details>
<summary><strong>Execution recipe — opt-in local browser components</strong></summary>

Prepare the browser cache matching the Playwright SDK and set `PLAYWRIGHT_BROWSERS_PATH` to it. Set `ATF_CHROME_BINARY` and `ATF_CHROMEDRIVER_BINARY` to the matching prepared Selenium executables; the command passes these recipe variables as the public binary properties.

Run the engines separately from the reactor root so the Selenium binary property does not override the Playwright cache. These local fixtures do not navigate to the application or qualify full provider startup.

```powershell
mvn -B -ntp '-DskipTests' install
mvn -B -ntp -pl atf-selenium `
  '-Dtest=*BrowserComponentIT' `
  "-Dui.browser.binary=$env:ATF_CHROME_BINARY" `
  "-Dui.driver.binary=$env:ATF_CHROMEDRIVER_BINARY" test
mvn -B -ntp -pl atf-playwright '-Dtest=*BrowserComponentIT' test
```

</details>

## Match the change to its proof

| Changed owner | Required verification | Keep unchanged |
|---|---|---|
| Executable runtime, scenario or public settings | Owner controls and affected existing engine selections | Independent expectations and original failure causes |
| RAG or governance algorithm | Relevant negative/repair probes and framework verification | Original application evidence, when every executable input digest still matches |
| Documentation | Source review, structural controls and the actual paired audit | Technical facts, recipe semantics and EN/RO path correspondence |
| Shared governance publication | Producer proof, loaded JAR, admitted scope and preserved native discovery | Local policy and historical evidence; a changed POM cannot reaccept an old execution |
| Reporting publication | Producer proof, consumer controls and original rendered review | The exact published pair and source-authored audit values |

Default verification runs local unit, component, integration and governance checks without starting browsers.
Select local browser components explicitly. The ui profile adds the six application
methods; it does not create separate Selenium and Playwright test sources.
Current framework results and historical executions have separate homes in the
[artifact catalog](../../artifacts/README.md).

<details>
<summary><strong>Execution recipes — default and existing browser selections</strong></summary>

Run from the reactor root after satisfying [configuration](../architecture/Configuration.md) and
[account prerequisites](../PracticeShop.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

For a run limited to Shop, install its dependencies first. Apply the class filter only to the Shop module so each dependency keeps its own test selection.

```powershell
mvn -B -ntp -pl atf-shop -am '-DskipTests' install
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=playwright' verify
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=selenium' verify
```

After moving resource ownership, use a clean owner build so deleted resources
cannot remain in an incremental classpath. Preserve unsuccessful diagnostics
outside qualified release folders; a new digest alone is not a new execution.

</details>

## Interpret outcomes

| Outcome | Interpretation | Review boundary |
|---|---|---|
| PASS | Lifecycle and owned comparisons passed | A UI test without comparisons cannot become PASS |
| FAIL | The operation, comparison or lifecycle cause remains visible | Successful release cannot erase a failed body |
| SKIP | Explicit disabling or consumer abort remains distinct | Failed initialization and failed cleanup do not become SKIP |
| Negative controls | The enclosing test confirmed the intended refusal and repair | Inner FAIL diagnostics are not extra application executions |

Qualify engines sequentially and reconcile class, method and source identity,
not just test counts. Native JVM memory is separate from the browser; setup,
comparisons and release have distinct evidence and costs.

[Provider preparation](../../atf-playwright/README.md#browser-preparation) owns
Chromium installation; [best practices](../architecture/BestPractices.md) owns test authoring.

[Interpreting results](Results.md) explains how to read outcomes and original evidence.

## Startup and release budgets

Run the complete existing selection once per engine in a sequential JVM. The JVM reuses loaded Java classes and one report session; each invocation still starts and releases its provider SDK/browser resources. Prepared browser caches exclude first-time installation from this qualification.

| Measured phase | Qualification ceiling | Ownership |
|---|---|---|
| Browser acquisition | 90 s for the first invocation; 60 s thereafter | Selected provider and host/SDK |
| Scenario preparation | Measured separately | Application fixture and its bounded operations |
| Browser release | 90 s per invocation | Selected provider and host/SDK |
| Report open / close | 30 s / 60 s per selection | Shared Reporting adapter |

These are scoped operational ceilings, not speed guarantees on every machine. Monotonic lifecycle measurements and the exact native selection must accompany acceptance. Preserve a budget overrun and investigate the host, SDK and resource owner before changing a limit. Application observation timeout is a separate configuration contract.

The first invocation is process-cold; later invocations are process-warm. Their order must match the source-authored audit. Samples use prepared SDK/browser caches; they do not measure installation on a clean machine. Record the sample conditions and measured costs in external qualification evidence. Application setup can contain several bounded UI operations, so its total is recorded separately from browser acquisition.
