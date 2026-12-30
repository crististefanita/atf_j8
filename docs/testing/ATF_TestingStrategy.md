# Strategia de testare ATF

[Alegerea nivelului](#choose-test-level) · [Matricea modulelor](#module-test-matrix) · [Selecții native](#native-selections) · [Dovezi UI](#ui-operation-proof)

## Perimetru

Același contract Practice Shop este verificat cu Playwright și Selenium.

Aplicația deține valorile așteptate pentru produs, comandă și factură. Runnerul de teste și biblioteca de raportare transmit observațiile și verdictul.

<a id="choose-test-level"></a>

## Alege cel mai mic nivel util

Alege cel mai mic nivel care poate observa eșecul pe care vrei să-l distingi.

| Nivel | Ce verifică |
| --- | --- |
| Unitar | Configurarea și comparațiile de domeniu independente, pe intrări fixe. |
| Componentă | Pregătirea contului, refuzurile la checkout și adaptoarele browser cu intrări controlate. |
| Integrare | Lansatorul Jupiter real și ciclul raportării prin porturi care înregistrează apelurile. |
| E2E | Identitatea din catalog și fluxurile de achiziție existente pe Shop-ul configurat. |

Consultă [harta verificărilor](README.md) pentru cazurile existente. Aplică aceleași așteptări ambilor furnizori de browser.

<details>
<summary><strong>Verificarea în funcție de schimbare</strong></summary>

| Responsabil schimbat | Verificare necesară | Păstrează neschimbat |
|---|---|---|
| Runtime executabil, scenariu sau setări publice | Controalele responsabilului și selecțiile existente de motoare afectate | Așteptările independente și cauzele originale ale erorilor |
| Algoritm RAG sau de guvernanță | Probele relevante de respingere/reparare și verificarea framework-ului | Dovezile originale ale aplicației, când toate hashurile intrărilor executabile corespund |
| Documentație | Revizia sursei, controalele structurale și auditul real al perechilor | Faptele tehnice, sensul rețetelor și corespondența căilor EN/RO |
| Publicația comună de guvernanță | Dovezi ale producătorului, JAR încărcat, domeniu admis și descoperire nativă păstrată | Politici locale și dovezi istorice; schimbarea POM-ului nu reacceptă o execuție veche |
| Publicația Reporting | Dovezile producătorului, controalele consumatorului și revizia randării originale | Perechea publicată exactă și valorile auditului scrise în sursă |

</details>

<a id="module-test-matrix"></a>

## Matrice detaliată module × niveluri de testare

Matricea urmărește modulele declarate în [pom.xml](../../pom.xml).
✅ marchează acoperirea implicită a modulului. Linia marchează lipsa unei verificări declarate la acel nivel.
Consultă [selecțiile native](#native-selections) pentru a alege dovada necesară.

| Modul | Unitar | Componentă | Integrare | E2E | Granița verificată |
|---|:---:|:---:|:---:|:---:|---|
| [atf-core](../../atf-core/README.md) | ✅ | ✅ | — | — | Configurație, căi relative la rădăcină și păstrarea cauzelor |
| [atf-api](../../atf-api/README.md) | ✅ | ✅ | ✅ | — | Termene HTTP, anonimizare și dovezi pasive |
| [atf-ui](../../atf-ui/README.md) | — | ✅ | — | — | Observări, validare și diagnosticarea traficului pasiv |
| [atf-playwright](../../atf-playwright/README.md) | — | ✅ | [Local](#native-selections) | — | Captură Playwright, eliberarea resurselor și operații în browser |
| [atf-selenium](../../atf-selenium/README.md) | — | ✅ | [Local](#native-selections) | — | Captură Selenium, responsabilitatea driverului și operații în browser |
| [atf-reporting](../../atf-reporting/README.md) | — | ✅ | ✅ | — | Publicare Extent, valori de audit și rezultate terminale |
| [atf-junit](../../atf-junit/README.md) | ✅ | ✅ | ✅ | — | Runner nativ, pregătire, omitere și eliberare amânată |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | ✅ | — | — | — | Așteptări pentru comandă, totaluri și reguli pentru dovezi API |
| [atf-shop](../../atf-shop/README.md) | — | ✅ | — | [Shop](#native-selections) | Componente de cont și checkout, parcursuri de cumpărare în aplicație |
| [atf-rag](../../atf-rag/README.md) | — | ✅ | — | — | Domeniul surselor, identitatea octeților și intervalele citărilor |
| [atf-governance](../../atf-governance/README.md) | ✅ | ✅ | ✅ | — | Responsabilități, documentație și admiterea dovezilor păstrate |

- `Local` selectează proba de integrare în browser pe o pagină controlată.
- `Shop` selectează scenariile aplicației pe unul dintre cele două motoare.
- Verificările parametrizate și fișierele ajutătoare rămân în responsabilitatea modulului. Selecția de rulare stabilește cazurile executate.

<a id="native-selections"></a>

## Selecții existente

| Scop | Selecție | Dovadă |
|---|---|---|
| Contracte locale | [Selecția Maven implicită](../../pom.xml) | Rezultate native pentru module |
| Integrare browser | `*BrowserComponentIT` | [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) · [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) |
| Aplicația Shop | [Profilul `ui`](../../atf-shop/pom.xml) | Rezultatul nativ, auditul și raportul Extent al motorului |

[Verificarea selecțiilor](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) controlează inventarul modulelor și trimiterile către aceste declarații.

<a id="ui-operation-proof"></a>

## Leagă operațiile UI de dovezi

- Componentele cu browsere reale verifică mecanica motoarelor pe pagini și trafic controlate.
- Scenariile Shop verifică integrarea furnizorului cu aplicația și ciclul de viață.
- Fiecare operație expusă de `UiEngine` și `await` apare o singură dată în matrice.

| Operație și sursă | Dovadă de componentă | Observație E2E existentă | Responsabil |
|---|---|---|---|
| `navigate`, `click`, `text`, `currentUrl`, `screenshot` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Controalele cu browser local [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java): URL local, clic/text și semnătură PNG | [Selecția de catalog](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) exercită [parcursul](../../atf-shop/src/main/java/com/atf/shop/flow/ShopJourney.java); [acțiunile comune](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) păstrează capturile punctelor de control | Contract UI; mecanica furnizorilor |
| `fill`, `select`, `observe` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Controale locale [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java): text/dată editabile, refuz și remediere pentru câmpuri dezactivate/doar în citire, prima potrivire și numărul total | [Înregistrarea](../../atf-shop/src/test/java/com/atf/shop/ui/ShopNewAccountUiIT.java) și [finalizarea comenzii](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) folosesc controalele comune | Contract UI; mecanica furnizorilor |
| `captureTraffic`, `trafficMarker`, `trafficSince`, `trafficDiagnosticsSince` — [jurnal](../../atf-api/src/main/java/com/atf/api/TrafficJournal.java) | Controale de [jurnal](../../atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java), [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/DurableTrafficTest.java): origine, limită la pornirea cererii, corp întârziat/indisponibil și cerere eșuată | [Achiziția UI+API](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) corelează dovezile comenzii cu așteptări independente și explică lipsurile capturii | Jurnal API; captura furnizorilor |
| `await` — [observație numită](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) | [Controale UI](../../atf-ui/src/test/java/com/atf/ui/UiContractTest.java) și [controale de raport](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java): expirare, excepție de observare și întrerupere | [Autentificarea](../../atf-shop/src/test/java/com/atf/shop/ui/ShopAuthenticatedUiIT.java) și pregătirea achiziției așteaptă stările declarate ale aplicației | Semantica eșecurilor UI; prezentarea Reporting |
| `description`, `close`, `releasePhases` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Probele locale [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java) și [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java) verifică timpii pe faze și închiderea repetată. [Controalele furnizorului](../../atf-selenium/src/test/java/com/atf/selenium/ProviderTest.java) verifică politica de transport. [Controalele Jupiter](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java#L102-L112) verifică păstrarea cauzei | [Catalogul](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) și [fiecare invocare selectată](../../atf-governance/contracts/shop/evidence-contract.json) înregistrează motorul și durata eliberării | Resursele furnizorilor și ciclul de viață Jupiter |

[Verificarea matricei](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) semnalează operațiile omise sau repetate și referințele lipsă la testele de componentă ori Shop. Diagnosticul indică rândul, operația și remedierea.

<details>
<summary><strong>Rețetă de execuție — componente locale cu browser, selectate explicit</strong></summary>

- **Playwright.** Setează `PLAYWRIGHT_BROWSERS_PATH` la cache-ul pregătit pentru SDK-ul selectat.
- **Selenium.** Setează `ATF_CHROME_BINARY` și `ATF_CHROMEDRIVER_BINARY` la perechea compatibilă [Chrome for Testing](https://developer.chrome.com/docs/chromedriver/downloads/version-selection).
- Alege o versiune majoră Chrome acoperită de pachetele CDP Selenium din reactor. Rețeta transmite executabilele prin proprietățile publice ale binarelor.

Rulează motoarele separat din rădăcina reactorului pentru ca proprietatea binarului Selenium să nu înlocuiască alegerea cache-ului Playwright.

Aceste pagini locale nu navighează la aplicație și nu califică pornirea completă a furnizorului.

```powershell
mvn -B -ntp '-DskipTests' install
mvn -B -ntp -pl atf-selenium `
  '-Dtest=*BrowserComponentIT' `
  "-Dui.browser.binary=$env:ATF_CHROME_BINARY" `
  "-Dui.driver.binary=$env:ATF_CHROMEDRIVER_BINARY" test
mvn -B -ntp -pl atf-playwright '-Dtest=*BrowserComponentIT' test
```

</details>

## Interpretează și păstrează dovezile

`UI_ONLY` compară starea vizibilă a aplicației. `UI_API` corelează și schimburile selectate din browser cu așteptările independente.

La calificarea Shop, păstrează verdictul nativ, raportul Extent original și auditul aceleiași rulări. Un fixture local sau un raport izolat nu califică Shop-ul public.

O verificare de componentă acoperă intrările controlate. Fiecare selecție reală Shop furnizează propriul rezultat nativ pentru motorul ales.

Guvernanța verifică sursa, documentația și structura dovezilor. Revizuiește împreună HTML-ul original, auditul și rezultatele native, apoi verifică separat randarea.

[Interpretarea rezultatelor](Results.md) · [Rapoartele păstrate](../../artifacts/README.md) · [Registrul testelor](../governance/ATF_Test_Changes_Baseline.md)
