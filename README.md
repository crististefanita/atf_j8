# ATF — reusable UI automation, auditable results

ATF keeps business expectations independent of browser mechanics. A shared
JUnit scenario uses the neutral UI contract; configuration selects Playwright
or Selenium before setup.

Each invocation owns its browser. Explicit comparisons and complete viewport
captures become Extent evidence through the published Reporting library.


The [documentation map](docs/README.md) routes each question to one owner.

## At a glance

| Perspective | What ATF owns | Proof boundary |
|---|---|---|
| Business | Six neutral application scenarios with explicit expected/observed comparisons | The consumer comparison decides acceptance |
| Runtime | JUnit lifecycle plus the selected Playwright or Selenium provider | Provider mechanics remain behind the neutral UI contract |
| Reporting | [Adopted Reporting package and Shop receipt](atf-reporting/README.md#reporting-to-shop) | `GIVEN → WHEN → THEN → RESULT`, with the original HTML inspected after closure |


## The evidence flow

The same Shop case produces a verdict and an explanation in the report.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Runner["JUnit"] -->|runs| Case["Shop case"]
    Case -->|collects| Observed["Observations"]
    Observed -->|feed| Check["Comparison"]
    Check -->|supports| Native["Native verdict"]
    Check -->|explains| Report["Extent HTML"]
```

<details>
<summary><strong>Legend — ownership and proof</strong></summary>

- JUnit starts the configured Playwright or Selenium engine. The Shop case uses the shared UI contract.
- The Shop case owns expected values and attaches API evidence only when the scenario requires it.
- The native result records the verdict. The run ID binds the original Extent HTML and audit to that selection.

</details>

<details>
<summary><strong>References — source and review scope</strong></summary>

[Application scenario](atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java); [Jupiter lifecycle](atf-junit/src/main/java/com/atf/junit/UiTestExtension.java).

</details>

<details>
<summary><strong>Reading routes</strong></summary>

| Your next question | Reading route |
|---|---|
| How is ATF composed? | [Module ownership](#module-ownership) and [architecture](docs/architecture/Architecture.md) |
| Which checks should run? | [Testing strategy](docs/testing/README.md) and [configuration](docs/architecture/Configuration.md) |
| Why trust an outcome? | [Reporting contract](docs/Reporting.md) and [original artifacts](artifacts/README.md) |
| How should a change be reviewed? | [Best practices](docs/architecture/BestPractices.md) and [governance](docs/governance/Governance.md) |

</details>

The [testing strategy](docs/testing/README.md) explains the checks and their limits.

<a id="technology-stack"></a>

## Technology stack

The stack separates browser mechanics, native test outcomes and published
evidence. Versions below follow the selected project and publication POMs.

<details>
<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>

| Technology | Selection | Role | Declaration |
|---|---|---|---|
| Java | 21 | Typed contracts and source analysis | [Build](pom.xml) |
| Maven | reactor | Module builds, dependency selection and test profiles | [Build](pom.xml) |
| JUnit | 5.13.4 | Invocation lifecycle and native outcomes | [JUnit](atf-junit/pom.xml) |
| Playwright | 1.65.1 | SDK-driven desktop browser provider | [Playwright](atf-playwright/pom.xml) |
| Selenium | 4.54.0 | WebDriver desktop browser provider | [Selenium](atf-selenium/pom.xml) |
| Reporting | 1.0.0-j35 | Published evidence API and renderer composition | [Adapter](atf-reporting/pom.xml) |
| ExtentReports | 5.1.2 | HTML rendering inside the selected publication | [Published POM](lib/atf-reporting-1.0.0-j35.pom) |
| Jackson | 2.17.2 | Reporting YAML and evidence JSON | [Published POM](lib/atf-reporting-1.0.0-j35.pom) |
| FreeMarker | 2.3.32 | Templates inside the published renderer | [Published POM](lib/atf-reporting-1.0.0-j35.pom) |
| Jsoup | 1.23.2 | Original HTML inspection and component contracts | [Published POM](lib/atf-reporting-1.0.0-j35.pom) |
| Mermaid | Markdown | Architecture and evidence-flow diagrams | [Practices](docs/architecture/BestPractices.md) |

Maven's installed runtime is environment-specific. Java 21 is the project's compilation target.

Jackson is also declared by atf-api; FreeMarker and Jsoup are consumed through the published Reporting pair. UI settings use [properties](config/atf.properties); reporting policy uses [YAML](config/atf.yaml).

</details>

<a id="module-ownership"></a>

## Module ownership

| Module | Owns | Start here |
|---|---|---|
| atf-core | Immutable configuration, comparisons and neutral evidence | [Core](atf-core/README.md) |
| atf-api | Bounded JSON, redaction and passive traffic | [API](atf-api/README.md) |
| atf-ui | Engine SPI, provider selection and audited actions | [UI](atf-ui/README.md) |
| atf-playwright | Playwright browser lifecycle and mechanics | [Playwright](atf-playwright/README.md) |
| atf-selenium | WebDriver browser lifecycle and mechanics | [Selenium](atf-selenium/README.md) |
| atf-reporting | Consumer adapter to the published renderer | [Reporting](atf-reporting/README.md) |
| atf-junit | JUnit invocation, outcome and cleanup ownership | [JUnit](atf-junit/README.md) |
| atf-shop-contracts | Shop API rules and independent order expectations | [Contracts](atf-shop-contracts/README.md) |
| atf-shop | Practice Shop scenarios, pages and fixture preparation | [Shop](atf-shop/README.md) |
| atf-rag | Bounded cited source retrieval | [RAG](atf-rag/README.md) |
| atf-governance | Source, artifact and documentation controls | [Governance](atf-governance/README.md) |

## Run the same scenario

The catalog check preserves product identity. Five purchase scenarios retain
the reference intent: guest UI+API, UI-only, consolidated UI flow, new account
and existing account. The same source runs on both engines.

[Application contract](docs/PracticeShop.md) explains synthetic data and account
preparation; [RAG review](docs/RAG.md) evaluates RAG and ATF quality from evidence.

<details>
<summary><strong>Default checks and explicit browser runs</strong></summary>

Run from an isolated copy of the reactor root:

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Default checks exercise components and governance. The ui profile adds the six real
browser scenarios. [Testing](docs/testing/README.md) explains prerequisites and proof limits.

</details>

See [configuration](docs/architecture/Configuration.md) for browser binaries and portable output,
[architecture](docs/architecture/Architecture.md) for lifecycle boundaries, and
[active feedback](docs/feedback/README.md) for remaining work.

Read the [reporting contract](docs/Reporting.md) for checkpoint evidence and
auditable outcomes, and [best practices](docs/architecture/BestPractices.md) for writing and
reviewing tests and documentation.

## Shared library

The [local library catalog](lib/README.md) binds coordinates, bytes and provenance.
ATF adds its own adapters; it consumes the renderer without a source fork.

## Reusable governance

The [library contract](docs/governance/ATF_Governance_Library.md) and [integration guide](lib/README.Governance.md) separate shared rules from local policies. Project JUnit wrappers retain selection, negative fixtures and additional requirements.
