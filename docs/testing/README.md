<a id="strategia-de-testare"></a>

# Inventarul verificărilor

[Strategia de testare](ATF_TestingStrategy.md) stabilește nivelurile și dovezile. Această pagină le leagă de selecțiile existente.

Verifică un contract la cel mai mic nivel care îi poate observa eșecul. Componentele
și guvernanța protejează framework-ul; cele șase scenarii comune existente observă
aplicația publicată prin Playwright sau Selenium.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Shop["Caz Shop"] -->|declară| Mode{"Mod"}
    Mode -->|UI_ONLY| UiFacts["Stare UI"]
    Mode -->|UI_API| ApiFacts["UI și HTTP"]
    UiFacts -->|compară| Verdict["Verdict"]
    ApiFacts -->|compară| Verdict
    Verdict -->|publică| Report["Extent HTML"]
```

<details>
<summary><strong>Legendă — selecție și dovezi</strong></summary>

- Configurația selectează motorul de browser. Scenariul păstrează metoda și valorile așteptate.
- Scenariul declară modul de verificare. `UI_ONLY` verifică starea observată în interfață. `UI_API` verifică și schimburile pasive corelate din aceeași sesiune de browser.
- Ambele rute compară observațiile cu așteptări independente înainte ca Extent să înregistreze verdictul.

</details>

<details>
<summary><strong>Referințe — selecție și ciclu de viață</strong></summary>

[Selecția aplicației](../../atf-governance/contracts/shop/evidence-contract.json); [Controale native ale ciclului de viață](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Contractul scenariilor](../PracticeShop.md).

</details>

## Harta verificărilor

[Ghidul de testare](ATF_TestingGuide.md) arată nivelurile, selecția și granița verificată pentru fiecare modul.

[Matricea operațiilor UI](ATF_TestingGuide.md#ui-operation-proof) arată verificările de componentă și scenariile existente care furnizează dovezi.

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

[Contractul aplicației](../PracticeShop.md) deține pregătirea contului și aserțiunile exacte. UI-only nu implică un verdict API.

Operațiile de cont din setup sunt distincte de checkpoint-urile cumpărării; furnizorii nu repetă mutații pentru a repara dovezile.

## Potrivește schimbarea cu dovada sa

| Responsabil schimbat | Verificare necesară | Păstrează neschimbat |
|---|---|---|
| Runtime executabil, scenariu sau setări publice | Controalele responsabilului și selecțiile existente de motoare afectate | Așteptările independente și cauzele originale ale erorilor |
| Algoritm RAG sau de guvernanță | Probele relevante de respingere/reparare și verificarea framework-ului | Dovezile originale ale aplicației, când toate hashurile intrărilor executabile corespund |
| Documentație | Revizia sursei, controalele structurale și auditul real al perechilor | Faptele tehnice, sensul rețetelor și corespondența căilor EN/RO |
| Publicația comună de guvernanță | Dovezi ale producătorului, JAR încărcat, domeniu admis și descoperire nativă păstrată | Politici locale și dovezi istorice; schimbarea POM-ului nu reacceptă o execuție veche |
| Publicația Reporting | Dovezile producătorului, controalele consumatorului și revizia randării originale | Perechea publicată exactă și valorile auditului scrise în sursă |

Verificarea implicită rulează probe unitare, de componentă, de integrare locală și de guvernanță fără a porni browsere. Selectează explicit componentele cu browser local.

[Shop Quick în CI](../../.github/workflows/shop-quick.yml) rulează probele existente pentru contractul Shop, UI, ciclul de viață JUnit și admiterea dovezilor. Artefactul păstrează rezultatele JUnit originale și [proba de reluare LangGraph](../RAG.md#langgraph-review).

Profilul ui adaugă cele șase metode ale aplicației; nu creează surse de teste separate pentru Selenium și Playwright.

Rezultatele curente ale framework-ului și execuțiile istorice au locuri distincte în [catalogul artefactelor](../../artifacts/README.md).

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

După mutarea responsabilității resurselor, rulează o construcție curată a modulului. Astfel, elimini resursele vechi din classpath-ul incremental.

Păstrează diagnosticele nereușite în afara release-urilor calificate. O amprentă nouă tot cere o execuție nativă.

</details>

## Interpretarea rezultatelor

| Rezultat | Interpretare | Limită de revizie |
|---|---|---|
| PASS | Ciclul de viață și comparațiile deținute au trecut | Un test UI fără comparații nu poate deveni PASS |
| FAIL | Cauza operației, comparației sau ciclului de viață rămâne vizibilă | Eliberarea reușită nu șterge eșecul corpului |
| SKIP | Omiterea explicită sau anularea consumatorului rămâne distinctă | Inițializarea eșuată și curățarea eșuată nu devin SKIP |
| Controale negative | Testul exterior a confirmat respingerea și repararea așteptate | Diagnosticele FAIL interioare nu sunt execuții suplimentare ale aplicației |

Califică motoarele secvențial și reconciliază clasa, metoda și identitatea sursei, nu doar numărul de teste.

Memoria procesului JVM nativ este separată de browser; inițializarea, comparațiile și eliberarea au dovezi și costuri distincte.

[Pregătirea furnizorului](../../atf-playwright/README.md#browser-preparation) deține
instalarea Chromium; [bunele practici](../architecture/BestPractices.md) dețin redactarea testelor.

[Interpretarea rezultatelor](Results.md) explică citirea rezultatelor și dovezilor originale.

[Măsurătorile ciclului de viață](Performance.md) explică duratele înregistrate și cum compari rulările.
