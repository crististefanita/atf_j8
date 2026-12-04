# Shop contracts

The library interprets captured HTTP exchanges and computes independent order expectations. It depends on Core and API, and Shop uses the rules in its flows.

| Component | Verification |
|---|---|
| Shop API rules | [Component checks](src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java) for accounts, products, cart, payment and invoice correlation |
| Order expectations | [Component checks](src/test/java/com/atf/shop/contracts/OrderExpectationTest.java) for totals and invoice identifiers |

Checks run locally with data constructed by the tests. [Application scenarios](../atf-shop/README.md) combine these contracts with browser observations.
