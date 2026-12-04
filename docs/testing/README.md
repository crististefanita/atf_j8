# Strategia de testare

Verifică un contract la cel mai mic nivel care îi poate observa eșecul. Componentele
și guvernanța protejează framework-ul; cele șase scenarii comune existente observă
aplicația publicată prin Playwright sau Selenium.

```mermaid
flowchart LR
    Case["Test business comun"] --> Choice{"ui.engine"}
    Choice --> PW["Playwright"]
    Choice --> SE["Selenium"]
    PW --> Site["Practice Shop"]
    SE --> Site
    Site --> Facts["UI observat și API pasiv"]
    Facts --> Verdict["Comparații independente"]
    Verdict --> Report["Dovezi Extent"]
```

<details>
<summary><strong>Legendă — selecție și dovezi</strong></summary>

- Selecția furnizorului schimbă mecanica browser-ului, păstrând aceeași metodă și aceleași valori așteptate.
- Scenariile UI-only dețin dovezi UI; scenariile UI+API corelează schimburile pasive din acel browser.
- Observarea paginii sau finalizarea unei acțiuni nu reprezintă acceptanță; comparația independentă decide verdictul.

</details>

<details>
<summary><strong>Referințe — selecție și ciclu de viață</strong></summary>

[Selecția aplicației](../../atf-governance/contracts/shop/evidence-contract.json); [Controale native ale ciclului de viață](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Contractul scenariilor](../PracticeShop.md).

</details>

## Matrice detaliată module × niveluri de testare

Rândurile trimit la modulele declarate în [reactorul Maven](../../pom.xml). [Versiunea HTML](ATF_TestingGuide.html) are o coloană pentru fiecare nivel.

| Modul | Niveluri implicite | Niveluri la cerere | Granița verificată |
|---|---|---|---|
| [atf-core](../../atf-core/README.md) | Unitar, Componentă | — | Configurație, căi relative la rădăcină și păstrarea cauzelor |
| [atf-api](../../atf-api/README.md) | Unitar, Componentă, Integrare | — | Termene HTTP, anonimizare și dovezi pasive |
| [atf-ui](../../atf-ui/README.md) | Componentă | — | Observări, validare și diagnosticarea traficului pasiv |
| [atf-playwright](../../atf-playwright/README.md) | Componentă | Integrare · browser local | Captură Playwright, eliberarea resurselor și operații în browser |
| [atf-selenium](../../atf-selenium/README.md) | Componentă | Integrare · browser local | Captură Selenium, responsabilitatea driverului și operații în browser |
| [atf-reporting](../../atf-reporting/README.md) | Componentă, Integrare | — | Publicare Extent, valori de audit și rezultate terminale |
| [atf-junit](../../atf-junit/README.md) | Unitar, Componentă, Integrare | — | Runner nativ, pregătire, omitere și eliberare amânată |
| [atf-shop-contracts](../../atf-shop-contracts/README.md) | Unitar | — | Așteptări pentru comandă, totaluri și reguli pentru dovezi API |
| [atf-shop](../../atf-shop/README.md) | Componentă | E2E · Shop | Componente de cont și checkout, parcursuri de cumpărare în aplicație |
| [atf-rag](../../atf-rag/README.md) | Componentă | — | Domeniul surselor, identitatea octeților și intervalele citărilor |
| [atf-governance](../../atf-governance/README.md) | Unitar, Componentă, Integrare | — | Responsabilități, documentație și admiterea dovezilor păstrate |

<details>
<summary>Legendă — niveluri și selecții</summary>

- `—` — modulul nu declară o verificare pentru acea selecție.
- Unitar — o regulă izolată. Componentă — granița publică a modulului cu date și colaboratori controlați.
- Integrare — colaborare reală, cum ar fi runnerul nativ, biblioteca de raportare sau browserul. Probele în browserul local se selectează explicit.
- `Shop` — selecție E2E explicită pe aplicația demonstrativă. Aceleași metode rulează cu Playwright sau Selenium.

</details>

