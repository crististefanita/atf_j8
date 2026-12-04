# Contracte Shop

Biblioteca interpretează schimburi HTTP deja capturate și calculează așteptările independente pentru comandă. Depinde de Core și API, iar Shop folosește regulile în fluxurile sale.

| Componentă | Verificare |
|---|---|
| Reguli API Shop | [Probe de componentă](src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java) pentru cont, produs, coș, plată și corelarea facturii |
| Așteptări pentru comandă | [Probe de componentă](src/test/java/com/atf/shop/contracts/OrderExpectationTest.java) pentru totaluri și identificatori de factură |

Probele rulează local pe date construite în test. [Scenariile de aplicație](../atf-shop/README.md) compun aceste contracte cu observațiile browserului.
