# Practice Shop application services

Application stages express catalog, identity and checkout intent through the neutral UI contract. The same source executes on both engines; selectors, API routes and money oracles stay here rather than leaking into providers.

| Owner | Purpose | Proof |
|---|---|---|
| flow | Compose catalog, account and checkout stages | Explicit checkpoints and one attempt per mutation |
| pages | Common CSS/XPath controls | Same selectors on Playwright and Selenium |
| validation | Independent price × quantity, invoice identity and API correlation | Component negatives reject unrelated or inconsistent observations |
| service | Passive browser API selection and explicit account preparation | Request-start fences; fixture preparation is separate |
| config | Project-owned product, address and ignored account fixture | Fail on missing or unknown settings |

UI-only variants publish no API assertions. Passive traffic may still settle asynchronous address lookup; it does not change their evidence scope. New-account registration and existing-account sign-in happen in SETUP, before purchase checkpoints.

[Scenario contract](../docs/PracticeShop.md), [settings](../config/practice-shop.properties), [negative controls](src/test/java/com/atf/shop/ShopContractTest.java) and [business tests](../atf-tests/README.md) define the transfer boundary.
