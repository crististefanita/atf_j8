# UI

The engine contract and audited actions return observations. Business comparisons own expected/actual values and preserve the original rejection.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Page["Page object"] -->|calls| Actions["UiActions"]
    Actions -->|delegates to| Engine["UI contract"]
    Engine -->|implemented by| Playwright["Playwright"]
    Engine -->|implemented by| Selenium["Selenium"]
    Actions -->|compares| Result["Expected and actual"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- The page object uses shared operations and CSS selectors.
- Configuration selects one adapter for the run. The two engine arrows show the available implementations.
- The comparison branch checks the observed value against the scenario expectation.

</details>

<details>
<summary><strong>References — source and proof boundary</strong></summary>

[Implementation](src/main/java/com/atf/ui/UiActions.java); [Verification](src/test/java/com/atf/ui/UiContractTest.java).

</details>

<a id="ui-interactions"></a>

## UI interactions

Use `UiActions` in page objects. Select the engine at startup and keep the same actions and expectations in the scenario.

| Task | UiActions | When to use it |
|---|---|---|
| Open a page | `open` | Navigate to a URI. Wait for business readiness separately. |
| Click a control | `click` | Click the first CSS match when actionable. Use a selector that identifies the intended control. |
| Set an input | `fill` | Replace the value in a visible, enabled and editable input. |
| Choose an option | `select` | Select a native HTML option by its visible label. |
| Read visible text | `readText` | Read the first matching element once visible and trim outer whitespace. |
| Inspect DOM state | `observe` | Read the first match and total match count. Use visibility, enablement, value or selected text in a check. |
| Wait for readiness | `await` | Repeat a state read within one deadline until a predicate succeeds. |
| Check exact text | `expectText` | Compare the observed text with the supplied expectation. |
| Check presence of text | `expectNonBlank` | Require a populated value when the specific text can vary. |
| Read the current URL | `currentUrl` | Read the observed address after navigation. |
| Check navigation | `expectPathPrefix` | Compare the current URL path with the expected prefix. |
| Check a business outcome | `checkpoint` | Evaluate prepared comparisons and, where needed, captured API results. |
| Start passive capture | `captureTraffic` | Observe browser exchanges for the configured origin. |
| Mark an action boundary | `trafficMarker` | Take a marker just before the UI action associated with the expected request. |
| Read captured exchanges | `trafficSince` | Read original exchanges after that marker. |
| Inspect capture gaps | `trafficDiagnosticsSince` | Read capture diagnostics from the same boundary. |

Browser availability, screenshots and resource release belong to the run lifecycle. For traffic, see the [API contract](../atf-api/README.md).

<a id="ui-catalog-example"></a>

### Search and check the product name

Start with prepared `ui`, the catalog URI, the product ID and the expected name from scenario data. The selector identifies the product by ID. The comparison reads the displayed name separately.

```java
var resultCss = "a[data-test='product-" + productId + "'] [data-test='product-name']";
ui.open(catalogUri);
ui.fill("Enter product name", "input#search-query", expectedName);
ui.click("Submit product search", "button[data-test='search-submit']");
ui.await("Product result is ready", resultCss,
        () -> ui.observe(resultCss), state -> state.count() == 1 && state.visible());
ui.expectText("Check product name", resultCss, expectedName);
```

The wait requires one visible match and repeats only the read. The example checks the visible card name. To verify the filter, wait for the application’s results update and check the resulting list.

<a id="ui-select-example"></a>

### Choose an option in a native control

On the registration form, `countryLabel` is the visible country label. Choose the option once and check the selected text.

```java
var countryCss = "select#country";
ui.select("Select registration country", countryCss, countryLabel);
ui.await("Country option is selected", countryCss,
        () -> ui.observe(countryCss), state -> countryLabel.equals(state.selectedText()));
```

The [example governance check](../atf-governance/src/test/java/com/atf/governance/UiCatalogExamplesTest.java) compiles these snippets with the current UI module sources. Update the calls here when the API changes.

For execution details, see [Playwright](../atf-playwright/README.md#ui-provider-behavior) and [Selenium](../atf-selenium/README.md#ui-provider-behavior).

## Readiness deadline

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Wait["Readiness wait"] -->|shares| Deadline["One deadline"]
    Deadline -->|admits| Ready["Timely result"]
    Deadline -->|rejects| Failure["Failure evidence"]
    Failure -->|active read| Release["Deferred release"]
```

<details>
<summary><strong>Legend — deadline and release</strong></summary>

- One monotonic deadline covers polling, each read and the readiness decision.
- Expiry records one failure. A late observation cannot satisfy the wait.
- An active read keeps browser ownership until it exits. The invocation rejects further browser work.

</details>

<details>
<summary><strong>References — implementation and component proof</strong></summary>

[Wait implementation](src/main/java/com/atf/ui/UiActions.java) · [Component checks](src/test/java/com/atf/ui/UiContractTest.java)

</details>

## Ownership

| Source | Responsibility |
|---|---|
| [Entry point](src/main/java/com/atf/ui/UiActions.java) | Observes state through the shared engine contract and publishes neutral evidence |
| [Browser API observation](src/main/java/com/atf/ui/api/BrowserApi.java) | Selects captured exchanges and preserves the failure cause. [Component checks](src/test/java/com/atf/ui/api/BrowserApiTest.java) |
| src/test | Private component checks and negative controls |
| [Architecture](../docs/architecture/Architecture.md) | Cross-module composition and lifecycle |

## Verification

<details>
<summary><strong>Run the owner with its required reactor dependencies</strong></summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Use [Testing](../docs/testing/README.md) for browser opt-in, initialization and evidence.

</details>

DOM observation and passive traffic capture are neutral ports. Bounded waits repeat only state reads, never mutations. [API](../atf-api/README.md) owns the journal and redaction.
