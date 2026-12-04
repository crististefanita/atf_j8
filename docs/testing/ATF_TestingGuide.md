# Testing guide

The matrix follows the modules declared in [pom.xml](../../pom.xml). [Test strategy](README.md) · [Retained evidence](../../artifacts/reports/README.md).

## Detailed module × test level matrix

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
