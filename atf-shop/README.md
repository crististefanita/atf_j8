# Practice Shop — scenarii și servicii ale aplicației

Acest modul deține intenția aplicației de la selecția din catalog la confirmarea
facturii. Paginile și etapele folosesc [contractele Shop](../atf-shop-contracts/README.md).
Cele șase metode JUnit aleg Playwright sau Selenium prin configurație.

```mermaid
flowchart LR
    Tests["Șase scenarii comune"] --> Pages["Pagini și etape de cumpărare"]
    Pages --> UI["Contract UI neutru"]
    UI --> Facts["Observații UI și API pasiv"]
    Facts --> Compare["Așteptări independente"]
    Compare --> Report["Checkpoint-uri Extent auditabile"]
```

<details>
<summary>Legendă — responsabilitatea aplicației și a dovezilor</summary>

- Scenariile compun helper-ele aplicației; furnizorii oferă mecanica prin contractul UI neutru.
- Comparațiile de domeniu dețin valorile așteptate, inclusiv identitatea, cantitatea și totalurile monetare independente.
- Metodele UI-only declară dovezi UI; metodele UI+API corelează schimburile din același browser fără repetarea mutațiilor.

</details>

<details>
<summary>Referințe — responsabili executabili și selecție calificată</summary>

[Intrarea catalogului](src/test/java/com/atf/shop/ui/CatalogUiIT.java); [Parcursul cumpărării](src/main/java/com/atf/shop/flow/ShopJourney.java); [Contractul de revizie](../atf-governance/contracts/shop/README.md).

</details>

## Responsabilitatea surselor

| Zonă | Deține | Limită |
|---|---|---|
| src/main — pages și flow | Controalele catalogului, etapele comune și compoziția parcursului | Tipuri UI neutre; fără importuri de runner sau SDK de furnizor |
| src/main — validation | Atașează comparațiile la punctele de control UI | [Contractele Shop](../atf-shop-contracts/README.md) definesc valorile așteptate |
| src/main — service și config | Pregătesc datele sintetice și încarcă setările Shop | [Adaptorul UI](../atf-ui/README.md) selectează schimburile observate |
| src/test — flow | [Etapa de cont](src/test/java/com/atf/shop/flow/AccountStageTest.java) și [lifecycle-ul scenariului](src/test/java/com/atf/shop/flow/ShopJourneyTest.java) | Verifică fluxul prin portul UI local |
| src/test — ui | Aceleași șase metode adnotate ale aplicației pentru oricare motor | Activare explicită; fără surse de teste duplicate pe motor |
| [Politica de guvernanță](../atf-governance/contracts/shop/README.md) | Deținută separat de atf-governance | Fără politici sau teste de guvernanță în execuția Shop |

Dependențele de compoziție JUnit, Playwright și Selenium folosesc scope test.
Modulul publicat conține cod reutilizabil al aplicației; scenariile adnotate rămân
surse locale de test. [Contractul scenariilor](../docs/PracticeShop.md) deține
limita business exactă, pregătirea contului și setările aplicației.

## Verificare și citirea rapoartelor

Verificarea implicită execută controalele de componentă ale modulului. Profilul ui
adaugă cele șase scenarii reale existente ale aplicației. Înregistrarea contului nou
și autentificarea contului existent au loc în SETUP, înaintea checkpoint-urilor cumpărării.

Pentru modificări de stil, aplică profilul Checkstyle publicat ambelor seturi de surse Java din Shop. Păstrează XML-ul original și confirmă că cititorul comun a verificat inventarul complet. Rulează din nou testele de componentă Shop. [Profilul de calitate și dovezile](../docs/ATF_Governance_Library.md)

<details>
<summary>Controalele responsabilului și selecțiile existente de motoare</summary>

Execută din rădăcina reactorului după respectarea [cerințelor scenariilor](../docs/PracticeShop.md).

```powershell
mvn -B -ntp -pl atf-shop -am verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=playwright' verify
mvn -B -ntp -Pui -pl atf-shop -am '-Dui.engine=selenium' verify
```

Folosește [strategia de testare](../docs/testing/README.md) pentru cel mai mic nivel de dovadă.
Citește HTML-ul original al aplicației prin [catalogul rapoartelor](../artifacts/README.md).

</details>
