# Rapoarte Extent acceptate

<a id="read-shop-report"></a>

## Cum citești un raport Shop

Descarcă raportul Extent din [rezultatele Shop](#shop-pliers-flow-parity) și deschide-l în browser. Caută scenariul după titlu.

- **Acțiuni.** Urmărește pașii din browser, de la pregătire la corpul testului. Un clic consemnează o acțiune.
- **Validări.** Compară valoarea așteptată cu cea observată la fiecare aserțiune. Fluxul exclusiv UI grupează comparațiile într-o singură validare.
- **Dovadă API.** În scenariile cu verificări API, găsești cererea din browser, răspunsul și comparațiile făcute pe baza lor.
- **Verdict.** Regăsește scenariul în rezultatul JUnit XML. Audit JSON păstrează pașii și comparațiile în ordine, pentru o verificare independentă.

<a id="shop-pliers-flow-parity"></a>

## Calificarea fluxului Shop

Cele șase scenarii au trecut pe fiecare motor. Cumpărările au folosit două bucăți Pliers din stoc, iar scenariile de cont au folosit conturi sintetice proaspete. Sursa fiecărei rulări a fost verificată.

[Manifestul rulărilor](shop-pliers-flow-parity/manifest.json)

| Motor | Extent | Rezultat nativ | Audit și timpi |
| --- | --- | --- | --- |
| Playwright | [Extent](shop-pliers-flow-parity/playwright/extent-report.html) | [JUnit XML](shop-pliers-flow-parity/playwright/TEST-junit-jupiter.xml) | [Audit JSON](shop-pliers-flow-parity/playwright/audit.json) · [Timpi](shop-pliers-flow-parity/playwright/lifecycle.json) |
| Selenium | [Extent](shop-pliers-flow-parity/selenium/extent-report.html) | [JUnit XML](shop-pliers-flow-parity/selenium/TEST-junit-jupiter.xml) | [Audit JSON](shop-pliers-flow-parity/selenium/audit.json) · [Timpi](shop-pliers-flow-parity/selenium/lifecycle.json) |

<a id="shop-pliers-20261209"></a>

## Șase scenarii Shop pe Playwright și Selenium

Rularea din 9 decembrie 2026 a trecut 6/6 pe fiecare motor pe revizia `a882c8b`. Fiecare rulare a folosit două produse Pliers din stoc și un cont sintetic proaspăt în instanța izolată Toolshop Sprint 5.

[Manifestul](shop-pliers-20261209/manifest.json) leagă fișierele originale, revizia și datele de intrare.

| Motor | Raport Extent | Comparații | Rezultat nativ |
| --- | --- | --- | --- |
| Playwright | [Extent](shop-pliers-20261209/playwright/extent-report.html) | [Audit](shop-pliers-20261209/playwright/audit.json) | [6/6](shop-pliers-20261209/playwright/TEST-junit-jupiter.xml) |
| Selenium | [Extent](shop-pliers-20261209/selenium/extent-report.html) | [Audit](shop-pliers-20261209/selenium/audit.json) | [6/6](shop-pliers-20261209/selenium/TEST-junit-jupiter.xml) |

Lotul păstrat **20261203-082131** aparține reviziei `2395ba2`. Pentru o calificare actuală, urmează [strategia de testare](../../docs/testing/README.md) și [ghidul rezultatelor](../../docs/testing/Results.md).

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

Publicarea cere rezultate native complete ale framework-ului pentru ambele ediții, fără eșecuri, erori sau teste omise.

Fiecare scenariu a fost revizuit în TAB MCP la 1100 px, cu toate comparațiile UI/API și rândurile Actions reconciliate cu auditul original.

Calificarea framework-ului și revizia rapoartelor rămân dovezi distincte.

Execuția a folosit cache-uri pregătite de browser și un buget explicit de observație UI de 60 de secunde. Costurile achiziției, pregătirii, eliberării și sesiunii de raportare sunt măsurate separat.

Disponibilitatea demo-ului public și încărcarea gazdei rămân limite; această selecție nu stabilește performanța universală sau alte viewport-uri.

Fișierele publicate sunt cele două rapoarte originale. XML-ul nativ, jurnalul auditului, măsurătorile, capturile de randare și recipisele se păstrează în dosarul extern al rulării. [Responsabilitate și retenție](../README.md).
