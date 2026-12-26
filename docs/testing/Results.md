# Interpretarea rezultatelor și dovezilor

Un rezultat răspunde unei întrebări declarate într-o graniță de dovadă. Citește cauza originală, comparațiile și contextul observat înainte să decizi dacă o schimbare este acceptabilă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la întrebarea despre aplicație la decizia de revizie
    accDescr: Așteptările și dovezile observate susțin rezultatul nativ. Raportul Extent original susține revizia.
    Question["Întrebare business"] -->|stabilește| Oracle["Valoare așteptată"]
    Question -->|orientează| Observation["Dovadă UI / API"]
    Oracle -->|susține| Verdict["Rezultat nativ"]
    Observation -->|susține| Verdict
    Verdict -->|indică| Review["Extent original"]
    Review -->|susține| Decision["Decizie de revizie"]
```

<details>
<summary><strong>Legendă — sens și limite</strong></summary>

- O acțiune arată ce s-a întâmplat; o comparație decide dacă așteptarea a fost satisfăcută.
- Dovezile exclusiv UI susțin o afirmație despre UI. Dovezile API pasive adaugă schimburi corelate fără repetarea mutațiilor.
- Un control trecut al framework-ului nu demonstrează că aplicația instalată a trecut.
- Rezultatul nativ și raportul său original descriu aceeași invocare; o altă rulare nu completează o lipsă de dovezi.

</details>

<details>
<summary><strong>Referințe — responsabilitatea rezultatului</strong></summary>

[Strategie](README.md); [contractul raportării](../Reporting.md); [ciclul de viață nativ](../../atf-junit/README.md); [originale acceptate](../../artifacts/README.md).

</details>

## Interpretează rezultatul

| Observație | Semnificație | Decizia următoare |
|---|---|---|
| PASS | Comparațiile și ciclul de viață deținute s-au încheiat cu succes | Verifică acoperirea și valorile originale așteptate/observate |
| FAIL | O comparație, operație, pregătire sau eliberare a eșuat | Păstrează prima cauză și diagnosticele de sprijin înaintea reparării |
| SKIP | Dezactivarea explicită sau un abandon nativ a împiedicat acceptarea | Explică dovada lipsă; nu o transforma în succes |
| Refuz de guvernanță | Dovezile, responsabilitatea sau documentația încalcă un contract | Urmează responsabilul regulii, indicația de reparare și comanda de reverificare |
| PASS nativ · buget depășit | Verdictul funcțional rămâne; achiziția, eliberarea sau publicarea măsurată a depășit plafonul declarat | Menține cohorta neadmisă; păstrează timpii și investighează înaintea unei calificări noi |
| Control negativ de componentă | Defectul așteptat a fost respins și o reparare reală acceptată | Citește rezultatul nativ exterior, nu un indicator intern de diagnostic |

<a id="read-one-engine-report"></a>

## Citește raportul unui motor

| Pas de citire | Ce trebuie stabilit |
|---|---|
| Alege scenariul | Intenția de business și metoda nativă nominală |
| Citește GIVEN și WHEN | Contextul pregătirii și acțiunile efectuate de această invocare |
| Citește un `await` eșuat | Cerința numită, ultima observație păstrată în siguranță, durata și cauza originală |
| Inspectează THEN | Așteptările independente, valorile observate și verdictele comparațiilor |
| Deschide dovezile | Țintele complete, capturile, comparațiile API corelate și lipsurile explicite de captură, unde sunt aplicabile |
| Verifică RESULT și eliberarea | Rezultatul terminal, eliberarea resurselor proprii și durata separată; curățarea nu șterge eșecul corpului |

### Invocare și ciclu de viață

- **Per invocare.** Fiecare scenariu deține browserul, datele, comparațiile și rezultatul terminal. Un raport Extent original grupează scenariile fiecărui motor.
- **Așteptare.** `await` folosește un singur termen monoton. Expirarea înregistrează o observație eșuată. O citire activă poate amâna eliberarea.
- **Admitere.** Schema de ciclu de viață `2` sau `3` cere `releaseStatus: RELEASED` pentru fiecare invocare. Schema `3` păstrează ordinea fazelor furnizorului.
- **Durate.** [Limitele de calificare](Performance.md#qualification-limits) disting eliberarea browserului de publicarea raportului.

<a id="match-original-shop-run"></a>

### Corelează rezultatul nativ cu originalul

- **Recepție.** Fișierul `execution.json` al capturii identifică execuția Shop cerută.
- **Verificator.** [Verificarea invocării](../../atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java) leagă rezultatul JUnit Shop de HTML-ul Selenium sau Playwright și de auditul aceleiași rulări.
- **Exemple arhivate.** [Recepția de după refactorizare](../../artifacts/after/execution.json) · [Recepția independentă anterioară](../../artifacts/before/execution.json)
- [Rezultatul Surefire original după refactorizare](../../artifacts/after/junit.xml) · [Rezultatul Surefire anterior](../../artifacts/before/junit.xml)
- [Controalele native de admitere](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java)

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Dovezile originale ale unei invocări Shop
    accDescr: Recepția admite rezultatul nativ, auditul și raportul Extent dacă aparțin aceleiași invocări.
    Jar["Reporting în JVM-ul Shop"] -->|arată originea| Surefire["Rezultat Surefire"]
    Jar -->|scrie originea| Audit["Audit"]
    Surefire -->|arată rularea| Receipt["Recepție de execuție"]
    Audit -->|confirmă rularea| Receipt
    Audit -->|identifică| Extent["Extent original"]
    Receipt -->|admite| Extent
```

<details>
<summary><strong>Legendă — selecție și identitatea rulării</strong></summary>

- Recepția numește sursa, motorul și selecția nativă. Leagă rezultatul Surefire, auditul și HTML-ul Extent originale.
- Cazul Surefire conține un singur marcaj `ATF_REPORT_RUN` corespunzător. Auditul identifică aceeași rulare și HTML-ul original.
- **Originea Reporting.** Recepția nouă leagă JAR-ul observat în JVM-ul Shop de execuția și raportul consemnate în Surefire și în audit.
- **Execuția cerută.** Dă `--execution` comenzii `verify-captured` pentru recepția unei rulări precise. Verificarea refuză altă rulare cu același JAR.

</details>

<details>
<summary><strong>Referințe — dovezi originale și responsabilitate</strong></summary>

- [Catalogul comparației](../../artifacts/README.md)
- [Regresia de admitere pentru execuția cerută](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java)

</details>

- **Arhivă.** Dovezile păstrează schema rulării. [Verificarea adoptării Reporting](../../lib/reporting-verification.json) acoperă propria selecție Maven.
- **Selecție.** [Revizia lotului](../../atf-governance/src/main/java/com/atf/governance/review/BundleReview.java) admite selecția completă a motorului. Ambele motoare susțin aceleași afirmații despre aplicație.
- **Reluare.** [Pilotul LangGraph](../RAG.md#langgraph-review) reia revizia arhivei. Verificarea nativă decide admiterea.

<a id="keep-claims-current"></a>

## Menține afirmațiile actuale

- Deschide rapoartele originale, rezultatele native și auditul în [catalogul comparației](../../artifacts/README.md).
- Citește numerele și duratele din rularea calificată. Compară motoarele prin metodele nominale și contractele declarate.
- Când se schimbă sursele executabile, rulează din nou selecția afectată.