Catalogul precizează revizia, cele șase metode și limitele rulării acceptate pentru ambele motoare. [Catalogul dovezilor](../../artifacts/reports/README.md).

## Alege nivelul care poate observa eșecul

| Nivel | Ce decide | Limita dovezii |
|---|---|---|
| Componente | Contractele configurației, capturării traficului, mapării evenimentelor și ciclului de viață | Intrările controlate nu califică aplicația publicată |
| Guvernanță | Limitele sursei, structura documentației și integritatea dovezilor | O structură validă nu demonstrează corectitudinea semantică completă |
| Aplicație | Identitatea din catalog și cele cinci intenții de cumpărare existente | Fiecare selecție reală de motor cere propriile rezultate native |
| Revizia artefactelor | Concordanța HTML-ului original cu auditul și rezultatele native | Admiterea DOM și lizibilitatea randării sunt verificări separate |

## Selecția existentă a aplicației

| Scenariu | Modul dovezilor | Întrebarea de acceptanță |
|---|---|---|
| Identitatea din catalog | UI_ONLY | Produsul selectat își păstrează identitatea pe pagina de detalii? |
| Cumpărare ca vizitator | UI_API | Dovezile UI și API pasive corespund așteptărilor independente ale comenzii? |
| Cumpărare ca vizitator doar prin UI | UI_ONLY | UI-ul satisface așteptările declarate ale cumpărării? |
| Flux UI consolidat | UI_ONLY | Un singur checkpoint UI consolidat păstrează toate așteptările fluxului în ordine? |
| Cumpărare cu un cont nou | UI_API | După înregistrarea explicită, dovezile cumpărării rămân corelate? |
| Cumpărare cu un cont existent | UI_API | După autentificarea explicită, dovezile cumpărării rămân corelate? |

[Contractul aplicației](../PracticeShop.md) deține pregătirea contului și aserțiunile
exacte. UI-only nu implică un verdict API. Operațiile de cont din setup sunt
distincte de checkpoint-urile cumpărării; furnizorii nu repetă mutații pentru a repara dovezile.

## Leagă operațiile UI de dovezi

Matricea atribuie responsabilitatea dovezilor necesare. Componentele cu browsere reale califică mecanica motoarelor prin pagini locale și trafic controlat. Metodele Shop existente verifică integrarea completă a furnizorului și ciclului de viață cu aplicația publicată. [Feedback-ul activ](../feedback/README.md) păstrează verificările rămase.

Fiecare operație expusă prin `UiEngine` are un singur rând de dovezi. Aceeași regulă se aplică lui `await`. Governance Kit semnalează operațiile lipsă sau repetate și linkurile din afara directoarelor de test permise. Verificarea documentației confirmă existența fișierelor indicate.

