# ATF — one UI test, two browser engines

Java 21 and TestNG provide the same business test through Selenium or Playwright.
The browser is selected before setup; the test keeps its pages, expectations and
auditable comparisons. Extent is rendered by the exact published Reporting library.

## The evidence flow

```mermaid
flowchart LR
    Test["Same TestNG test"] --> UI["Neutral UI contract"]
    UI --> Select{"ui.engine"}
    Select --> PW["Playwright"]
    Select --> SE["Selenium"]
    PW --> Browser["Desktop browser"]
    SE --> Browser
    UI --> Audit["Expected / actual evidence"]
    Audit --> Report["Published Reporting → Extent"]
```

<details>
<summary>Legend — ownership and proof</summary>

Solid arrows show calls and evidence publication. Providers execute mechanics; consumer comparisons decide business acceptance. A completed click is an observation, while a passing comparison is an explicit verdict.

</details>

## Module ownership

| Module | Owns | Start here |
|---|---|---|
| atf-core | Immutable configuration, comparisons and neutral evidence | [Core](atf-core/README.md) |
| atf-ui | Engine SPI, provider selection and audited actions | [UI](atf-ui/README.md) |
| atf-playwright | Playwright browser lifecycle and mechanics | [Playwright](atf-playwright/README.md) |
| atf-selenium | WebDriver browser lifecycle and mechanics | [Selenium](atf-selenium/README.md) |
| atf-reporting | Consumer adapter to the published renderer | [Reporting](atf-reporting/README.md) |
| atf-testng | TestNG invocation, outcome and cleanup ownership | [TestNG](atf-testng/README.md) |
| atf-tests | Application pages and the shared catalog example | [Application checks](atf-tests/README.md) |
| atf-governance | Source, artifact and documentation controls | [Governance](atf-governance/README.md) |

## Run the same scenario

The catalog example opens a product and checks its identity and detail action.
It reads the public demo without creating accounts or changing product data.
The same source method runs with either configured engine.

<details>
<summary>Default checks and explicit browser runs</summary>

Run from an isolated copy of the reactor root:

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Default checks exercise components and governance. The ui profile adds the real
browser example. [Testing](docs/Testing.md) explains prerequisites and proof limits.

</details>

See [configuration](docs/Configuration.md) for browser binaries and portable output,
[architecture](docs/Architecture.md) for lifecycle boundaries, and
[feedback](docs/feedback/README.md) for accepted work.

Read the [reporting contract](docs/Reporting.md) for checkpoint evidence and auditable outcomes.

## Shared library

The [local library catalog](lib/README.md) binds coordinates, bytes and provenance.
ATF adds its own adapters; it consumes the renderer without a source fork.
