# Practice Shop — scenarii și servicii ale aplicației

Acest modul deține intenția aplicației de la selecția din catalog la confirmarea
facturii. Paginile și etapele folosesc [contractele Shop](../atf-shop-contracts/README.md).
Cele șase metode JUnit aleg Playwright sau Selenium prin configurație.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Tests["Șase scenarii comune"] -->|folosesc| Pages["Catalog și cumpărare"]
    Pages -->|apelează| UI["Contract UI neutru"]
    UI -->|expune| Facts["Fapte UI și API"]
    Facts -->|se compară cu| Compare["Așteptări independente"]
    Compare -->|înregistrează| Report["Puncte auditate"]
```

<details>
<summary><strong>Legendă — responsabilitatea aplicației și a dovezilor</strong></summary>

- Scenariile compun helper-ele aplicației; furnizorii oferă mecanica prin contractul UI neutru.
- Comparațiile de domeniu dețin valorile așteptate, inclusiv identitatea, cantitatea și totalurile monetare independente.
- Metodele UI-only declară dovezi UI; metodele UI+API corelează schimburile din același browser fără repetarea mutațiilor.

</details>

<details>
<summary><strong>Referințe — responsabili executabili și selecție calificată</strong></summary>

[Intrarea catalogului](src/test/java/com/atf/shop/ui/CatalogUiIT.java); [Parcursul cumpărării](src/main/java/com/atf/shop/flow/ShopJourney.java); [Politica dovezilor](../atf-governance/contracts/shop/evidence-contract.json).

</details>

## Responsabilitatea surselor

| Zonă | Deține | Limită |
|---|---|---|
| src/main — pages și flow | Controalele catalogului, etapele comune și compoziția parcursului | Tipuri UI neutre; fără importuri de runner sau SDK de furnizor |
| src/main — validation | Atașează comparațiile la punctele de control UI | [Contractele Shop](../atf-shop-contracts/README.md) definesc valorile așteptate |
| src/main — service și config | Pregătesc datele sintetice și încarcă setările Shop | [Adaptorul UI](../atf-ui/README.md) selectează schimburile observate |
| src/test — flow | [Cont](src/test/java/com/atf/shop/flow/AccountStageTest.java), [checkout](src/test/java/com/atf/shop/flow/CheckoutStageTest.java) și [ciclul scenariului](src/test/java/com/atf/shop/flow/ShopJourneyTest.java) | Verifică fluxul prin portul UI local |
| src/test — ui | Aceleași șase metode adnotate ale aplicației pentru oricare motor | Activare explicită; fără surse de teste duplicate pe motor |
| [Politica de guvernanță](../atf-governance/contracts/shop/evidence-contract.json) | Deținută separat de atf-governance | Fără politici sau teste de guvernanță în execuția Shop |

Dependențele de compoziție JUnit, Playwright și Selenium folosesc scope test.
Modulul publicat conține cod reutilizabil al aplicației; scenariile adnotate rămân
surse locale de test. [Contractul scenariilor](../docs/PracticeShop.md) deține
limita business exactă, pregătirea contului și setările aplicației.

### Dovezi de componentă pentru cont și checkout

| Caz | Dovadă verificată |
|---|---|
| Cont autentificat și pregătit | Titlul confirmat din citirea stabilizată, corelat cu autentificarea acceptată |
| Autentificare acceptată și cont nepregătit | Eșecul inițial al așteptării UI și schimbul acceptat într-un punct de control separat |
| Autentificare respinsă, HTTP 401 | 200 așteptat, 401 observat și o singură trimitere a datelor de autentificare |
| Comandă respinsă, HTTP 409 | HTTP 2xx așteptat, 409 observat, confirmare lipsă și o singură mutație capturată |

Probele verifică evenimentele de audit tipizate prin portul UI local. Cazurile de eșec păstrează cauza principală și atașează eroarea punctului de control ca diagnostic secundar.

## Verificare și citirea rapoartelor

Verificarea implicită execută controalele de componentă ale modulului. Profilul ui
adaugă cele șase scenarii reale existente ale aplicației. Înregistrarea contului nou
și autentificarea contului existent au loc în SETUP, înaintea checkpoint-urilor cumpărării.

Pentru modificări de stil, aplică profilul Checkstyle publicat ambelor seturi de surse Java din Shop. Păstrează XML-ul original și confirmă că cititorul comun a verificat inventarul complet. Rulează din nou testele de componentă Shop. [Profilul de calitate și dovezile](../docs/governance/ATF_Governance_Library.md)

<details>
<summary><strong>Controalele responsabilului și selecțiile existente de motoare</strong></summary>

Execută din rădăcina reactorului după respectarea [cerințelor scenariilor](../docs/PracticeShop.md).

```powershell
mvn -B -ntp -pl atf-shop -am verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=playwright' verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=selenium' verify
```

Folosește [strategia de testare](../docs/testing/README.md) pentru cel mai mic nivel de dovadă.
Citește HTML-ul original al aplicației prin [catalogul rapoartelor](../artifacts/README.md).

</details>
