# Testing strategy

Keep business expectations independent of the browser engine. Use component
checks for failure ownership and real-browser acceptance for the application.

```mermaid
flowchart LR
    Case["Shared business test"] --> Choice{"ui.engine"}
    Choice --> PW["Playwright"]
    Choice --> SE["Selenium"]
    PW --> Site["Practice Shop demo"]
    SE --> Site
    Site --> Facts["Observed state"]
    Facts --> Verdict["Expected / actual"]
    Verdict --> Report["Extent evidence"]
```

<details>
<summary>Legend — selection and proof</summary>

Arrows show execution and evidence flow. Changing the provider keeps the same
test and expected values. Observing a page or completing a click does not decide
the business verdict; an explicit comparison does.

</details>

<details>
<summary>References — source and review scope</summary>

[Application scenario](../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java); [Native controls](../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>

## Select the layer that can observe the failure

| Layer | Decision | Evidence |
|---|---|---|
| Components | Configuration, event mapping and lifecycle contracts | Native JUnit results and negative controls |
| Governance | Generic identities, dependency owners and document structure | Findings with a source and repair hint |
| Application | The selected product retains its identity | The same method on each real browser provider |
| Artifact | The published evidence remains readable and truthful | Original DOM, viewport PNGs and browser interaction |

## Catalog scope and purchase scope

[CatalogUiIT](../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java) has no
engine branch. Its [page helpers](../atf-tests/src/main/java/com/atf/tests/ui)
use only the shared UI contract.

| Comparison | Observed state |
|---|---|
| A catalog product has a name | First visible product name |
| Product details were reached | Current route starts with /product/ |
| The selected name is preserved | Detail name equals the captured catalog name |
| The purchase action is visible | The displayed action text reads Add to cart |

The scenario reads the public catalog. It does not claim complete application
coverage. Recording component ports isolate framework behavior; they do not
replace the deployed application.

The purchase-action comparison checks displayed text. It does not establish
stock availability, an enabled control or a completed purchase.

## Admission before browser acquisition

Configuration components reject invalid direct construction as well as malformed
properties. The Jupiter extension rejects global parallel execution or a
CONCURRENT execution mode before opening a report or browser. Native launcher
probes preserve the original error and distinguish success, abort and failure.

| Native event | Report outcome | Acceptance |
|---|---|---|
| Passed comparison and cleanup | PASS | Native invocation succeeds |
| Intentional Jupiter abort after browser initialization | SKIP | Native invocation is aborted |
| Aborted browser initialization | FAIL | Original cause is retained; no valid session was acquired |
| Setup/body error, missing comparison or cleanup error | FAIL | Native invocation fails |
| Disabled test | No artifact | Jupiter skips it before resource allocation |

JUnit Jupiter 5.13.4 and Platform 1.13.4 are aligned by the JUnit BOM.
Surefire 3.5.3 selects the JUnit Platform provider. Component controls use a
real launcher with recording ports; those observations describe framework
behavior and do not establish application acceptance.

Each Surefire fork has a 512 MiB maximum heap, a 192 MiB metaspace cap and
one reused fork per module. Governance checks both the selected POM policy and
the native heap. Run engine qualifications sequentially; startup and teardown
must remain visible independently of body comparisons.

## Interpret the result

- Default verify selects component and governance checks. The ui profile adds
  all six application methods through the configured engine.
- Expected negative controls may produce inner FAIL diagnostics. Their enclosing
  tests verify the original cause and the native JUnit outcome.
- A skipped invocation remains distinct from failure. A cleanup-only failure or
  a passing body without reported comparisons rejects the run.
- Native XML and process exit identify the executed selection. Report copies
  are presentation artifacts, not additional executions.

The [reporting contract](Reporting.md) explains checkpoint ownership, the shared
240-character preview and full viewport screenshots.

[Best practices](BestPractices.md) covers readable intent, independent expected
values and constructive negative controls. Module owners keep their component
tests; the application module keeps the common test entry points; Shop owns reusable purchase stages.

<details>
<summary>Preparation and execution recipes</summary>

Run from an isolated copy of the reactor root. This first command prepares local
artifacts and does not execute tests:

```powershell
mvn -B -ntp -DskipTests install
```

Install SDK-managed desktop Chromium when no browser binary override is used:

```powershell
mvn -B -ntp -f atf-playwright/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.microsoft.playwright.CLI' '-Dexec.args=install chromium'
```

Keep the SDK-selected Node runtime. Selenium Manager resolves normal Chrome and
its driver; compatible explicit binaries are described in [configuration](Configuration.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Run engines separately. Compare the same class, method and source identity in
both native records. An unavailable public deployment is a failed acceptance;
preserve its evidence and original expectation.

</details>

## Complete application selection

The catalog check remains read-only. Five [purchase scenarios](PracticeShop.md) add synthetic demo orders while keeping UI-only and UI+API policies distinct. Every method is shared by both engines; business stages contain no engine branch.

| Group | Responsibility | Limit |
|---|---|---|
| Catalog | Product identity and visible purchase action | Does not establish a completed purchase |
| Guest | UI+API, UI checkpoints or consolidated flow | Same intent with distinct evidence policies |
| Accounts | New and existing account, sign-in in SETUP | Explicit existing-account preparation precedes execution |
| RAG | Cited context, selection and RAG/ATF quality | Advisory review; no verdict changes |

Both engines require the same configured product, quantity, payment method and independent total. Generated identifiers and timings may differ. Named native XML, audit.json and original HTML stay together; a test count alone does not establish parity.

Prepare the account using the [application contract](PracticeShop.md) before the ui profile. The [RAG process](RAG.md) checks source and evidence before retention.

During qualification, the existing account may run first immediately after explicit preparation. Methods remain independent; collect all six named selections on each engine against the same source. After runtime changes, qualify the owner modules and update the evidence bundle before full verification, which rejects stale reports.
