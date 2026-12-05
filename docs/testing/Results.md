# Interpretarea rezultatelor și dovezilor

Un rezultat răspunde unei întrebări declarate într-o graniță de dovadă. Citește cauza originală, comparațiile și contextul observat înainte să decizi dacă o schimbare este acceptabilă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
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

## Citește raportul unui motor

| Pas de citire | Ce trebuie stabilit |
|---|---|
| Alege scenariul | Intenția de business și metoda nativă nominală |
| Citește GIVEN și WHEN | Contextul pregătirii și acțiunile efectuate de această invocare |
| Citește un `await` eșuat | Cerința numită, ultima observație păstrată în siguranță, durata și cauza originală |
| Inspectează THEN | Așteptările independente, valorile observate și verdictele comparațiilor |
| Deschide dovezile | Țintele complete, capturile, comparațiile API corelate și lipsurile explicite de captură, unde sunt aplicabile |
| Verifică RESULT și eliberarea | Rezultatul terminal, eliberarea resurselor proprii și durata separată; curățarea nu șterge eșecul corpului |

`await` folosește un singur termen monoton pentru verificări, citiri și evaluarea stării. La expirare, auditul înregistrează o observație eșuată.

Dacă browserul încă citește, dovada de ciclu de viață consemnează eliberarea amânată.

Un raport Extent original grupează scenariile existente pentru fiecare motor configurat. Gruparea privește doar publicarea: fiecare invocare păstrează propriul browser, datele, comparațiile și rezultatul terminal.

Ambele motoare trebuie să susțină aceleași propoziții de business.


Acceptarea curentă cere schema de ciclu de viață `2` și `releaseStatus: RELEASED` pentru fiecare invocare. Chitanțele cu scheme anterioare păstrează doar valoare istorică.

Selenium lasă SDK-ul să închidă sesiunea și verifică oprirea serviciului de driver pe care îl deține. Chitanța ciclului de viață măsoară separat eliberarea completă, raportată la plafonul de calificare de 90 de secunde.

Pentru acceptanța curentă, auditul de schemă `2` păstrează identificatorul rulării și amprenta SHA-256 a HTML-ului.

Fiecare caz din XML-ul Surefire trebuie să conțină o singură linie `ATF_REPORT_RUN` cu același identificator.

Dovezile istorice își păstrează schema originală.

## Menține afirmațiile actuale

[Catalogul de release](../../artifacts/reports/README.md) deține rapoartele acceptate. Identitățile surselor, XML-ul nativ, măsurătorile ciclului de viață și recipisele reviziei randării rămân externe.

Numerele și duratele sunt fapte ale rulării, nu o strategie permanentă: consultă dovezile calificate când investighezi un rezultat.

Compară selecțiile motoarelor prin metode nominale și contractele declarate. Un nou digest al sursei, un document curat sau un raport atrăgător nu înlocuiesc o execuție nouă când se schimbă sursele executabile.
