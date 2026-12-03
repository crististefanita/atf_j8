# Release final — 20261203-082131

Aceleași șase metode existente au trecut pe ambele motoare reale, printr-o singură selecție nativă pe motor. Fiecare HTML este raportul original complet al motorului, cu navigare între scenarii și rezultate independente.

| Motor | Raport original |
|---|---|
| Playwright | [Extent](playwright/extent-report.html#test-view) |
| Selenium | [Extent](selenium/extent-report.html#test-view) |

| Metodă existentă |
|---|
| `com.atf.shop.ui.CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage` |
| `com.atf.shop.ui.ShopAuthenticatedUiIT#existingAccountCanCompletePurchase` |
| `com.atf.shop.ui.ShopNewAccountUiIT#newAccountCanCompletePurchase` |
| `com.atf.shop.ui.ShopPurchaseUiIT#configuredGuestCanCompletePurchase` |
| `com.atf.shop.ui.ShopSingleFlowUiIT#configuredGuestCompletesOneUiOnlyFlow` |
| `com.atf.shop.ui.ShopUiOnlyPurchaseUiIT#configuredGuestCanCompletePurchaseWithUiEvidenceOnly` |

Publicarea cere rezultate native complete ale framework-ului pentru ambele ediții, fără eșecuri, erori sau teste omise. Fiecare scenariu a fost revizuit în TAB MCP la 1100 px, cu toate comparațiile UI/API și rândurile Actions reconciliate cu auditul original. Calificarea framework-ului și revizia rapoartelor rămân dovezi distincte.

Execuția a folosit cache-uri pregătite de browser și un buget explicit de observație UI de 60 de secunde. Costurile achiziției, pregătirii, eliberării și sesiunii de raportare sunt măsurate separat. Disponibilitatea demo-ului public și încărcarea gazdei rămân limite; această selecție nu stabilește performanța universală sau alte viewport-uri.

Sunt publicate doar cele două HTML-uri originale și ghidurile README. XML-ul nativ, auditurile JSON, ciclurile de viață, sursele fixate, capturile de viewport și recipisele de revizie rămân externe. [Rezultate și limite](../../../docs/testing/Results.md); [proprietatea catalogului](../../README.md).
