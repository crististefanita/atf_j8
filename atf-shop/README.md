# Practice Shop — scenarii și servicii ale aplicației

Acest modul deține intenția aplicației de la selecția din catalog la confirmarea
facturii. Paginile și etapele folosesc [contractele Shop](../atf-shop-contracts/README.md).
Cele șase metode JUnit aleg Playwright sau Selenium prin configurație.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Tests["Cazuri Shop"] -->|apelează| Pages["Helpere Shop"]
    Pages -->|folosesc| UI["Port UI"]
    Tests -->|definesc| Expected["Așteptări"]
    UI -->|observă| Check["Comparație UI / API"]
    Expected -->|fundamentează| Check
    Check -->|salvează| Report["Verificări Extent"]
```

<details>
<summary><strong>Legendă — responsabilitatea aplicației și a dovezilor</strong></summary>

- Scenariile compun helper-ele aplicației; furnizorii oferă mecanica prin contractul UI neutru.
- Comparațiile de domeniu dețin valorile așteptate, inclusiv identitatea, cantitatea și totalurile monetare independente.
- Metodele UI-only declară dovezi UI; metodele UI+API corelează schimburile din același browser fără repetarea mutațiilor.

</details>

<details>
<summary><strong>Referințe — responsabili executabili și selecție calificată</strong></summary>

[Intrarea catalogului](src/test/java/com/atf/shop/ui/CatalogUiIT.java); [Parcursul cumpărării](src/main/java/com/atf/shop/flow/ShopJourney.java).

</details>

<a id="find-a-check"></a>

## Găsește testul

| Contract | Cod | Test |
|---|---|---|
| **Factura la checkout** · Numărul facturii din răspunsul API coincide cu cel din confirmarea comenzii în UI. | [`ShopApiRules.order`](../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java#L89-L99) | [Refuză alt număr de factură chiar cu HTTP 201](../atf-shop-contracts/src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java#L27-L35) · [Cumpărare ca vizitator · UI+API](src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java#L14-L17) |
| **Navigarea în catalog** · Fișa produsului (pagina de detalii) păstrează identificatorul (ID) din URL-ul produsului selectat și îi afișează titlul (denumirea). | [`CatalogPage.openFirstProduct`](src/main/java/com/atf/shop/pages/CatalogPage.java#L21-L28) · [`ProductPage.expectProductDetailsFor`](src/main/java/com/atf/shop/pages/ProductPage.java#L22-L27) | Regresia respinge deschiderea fișei articolului greșit, cu alt ID, chiar dacă două articole au același nume afișat în lista de produse Shop. [`CatalogNavigationTest.refusesDifferentProductIdEvenWhenTheNameMatches`](src/test/java/com/atf/shop/pages/CatalogNavigationTest.java#L18-L60) · [Navigarea în catalog](src/test/java/com/atf/shop/ui/CatalogUiIT.java#L9-L18) |
| **Randarea la checkout** · Mesajele de plată și confirmare apar în elemente vizibile cu arie pozitivă. Testul consolidat păstrează ambele verificări în același checkpoint. | [Checkout](src/main/java/com/atf/shop/flow/CheckoutStage.java#L119-L147) · [ShopEvidence](src/main/java/com/atf/shop/validation/ShopEvidence.java#L27-L35) | [`ShopSingleFlowUiIT.configuredGuestCompletesOneUiOnlyFlow`](src/test/java/com/atf/shop/ui/ShopSingleFlowUiIT.java#L12-L17) |

<a id="shop-execution-receipt"></a>

- [Recipisa execuției Shop](../docs/testing/Results.md#match-original-shop-run) pentru rularea cerută.
- [Rapoartele originale Selenium și Playwright pentru F-078](../docs/testing/Results.md#shop-f078-original-reports) · [Originalele arhivate](../artifacts/README.md#shop-original-run).
- [Paritatea Shop la același punct de control (business checkpoint) și pentru același schimb API](../docs/testing/Results.md#shop-checkpoint-api-parity) trimite la observațiile și rezultatele originale ale testelor Selenium și Playwright. Cohorta arhivată acoperă același contract, inclusiv schimburile HTTP observate · [Arhiva nativă a cohortei](../artifacts/README.md#shop-checkpoint-parity).

## Responsabilitatea surselor

| Zonă | Deține | Limită |
|---|---|---|
| src/main — pages și flow | Controalele catalogului, etapele comune și compoziția parcursului | Tipuri UI neutre; fără importuri de runner sau SDK de furnizor |
| src/main — validation | Atașează comparațiile la punctele de control UI | [Contractele Shop](../atf-shop-contracts/README.md) definesc valorile așteptate |
| src/main — service și config | Pregătesc datele sintetice și încarcă setările Shop | [Adaptorul UI](../atf-ui/README.md) selectează schimburile observate |
| src/test — flow | [Cont](src/test/java/com/atf/shop/flow/AccountStageTest.java), [checkout](src/test/java/com/atf/shop/flow/CheckoutStageTest.java) și [ciclul scenariului](src/test/java/com/atf/shop/flow/ShopJourneyTest.java) | Verifică fluxul prin portul UI local |
| src/test — ui | Aceleași șase metode adnotate ale aplicației pentru oricare motor | Activare explicită; fără surse de teste duplicate pe motor |
| [Politica de guvernanță](../atf-governance/contracts/shop/evidence-contract.json) | Deținută separat de atf-governance | Fără politici sau teste de guvernanță în execuția Shop |

Dependențele de compoziție JUnit, Playwright și Selenium folosesc scope test. Modulul publicat conține cod reutilizabil al aplicației; scenariile adnotate rămân surse locale de test.

[Contractul scenariilor](../docs/PracticeShop.md) deține limita business exactă, pregătirea contului și setările aplicației.

### Dovezi de componentă pentru cont și checkout

| Caz | Dovadă verificată |
|---|---|
| Cont autentificat și pregătit | Titlul confirmat din citirea stabilizată, corelat cu autentificarea acceptată |
| Autentificare acceptată și cont nepregătit | Eșecul inițial al așteptării UI și schimbul acceptat într-un punct de control separat |
| Autentificare respinsă, HTTP 401 | 200 așteptat, 401 observat și o singură trimitere a datelor de autentificare |
| Comandă respinsă, HTTP 409 | HTTP 2xx așteptat, 409 observat, confirmare lipsă și o singură mutație capturată |

Probele verifică evenimentele de audit tipizate prin portul UI local. Cazurile de eșec păstrează cauza principală și atașează eroarea punctului de control ca diagnostic secundar.

## Verificare

- **Selecție.** Verificarea implicită rulează testele de componentă. Profilul UI adaugă cele șase scenarii ale aplicației.
- **Pregătirea contului.** Înregistrarea și autentificarea rulează în SETUP înainte de cumpărare.
- **Schimbări în surse.** Aplică profilul Checkstyle ambelor seturi Java din Shop, păstrează XML-ul original și verifică inventarul. Rulează din nou testele de componentă. [Dovezi de calitate](../docs/governance/ATF_Governance_Library.md)

<details>
<summary><strong>Controalele responsabilului și selecțiile existente de motoare</strong></summary>

Execută din rădăcina reactorului după respectarea [cerințelor scenariilor](../docs/PracticeShop.md).

```powershell
mvn -B -ntp -pl atf-shop -am verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=playwright' verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=selenium' verify
```

Folosește [strategia de testare](../docs/testing/README.md) pentru cel mai mic nivel de dovadă.

</details>