| Operație și sursă | Dovadă de componentă | Observație E2E existentă | Responsabil |
|---|---|---|---|
| `navigate`, `click`, `text`, `currentUrl`, `screenshot` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Controalele cu browser local [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java): URL local, clic/text și semnătură PNG | [Selecția de catalog](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) exercită [parcursul](../../atf-shop/src/main/java/com/atf/shop/flow/ShopJourney.java); [acțiunile comune](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) păstrează capturile punctelor de control | Contract UI; mecanica furnizorilor |
| `fill`, `select`, `observe` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Controale locale [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java): text/dată editabile, refuz și remediere pentru câmpuri dezactivate/doar în citire, prima potrivire și numărul total | [Înregistrarea](../../atf-shop/src/test/java/com/atf/shop/ui/ShopNewAccountUiIT.java) și [finalizarea comenzii](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) folosesc controalele comune | Contract UI; mecanica furnizorilor |
| `captureTraffic`, `trafficMarker`, `trafficSince`, `trafficDiagnosticsSince` — [jurnal](../../atf-api/src/main/java/com/atf/api/TrafficJournal.java) | Controale de [jurnal](../../atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java), [Selenium](../../atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java) și [Playwright](../../atf-playwright/src/test/java/com/atf/playwright/DurableTrafficTest.java): origine, limită la pornirea cererii, corp întârziat/indisponibil și cerere eșuată | [Achiziția UI+API](../../atf-shop/src/test/java/com/atf/shop/ui/ShopPurchaseUiIT.java) corelează dovezile comenzii cu așteptări independente și explică lipsurile capturii | Jurnal API; captura furnizorilor |
| `await` — [observație numită](../../atf-ui/src/main/java/com/atf/ui/UiActions.java) | [Controale UI](../../atf-ui/src/test/java/com/atf/ui/UiContractTest.java) și [controale de raport](../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java): expirare, excepție de observare și întrerupere | [Autentificarea](../../atf-shop/src/test/java/com/atf/shop/ui/ShopAuthenticatedUiIT.java) și pregătirea achiziției așteaptă stările declarate ale aplicației | Semantica eșecurilor UI; prezentarea Reporting |
| `description`, `close` — [port neutru](../../atf-ui/src/main/java/com/atf/ui/UiEngine.java) | Controalele cu browser local verifică descrierea și închiderea repetată. [Controalele furnizorului](../../atf-selenium/src/test/java/com/atf/selenium/ProviderTest.java) verifică politica de transport. [Controalele Jupiter](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java) verifică păstrarea cauzei | [Catalogul](../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java) și [fiecare invocare selectată](../../atf-governance/contracts/shop/evidence-contract.json) înregistrează motorul și durata eliberării | Resursele furnizorilor și ciclul de viață Jupiter |

<details>
<summary><strong>Rețetă de execuție — componente locale cu browser, selectate explicit</strong></summary>

Pregătește cache-ul de browser potrivit SDK-ului Playwright și indică-l prin `PLAYWRIGHT_BROWSERS_PATH`. Setează `ATF_CHROME_BINARY` și `ATF_CHROMEDRIVER_BINARY` la executabilele Selenium pregătite și compatibile; comanda transmite aceste variabile ale rețetei prin proprietățile publice ale binarelor.

Rulează motoarele separat din rădăcina reactorului pentru ca proprietatea binarului Selenium să nu înlocuiască alegerea cache-ului Playwright. Aceste pagini locale nu navighează la aplicație și nu califică pornirea completă a furnizorului.

```powershell
mvn -B -ntp '-DskipTests' install
mvn -B -ntp -pl atf-selenium `
  '-Dtest=*BrowserComponentIT' `
  "-Dui.browser.binary=$env:ATF_CHROME_BINARY" `
  "-Dui.driver.binary=$env:ATF_CHROMEDRIVER_BINARY" test
mvn -B -ntp -pl atf-playwright '-Dtest=*BrowserComponentIT' test
```

</details>

## Potrivește schimbarea cu dovada sa

| Responsabil schimbat | Verificare necesară | Păstrează neschimbat |
|---|---|---|
| Runtime executabil, scenariu sau setări publice | Controalele responsabilului și selecțiile existente de motoare afectate | Așteptările independente și cauzele originale ale erorilor |
| Algoritm RAG sau de guvernanță | Probele relevante de respingere/reparare și verificarea framework-ului | Dovezile originale ale aplicației, când toate hashurile intrărilor executabile corespund |
| Documentație | Revizia sursei, controalele structurale și auditul real al perechilor | Faptele tehnice, sensul rețetelor și corespondența căilor EN/RO |
| Publicația comună de guvernanță | Dovezi ale producătorului, JAR încărcat, domeniu admis și descoperire nativă păstrată | Politici locale și dovezi istorice; schimbarea POM-ului nu reacceptă o execuție veche |
| Publicația Reporting | Dovezile producătorului, controalele consumatorului și revizia randării originale | Perechea publicată exactă și valorile auditului scrise în sursă |

Verificarea implicită rulează probe unitare, de componentă, de integrare locală și de guvernanță fără a porni browsere.
Selectează explicit componentele cu browser local. Profilul ui adaugă cele șase metode
ale aplicației; nu creează surse de teste separate pentru Selenium și Playwright.
Rezultatele curente ale framework-ului și execuțiile istorice au locuri distincte în
[catalogul artefactelor](../../artifacts/README.md).

<details>
<summary><strong>Rețete de execuție — selecția implicită și motoarele existente</strong></summary>

Execută din rădăcina reactorului după respectarea [configurației](../architecture/Configuration.md)
și a [cerințelor contului](../PracticeShop.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
```

