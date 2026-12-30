<a id="strategia-de-testare"></a>

# Inventarul verificărilor

[Strategia de testare](ATF_TestingStrategy.md) stabilește nivelurile și limitele dovezilor. Inventarul enumeră scenariile și selecțiile Shop comune pentru Playwright și Selenium.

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

<a id="detailed-module--test-level-matrix"></a>
## Matrice detaliată modul × nivel de testare

✅ marchează un test executabil declarat în [profilul local](../../config/atf-native-test-matrix.json). Marcajul descrie selecția. Rezultatele apar în recipisele native.

| Modul Maven | Unitar | Componentă | Integrare | E2E | Limită principală de verificare |
|---|---|---|---|---|---|
| [`atf-core`](../../atf-core/pom.xml) | ✅ | — | — | — | Configurare și valori independente pentru comparații. |
| [`atf-api`](../../atf-api/pom.xml) | — | ✅ | ✅ | — | Observații HTTP tipizate și un termen verificat cu un server local real. |
| [`atf-ui`](../../atf-ui/pom.xml) | — | ✅ | — | — | Observații, condiții și comparații UI independente. |
| [`atf-playwright`](../../atf-playwright/pom.xml) | — | ✅ | ✅ | — | Trafic controlat și un browser real pe controale locale. |
| [`atf-selenium`](../../atf-selenium/pom.xml) | — | ✅ | ✅ | — | Trafic controlat și un browser real pe controale locale. |
| [`atf-reporting`](../../atf-reporting/pom.xml) | — | ✅ | ✅ | — | Verdicte independente și izolarea scenariilor într-un raport Extent publicat. |
| [`atf-junit`](../../atf-junit/pom.xml) | — | — | ✅ | — | Selecție JUnit, ciclu de viață, randare și responsabilitatea resurselor. |
| [`atf-shop-contracts`](../../atf-shop-contracts/pom.xml) | ✅ | ✅ | — | — | Comenzi independente, autentificare și așteptări API. |
| [`atf-shop`](../../atf-shop/pom.xml) | — | ✅ | — | ✅ | Fluxuri de cont cu intrări controlate și parcursuri explicite pe Shop. |
| [`atf-rag`](../../atf-rag/pom.xml) | — | ✅ | — | — | Regăsirea contextului, identitatea sursei și filtrare. |
| [`atf-governance`](../../atf-governance/pom.xml) | — | ✅ | — | — | Controale negative și remediere pentru runner, responsabilități și dependențe. |

## Selecția existentă a aplicației

[Alegerea nivelului](ATF_TestingStrategy.md#choose-test-level) · [Selecții native](ATF_TestingStrategy.md#native-selections) · [Matricea operațiilor UI](ATF_TestingStrategy.md#ui-operation-proof)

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

## Rulează o selecție existentă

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
