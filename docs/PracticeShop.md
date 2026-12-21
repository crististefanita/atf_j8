# Practice Shop scenario contract

Five purchase scenarios are transferred from the pinned [reference source](https://github.com/crististefanita/atf_j1/tree/472f077ff69ee2ae1fe8d457a24f8d1fce9b2441/atf-test-practice-shop). This is a semantic transfer to neutral JUnit tests, not a byte copy of its runner or services.

The original catalog check remains a sixth method.

| Reference scenario | Local test | Evidence policy |
|---|---|---|
| ShopPurchaseE2eTest | ShopPurchaseUiIT | Guest purchase, UI + passive API |
| ShopUiOnlyPurchaseE2eTest | ShopUiOnlyPurchaseUiIT | Guest purchase, checkpoint UI evidence |
| ShopUiOnlySingleFlowPurchaseE2eTest | ShopSingleFlowUiIT | Guest purchase, one consolidated UI checkpoint |
| ShopNewAccountPurchaseE2eTest | ShopNewAccountUiIT | UI registration and sign-in in SETUP, purchase UI + API |
| ShopAuthenticatedPurchaseE2eTest | ShopAuthenticatedUiIT | Existing local fixture sign-in in SETUP, purchase UI + API |

| Stage | Shared coverage |
|---|---|
| Catalog | Layout, filters, product grid and exact product selection |
| Purchase | Quantity, cart, identity, billing, payment and invoice confirmation |
| UI checks | Rendered controls and enabled inputs accompany value checks |

Price captured before checkout independently determines expected cart and order totals using BigDecimal.

| Boundary | Required agreement | Negative control |
|---|---|---|
| Search → product | Configured name, result membership, selected route and API id | Unrelated search or detail response |
| Product → cart | Product id, quantity, unit price, line and grand total | Wrong request product or quantity |
| Payment → order | One successful payment check, one confirmation mutation | No automatic mutation retry |
| UI → API invoice | Active cart, nonblank text order ID, one matching invoice and exact numeric total | Boolean or numeric order ID, ambiguous invoice or mismatched total |

- **Capture.** Admit traffic from the configured API origin. The request-start fence excludes delayed responses from older operations.
- **Privacy.** Retain redacted JSON, with credentials, tokens and raw request headers excluded.
- **Scope.** The public deployment creates synthetic accounts and orders. This selection covers purchases and reads invoices.
- **Component proof.** Recording ports and pure inputs exercise framework controls. Qualify application behavior on the public deployment.

<details>
<summary><strong>Prepare the existing-account fixture once</strong></summary>

The explicit setup command creates one synthetic demo account when the ignored local fixture is missing. It never logs credential values or retries registration automatically.

Preserve this local file for subsequent runs; execution order must not create dependencies between tests.

- Before a full selection, verify the exact configured product is in stock in the public demo.
- Keep the same product for both engines and preserve evidence if the fixture is unavailable.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-shop/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.shop.service.ShopFixtureBootstrap'
```

Set `ATF_SHOP_PRODUCT_NAME` to the exact name of an in-stock purchase product before qualification. Keep that product and quantity for both engines and record the selected identity with the original results.

The product heading and ECO badge are read separately. The name comparison remains exact and the selected route and API identity are still checked.

The application settings are [project-relative](../config/practice-shop.properties). The generated account belongs in config/practice-shop-account.local.properties and stays outside version control.

For an isolated ToolShop, set `ATF_SHOP_API_URL` to its HTTPS API origin before preparing the account. Pass `-Dapp.base.url` with the UI address when running Maven.

</details>

[Stages and controls](../atf-shop/README.md), [shared test sources](../atf-shop/src/test/java/com/atf/shop/ui) and [test strategy](testing/README.md) provide the implementation routes.

- **Reset.** When the demo invalidates the account, retain the stale fixture outside the project, prepare a replacement explicitly and verify sign-in before qualification.
- **Failure.** Keep the original UI cause and browser response together when registration or sign-in fails. Account creation and mutations require an explicit operation.
- **Parity.** The two qualified runs used Pliers at the same price and quantity. Each kept the product ID it observed, including after a catalog reset. [Qualified Shop evidence](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)