Pentru o rulare limitată la Shop, instalează mai întâi dependențele modulului. Aplică filtrul de clase doar modulului Shop, astfel încât fiecare dependență să își păstreze propria selecție de teste.

```powershell
mvn -B -ntp -pl atf-shop -am '-DskipTests' install
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=playwright' verify
mvn -B -ntp -pl atf-shop -Pui '-Dtest=*UiIT' '-Dui.engine=selenium' verify
```

După mutarea responsabilității resurselor, folosește o construcție curată a modulului
pentru ca resursele șterse să nu rămână în classpath-ul incremental. Păstrează
diagnosticele nereușite în afara release-urilor calificate; un hash nou nu reprezintă o execuție nouă.

</details>

## Interpretarea rezultatelor

| Rezultat | Interpretare | Limită de revizie |
|---|---|---|
| PASS | Ciclul de viață și comparațiile deținute au trecut | Un test UI fără comparații nu poate deveni PASS |
| FAIL | Cauza operației, comparației sau ciclului de viață rămâne vizibilă | Eliberarea reușită nu șterge eșecul corpului |
| SKIP | Omiterea explicită sau anularea consumatorului rămâne distinctă | Inițializarea eșuată și curățarea eșuată nu devin SKIP |
| Controale negative | Testul exterior a confirmat respingerea și repararea așteptate | Diagnosticele FAIL interioare nu sunt execuții suplimentare ale aplicației |

Califică motoarele secvențial și reconciliază clasa, metoda și identitatea sursei,
nu doar numărul de teste. Memoria procesului JVM nativ este separată de browser;
inițializarea, comparațiile și eliberarea au dovezi și costuri distincte.

[Pregătirea furnizorului](../../atf-playwright/README.md#browser-preparation) deține
instalarea Chromium; [bunele practici](../architecture/BestPractices.md) dețin redactarea testelor.

[Interpretarea rezultatelor](Results.md) explică citirea rezultatelor și dovezilor originale.

## Bugete de pornire și eliberare

Rulează selecția existentă completă o singură dată pe motor, într-un JVM secvențial. JVM-ul reutilizează clasele Java încărcate și o sesiune de raportare; fiecare invocare pornește și eliberează în continuare resursele SDK/browser ale furnizorului său. Cache-urile de browser pregătite exclud prima instalare din această calificare.

| Fază măsurată | Plafon de calificare | Responsabilitate |
|---|---|---|
| Achiziție browser | 90 s pentru prima invocare; apoi 60 s | Provider-ul selectat și gazda/SDK-ul |
| Pregătire scenariu | Măsurată separat | Fixture-ul aplicației și operațiile sale limitate |
| Eliberare browser | 90 s pe invocare | Provider-ul selectat și gazda/SDK-ul |
| Deschidere / închidere raport | 30 s / 60 s pe selecție | Adaptorul Reporting comun |

Acestea sunt plafoane operaționale cu acoperire delimitată, nu garanții de viteză pe orice calculator. Măsurătorile monotone și selecția nativă exactă trebuie să însoțească acceptarea. Păstrează depășirea unui buget și investighează gazda, SDK-ul și responsabilul resursei înainte să modifici o limită. Timeout-ul observației aplicației este un contract separat al configurației.

Prima invocare este la rece în proces; cele următoare sunt la cald. Ordinea lor trebuie să corespundă auditului din sursă. Eșantioanele folosesc cache-uri SDK/browser pregătite; nu măsoară instalarea pe un calculator curat. Înregistrează condițiile eșantioanelor și costurile măsurate în dovezile externe de calificare. Pregătirea aplicației poate conține mai multe operații UI limitate, deci totalul ei este înregistrat separat de achiziția browser-ului.
