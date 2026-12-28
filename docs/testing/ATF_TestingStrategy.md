# ATF testing strategy

Use the [Testing Guide](ATF_TestingGuide.md) for the module matrix and native test selectors.

## Scope

The same Practice Shop contract runs through Playwright and Selenium.

The application owns the expected product, order and invoice values. The test runner and reporting library carry the observations and verdict.

## Select the lowest useful level

| Level | What it verifies |
| --- | --- |
| Unit | Configuration and independent business comparisons on fixed inputs. |
| Component | Account readiness, checkout refusals and browser adapters with controlled inputs. |
| Integration | The real Jupiter launcher and reporting lifecycle through recording ports. |
| E2E | Catalog identity and existing purchase flows against the configured Shop. |

Use the [verification map](README.md) to choose the existing cases. Keep the two browser providers on the same expectations.

## Interpret and retain evidence

`UI_ONLY` compares the visible application state. `UI_API` also correlates the selected browser exchanges with the independent expectations.

Keep the native verdict, original Extent report and same-run audit when qualifying Shop. A local fixture or a standalone report cannot establish public Shop acceptance.

[Result interpretation](Results.md) · [Retained reports](../../artifacts/README.md)
