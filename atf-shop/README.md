# Practice Shop — scenarios and application services

This module owns the application's intent from catalog selection to invoice
confirmation. Pages and stages use [Shop contracts](../atf-shop-contracts/README.md).
The six JUnit methods select Playwright or Selenium through configuration.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Tests["Shop cases"] -->|call| Pages["Shop helpers"]
    Pages -->|use| UI["UI port"]
    Tests -->|define| Expected["Expectations"]
    UI -->|observes| Check["UI / API comparison"]
    Expected -->|grounds| Check
    Check -->|records| Report["Extent checks"]
```

<details>
<summary><strong>Legend — application and evidence ownership</strong></summary>

- Scenarios compose application helpers; providers supply mechanics through the neutral UI contract.
- Domain comparisons own expected values, including identity, quantity and independent money totals.
- UI-only methods claim UI proof; UI+API methods correlate exchanges from the same browser without replaying mutations.

</details>

<details>
<summary><strong>References — executable owners and qualified selection</strong></summary>

[Catalog entry point](src/test/java/com/atf/shop/ui/CatalogUiIT.java); [Purchase journey](src/main/java/com/atf/shop/flow/ShopJourney.java); [Evidence policy](../atf-governance/contracts/shop/evidence-contract.json).

</details>

## Find a check

| Contract | Code | Test |
|---|---|---|
| **Checkout invoice** · The invoice number in the API response matches the number in the UI order confirmation. | [`ShopApiRules.order`](../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java#L89-L99) | [Rejects a different invoice number despite HTTP 201](../atf-shop-contracts/src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java#L27-L35) · [Guest purchase · UI+API](src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java#L14-L17) |
| **Catalog navigation** · The detail route keeps the selected product ID and the page shows its name. | [`CatalogPage.openFirstProduct`](src/main/java/com/atf/shop/pages/CatalogPage.java#L21-L28) · [`ProductPage.expectProductDetailsFor`](src/main/java/com/atf/shop/pages/ProductPage.java#L22-L27) | [Rejects the same name at a different ID](src/test/java/com/atf/shop/pages/CatalogNavigationTest.java#L18-L60) · [Catalog navigation](src/test/java/com/atf/shop/ui/CatalogUiIT.java#L9-L18) |

[Scenario contract](../docs/PracticeShop.md) · [Evidence policy](../atf-governance/contracts/shop/evidence-contract.json) · [Original results](../docs/testing/Results.md#keep-claims-current)

## Source ownership

| Area | Owns | Boundary |
|---|---|---|
| src/main — pages and flow | Catalog controls, shared stages and journey composition | Neutral UI types; no runner or provider SDK imports |
| src/main — validation | Attaches comparisons to UI checkpoints | [Shop contracts](../atf-shop-contracts/README.md) define expected values |
| src/main — service and config | Prepare synthetic fixtures and load Shop settings | The [UI adapter](../atf-ui/README.md) selects observed exchanges |
| src/test — flow | [Account](src/test/java/com/atf/shop/flow/AccountStageTest.java), [checkout](src/test/java/com/atf/shop/flow/CheckoutStageTest.java) and [journey lifecycle](src/test/java/com/atf/shop/flow/ShopJourneyTest.java) | Verify composition through the local UI port |
| src/test — ui | The same six annotated application methods for either engine | Explicit opt-in; no duplicate engine-specific test sources |
| [Governance policy](../atf-governance/contracts/shop/evidence-contract.json) | Owned separately by atf-governance | No policy data or governance tests in the Shop runtime |

JUnit, Playwright and Selenium composition dependencies use test scope. The published module contains reusable application code; annotated scenarios remain local test sources.

The [scenario contract](../docs/PracticeShop.md) owns exact business scope, account preparation and application settings.

### Account and checkout component evidence

| Case | Verified evidence |
|---|---|
| Accepted login and ready account | Confirmed heading from the settled read, linked to the accepted login |
| Accepted login and unresolved account | Original UI readiness failure and the accepted exchange in a separate checkpoint |
| Rejected login, HTTP 401 | Expected 200, observed 401, and one credential submission |
| Rejected order, HTTP 409 | Expected HTTP 2xx, observed 409, missing confirmation and one captured mutation |

Checks inspect typed audit events through the local UI port. Failure cases preserve the primary cause and attach the checkpoint failure as a secondary diagnostic.

## Verification and report reading

<a id="shop-execution-receipt"></a>

A passing Shop JUnit result is read with the [original Selenium or Playwright HTML](../docs/testing/Results.md#read-one-engine-report).
The [single-invocation check](../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java) binds the report and audit to the same run.

For an archived invocation, open the [named native selection](src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) and the [execution receipt](../docs/testing/Results.md#match-original-shop-run). The receipt ties the original Surefire result, audit and Extent report to one run.

- **Selection.** Default verification runs component controls. The UI profile adds the six existing application scenarios.
- **Account setup.** New-account registration and existing-account sign-in run in SETUP before purchase checkpoints.
- **Source changes.** Apply the published Checkstyle profile to both Shop Java source sets, retain the original XML and check inventory coverage. Rerun the component suite. [Quality evidence](../docs/governance/ATF_Governance_Library.md)

<details>
<summary><strong>Owner checks and existing engine selections</strong></summary>

Run from the reactor root after satisfying the [scenario prerequisites](../docs/PracticeShop.md).

```powershell
mvn -B -ntp -pl atf-shop -am verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=playwright' verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=selenium' verify
```

Use the [testing strategy](../docs/testing/README.md) to choose the smallest proof layer.
Read original application HTML through the [report catalog](../artifacts/README.md).

</details>
