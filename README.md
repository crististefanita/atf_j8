# ATF — reusable UI automation, auditable results

ATF keeps business expectations independent of browser mechanics. A shared
TestNG scenario uses the neutral UI contract; configuration selects Playwright
or Selenium before setup.

Each invocation owns its browser. Explicit comparisons and complete viewport
captures become Extent evidence through the published Reporting library.

The report audit trail is deliberately visible: `GIVEN` setup, `WHEN` mechanics,
`THEN` expected/actual checkpoints and a terminal `RESULT`. Retained HTML uses
the explicit filename `extent-report.html`.

## At a glance

| Perspective | What ATF owns | Proof boundary |
|---|---|---|
| Business | One neutral catalog scenario and explicit expected/observed comparisons | The consumer comparison decides acceptance |
| Runtime | TestNG lifecycle plus the selected Playwright or Selenium provider | Provider mechanics remain behind the neutral UI contract |
| Reporting | A published Reporting adapter and a stable Extent artifact | `GIVEN → WHEN → THEN → RESULT`, with the original HTML inspected after closure |

Start with the [technology stack](#technology-stack), then follow [module
ownership](#module-ownership), [architecture](docs/Architecture.md) and the
[reporting contract](docs/Reporting.md). Technical recipes stay collapsed so
the business story remains visible before the execution details.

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

<a id="technology-stack"></a>

## Technology stack

The stack separates browser mechanics, native test outcomes and published
evidence. Versions below follow the selected project and publication POMs.

| Technology | Default selection | Role | Owner |
|---|---|---|---|
| Java | 21 | Typed contracts and source analysis | [Core](atf-core/README.md) |
| Maven | reactor | Module builds, dependency selection and test profiles | [Build](pom.xml) |
| TestNG | 7.10.2 | Invocation lifecycle and native outcomes | [TestNG](atf-testng/README.md) |
| Playwright | 1.53.0 | SDK-driven desktop browser provider | [Playwright](atf-playwright/README.md) |
| Selenium | 4.54.0 | WebDriver desktop browser provider | [Selenium](atf-selenium/README.md) |
| Reporting | 1.0.0-j26 | Published evidence API and renderer composition | [Adapter](atf-reporting/README.md) |
| ExtentReports | 5.1.2 | HTML rendering inside the selected publication | [Published POM](lib/atf-reporting-1.0.0-j26.pom) |
| Mermaid | Markdown | Architecture and evidence-flow diagrams | [Architecture](docs/Architecture.md) |

Maven's installed runtime is environment-specific. Java 21 is the project's
compilation target; the reporting renderer is consumed through its published pair.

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
