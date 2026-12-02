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
<summary>Legendă — selecție și dovezi</summary>

- Selecția furnizorului schimbă mecanica browser-ului, păstrând aceeași metodă și aceleași valori așteptate.
- Scenariile UI-only dețin dovezi UI; scenariile UI+API corelează schimburile pasive din acel browser.
- Observarea paginii sau finalizarea unei acțiuni nu reprezintă acceptanță; comparația independentă decide verdictul.

</details>

<details>
<summary>Referințe — selecție și ciclu de viață</summary>

[Selecția aplicației](../../atf-governance/contracts/shop/evidence-contract.json); [Controale native ale ciclului de viață](../../atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java); [Contractul scenariilor](../PracticeShop.md).

</details>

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

## Potrivește schimbarea cu dovada sa

| Responsabil schimbat | Verificare necesară | Păstrează neschimbat |
|---|---|---|
| Runtime executabil, scenariu sau setări publice | Controalele responsabilului și selecțiile existente de motoare afectate | Așteptările independente și cauzele originale ale erorilor |
| Algoritm RAG sau de guvernanță | Probele relevante de respingere/reparare și verificarea framework-ului | Dovezile originale ale aplicației, când toate hashurile intrărilor executabile corespund |
| Documentație | Revizia sursei, controalele structurale și auditul real al perechilor | Faptele tehnice, sensul rețetelor și corespondența căilor EN/RO |
| Publicația comună de guvernanță | Dovezi ale producătorului, JAR încărcat, domeniu admis și descoperire nativă păstrată | Politici locale și dovezi istorice; schimbarea POM-ului nu reacceptă o execuție veche |
| Publicația Reporting | Dovezile producătorului, controalele consumatorului și revizia randării originale | Perechea publicată exactă și valorile auditului scrise în sursă |

Verificarea implicită execută componentele și guvernanța. Profilul ui adaugă cele
șase metode ale aplicației; nu creează surse de teste separate pentru Selenium și Playwright.
Rezultatele curente ale framework-ului și execuțiile istorice au locuri distincte în
[catalogul artefactelor](../../artifacts/README.md).

<details>
<summary>Rețete de execuție — selecția implicită și motoarele existente</summary>

Execută din rădăcina reactorului după respectarea [configurației](../Configuration.md)
și a [cerințelor contului](../PracticeShop.md).

```powershell
mvn -B -ntp verify
mvn -B -ntp -Pui '-Dui.engine=playwright' verify
mvn -B -ntp -Pui '-Dui.engine=selenium' verify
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
instalarea Chromium; [bunele practici](../BestPractices.md) dețin redactarea testelor.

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
