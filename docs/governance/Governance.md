# Guvernanță constructivă

Fiecare constatare indică regula, sursa și repararea. Controalele negative trebuie
să respingă intrarea modificată și să accepte corecția efectivă.

## Practici revizuite

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: De la schimbare la remedierea verificată
    accDescr: Inspectează schimbarea, reproduce refuzul și verifică remedierea înainte de actualizarea dovezii.
    Change["Schimbare deținută"] -->|declanșează| Check["Parsare și inspecție"]
    Check -->|identifică| Finding["Regulă, sursă, reparație"]
    Finding -->|ghidează| Probe["Respingere și remediere"]
    Probe -->|susține| Review["Revizie sursă și dovezi"]
```

<details>
<summary><strong>Legendă — decizii și limite</strong></summary>

- Săgețile arată ordinea reviziei, nu dependențe runtime.
- Un eșec util identifică regula exactă, poziția sursei și reparația.
- Structura trecută nu dovedește corectitudinea business, calitatea traducerii sau lizibilitatea randării.

</details>

<details>
<summary><strong>Referințe — implementare și controale negative</strong></summary>

- [Reguli Java](../../atf-governance/src/main/java/com/atf/governance/BoundaryRules.java) · [Probe de cod](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java)
- [Structură Markdown](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) · [Probe de documentație](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java)

</details>

<details>
<summary><strong>Indexul regulilor — contract și remediere</strong></summary>

| Regulă | Contract protejat | Direcția de reparare |
|---|---|---|
| GENERIC-IDENTITY | Identități de sursă reutilizabile | Folosește pachete com.atf, coordonate generice și linkuri relative |
| PACKAGE-OWNER / PACKAGE-PATH | Fiecare sursă Java aparține modulului său | Păstrează main și test în namespace-ul responsabilului |
| SDK-OWNER | API-urile furnizorilor rămân în adaptoare | Folosește API-ul UI neutru în pagini și teste business |
| MAVEN-OWNER | Dependențele respectă scope-urile | Păstrează compoziția aplicației și JUnit în test în afara responsabililor lor |
| LIBRARY-SOURCE / LIBRARY-ORIGIN | Renderer-ul publicat este consumat efectiv | Restaurează perechea exactă și confirmă identitatea JAR-ului încărcat |
| CODE-ENGLISH | Cod, comentarii și diagnosticări în engleză | Păstrează valorile localizate ca date; revizuiește manual sensul textului |
| DOC-COMMAND / DOC-DISCLOSURE | Operațiunile nu ascund strategia | Folosește secțiuni colapsate și echilibrate pentru comenzi |
| DOC-DIRECTION / DOC-LEGEND / DOC-READING | Documentele explică fluxul concis | Folosește diagrame orizontale, legende, tabele echilibrate și paragrafe focalizate |
| DOC-LINK | Legăturile urmează refactorizarea | Repară ținta relativ la acest proiect |
| DOC-TECHNOLOGY | Tehnologiile publice urmează modelele selectate | Păstrează un tabel colapsat; citește versiunile și declarațiile din POM-urile proiectului și publicației |
| DOC-ORIENTATION / DOC-FEEDBACK-ROUTE / DOC-PRACTICES-ROUTE | Primul ecran explică scopul și pașii următori | Păstrează prezentarea vizibilă, trimite spre lucrări active și leagă standardul de redactare |
| DOC-STYLE / DOC-FENCE-LANGUAGE | Markdown semantic portabil | Elimină marcajele locale de prezentare și declară limbajul real al fiecărui exemplu |
| DOC-DIAGRAM-SIZE | Diagramele de flux explică o relație utilă | Folosește minimum trei noduri și o legendă pentru fiecare diagramă |
| REPORT-AUDIT / REPORT-NAME | Dovezile Extent rămân trasabile de la evenimentul sursă la HTML-ul păstrat | Păstrează `GIVEN → WHEN → THEN → RESULT`, valorile așteptat/observat și numele explicit `extent-report.html`; repară împreună adaptorul și proba componentei |
| DOC-DIAGRAM-STYLE / DOC-DIAGRAM-LABEL / DOC-DIAGRAM-EDGE | Fiecare diagramă folosește aceeași așezare compactă | Aplică profilul documentat și folosește concepte concise și un verb pe fiecare relație |
| DOC-FENCE | Exemplele rămân distincte de markup-ul activ | Închide blocurile de cod; tag-urile literale nu pot ascunde comenzi necolapsate |
| RETAINED-REVIEW-INTEGRITY | Admiterea păstrată și fiecare fișier legat | Conservă auditul original al documentelor la calea arhivată declarată; nu rescrie hash-uri istorice |
| DOC-PAIR / DOC-TRANSLATION | Corespondența documentelor EN/RO | Păstrează căile, comenzile și țintele în timp ce traduci explicațiile |
| RUNNER-JUPITER / RUNNER-OWNER | Un singur runner și un adaptor cu limite clare | Folosește adnotări Jupiter; API-ul său rămâne în atf-junit, iar motoarele și launcher-ele în test |
| IMPORT-EXPLICIT | Dependențe Java vizibile | Înlocuiește importurile wildcard cu tipurile folosite efectiv |
| JUNIT-MEMORY | JVM de testare cu limite clare | Păstrează un singur heap de 128m..512m, un fork și verificarea memoriei native |
| DOC-DIAGRAM-RELATIONS / DOC-REFERENCES | Diagrame utile și trasabile | Păstrează două relații reale distincte, legendă locală și referințe sursă colapsate |
| DOC-LEGEND-POSITION / DOC-LEGEND-COLLAPSE | O legendă locală urmează direct fiecare diagramă | Păstrează eticheta prima, secțiunea colapsată și explicațiile fără imbricare |
| DOC-LEGEND-BULLETS / DOC-LEGEND-READING | Explicații schematice în locul blocurilor de paragrafe | Folosește 2–5 puncte de cel mult 200 de caractere sursă; păstrează relația și limita dovezii |
| DOC-DOCS-ROUTE / DOC-GUIDE-ROUTE | Rute vizibile către harta documentației și ghidurile curente | Leagă harta din rădăcină și fiecare ghid din hartă; comentariile, exemplele și detaliile colapsate nu pot furniza ruta |
| DOC-CURRENT-EVIDENCE | Ghidul verificării trimite la calificarea selectată în catalog | Actualizează traseul vizibil în ambele ediții; comentariile și exemplele ascunse nu pot furniza navigarea |
| APP-OWNER-REACTOR / APP-OWNER-SCOPE / APP-OWNER-SELECTION | Un singur responsabil Shop pentru scenarii și helper-e | Păstrează runner-ul și furnizorii în scope test; profilul ui adaugă metodele existente fără suprimarea controalelor |

</details>

| Practică | Aplicare locală | Refuz observabil |
|---|---|---|
| O eroare fără legătură nu satisface controlul negativ | Compară regula exactă, calea sursă și indicația de reparare | Importul runner-ului vechi eșuează, chiar dacă exemplul literal trece |
| Relațiile din sursă preced stilul diagramei | Separă compoziția modulelor de ordinea execuției | Muchiile repetate și nodurile decorative sunt respinse |
| Fiecare graf își deține explicația | Pune legenda și referințele imediat sub el | Legenda altei secțiuni nu repară lipsa referințelor locale |
| Comportamentul existent rămâne vizibil în migrare | Rulează același scenariu și controalele native de lifecycle | Setup, cleanup, abandonul și lipsa comparațiilor păstrează rezultate distincte |

## Responsabilitatea sursei și a artefactului

Poarta de inventar folosește un singur JavaSourceContext pentru sursele admise. Proiectul declară granițele modulelor pentru verificările comune.

| Control | Limită executabilă | Reparație |
|---|---|---|
| GOV-SOURCE-OWNER | Sursele Java aparțin unui modul declarat în reactor | Mută fișierul indicat în `src/main/java` sau `src/test/java` al modulului |
| JAVA-SYNTAX | Parsarea Java completă precede celelalte verificări ale sursei | Repară sintaxa; arborii parțiali nu pot califica sursa |
| GOV-SOURCE-BATCH / GOV-LEGACY-TYPE | Un singur task de surse și un singur responsabil pentru algoritmii comuni | Restaurează delegarea comună; păstrează proba negativă cu motorul copiat și repararea efectivă |
| RAG-OWNER-ROOT / REPORT-SOURCE-SCOPE | Responsabilii surselor și SPI există și conțin fișiere reale | Restaurează responsabilul lipsă; păstrează dovezile istorice și nu reduce profilul pentru a trece o captură nouă |
| CODE-METHOD-SEPARATION | Declarațiile consecutive de metode sau constructori au o linie fizică goală | Păstrează documentația și anotările la declarația lor; liniile din comentarii nu furnizează separarea |
| CODE-METHOD-SIZE / CODE-CLASS-SIZE | Declarațiile AST au maximum 100 / 320 de linii fizice | Separă responsabilitățile, păstrând oracolul și cauza erorii |
| [`CODE-TEST-NESTED-CONDITIONAL`](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java#L68-L84) | În testele Java, condiția și ramurile unei expresii ternare evită alte ternare | Numește valorile așteptate sau folosește un switch pentru cazuri |
| RUNNER-JUPITER / RUNNER-OWNER | Importurile și referințele complete respectă același responsabil | Păstrează API-ul Jupiter în adaptor; motoarele și launcher-ele rămân de componentă |
| DOC-SUMMARY / DOC-COMMENT | Marcajele vizibile și echilibrate furnizează etichetele secțiunilor | Închide comentariile și etichetează fiecare detaliu colapsat |
| DOC-TABLE-SHAPE | Antetul, separatorul și corpul au coloane corespondente | Repară rândul; păstrează barele escape și din cod inline |

- **Documente.** Leagă rolurile tehnologice de declarațiile selectate și pune legenda și sursele lângă fiecare diagramă. [Reguli de redactare](../architecture/BestPractices.md)
- **Surse.** Proba locală indică fișierul, linia și remedierea pentru o linie goală lipsă. Producătorul acoperă spațierea, comentariile, adnotările și declarațiile. [Controale locale](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) · [Calificarea bibliotecii](ATF_Governance_Library.md)
- **Identitate.** Java 21 și Jupiter sunt baza proiectului. Folosește `com.atf.<owner>` pentru pachete și `com.atf` pentru coordonatele locale. Păstrează versiunile externe și proveniența publicației.
- **Reporting.** Producătorul deține rendererul și testele sale. Consumatorul deține maparea, ciclul de viață, testele adaptorului și acceptanța în browser. Comparația decide verdictul.

## Configurație și proveniență

| Cale | Conținut | Regula căilor |
|---|---|---|
| config/atf.properties | Setările UI și ale aplicației | Cheile binare opționale se omit când nu există suprascriere |
| config/atf.yaml | Politica de raportare | outputDirectoryBase: project păstrează ieșirea relativă la proiect |
| lib/library-provenance.json | Identitatea perechii publicate | Căile înregistrate rămân relative la rădăcina proiectului |

Rădăcina nu păstrează copii de compatibilitate. Controalele verifică descoperirea
YAML dintr-un modul, baza ieșirii, perechea fizică și locația unică a provenienței.

## Integritatea dovezilor și a edițiilor

| Contract | Control executabil | Limita dovezii |
|---|---|---|
| Intrările setului de responsabili | REPORT-SOURCE-MISSING / REPORT-SOURCE-SCOPE / REPORT-STALE | Inventarul exact al intrărilor declarate pentru selecție. |
| Ediții pereche | DOC-PAIR-EXECUTABLE / DOC-PAIR-GRAPH / DOC-PAIR-STRUCTURE | Cod, topologie, date numerice și structură de citire. Sensul traducerii rămâne în revizia editorială. |
| Navigare locală | DOC-ANCHOR | Fișierul Markdown declară și fragmentul cerut. |
| Feedback | FEEDBACK-ID / FEEDBACK-PRIORITY / FEEDBACK-OWNER / FEEDBACK-ACTIVE / FEEDBACK-CONTENT | Lucrări locale active cu criteriu verificabil. |

<details>
<summary><strong>Domeniul și păstrarea dovezii</strong></summary>

- **Rulare curentă.** Păstrează POM-urile selectate, sursele de producție, resursele, configurația, testele selectate și perechea Reporting. Adaptorul celuilalt motor și guvernanța au arii proprii.
- **Intrări modificate.** Recalifică selecția când intrările de execuție sunt adăugate, șterse sau modificate.
- **Revizie istorică.** Verifică identitatea fișierelor față de sursa capturată. Păstrează HTML-ul și XML-ul originale și consemnează metoda retrospectivă.
- **Păstrare.** Catalogul conduce la HTML-ul Extent acceptat. Recipisele native stau în directorul extern al dovezilor.

</details>

[Indexul de feedback](../feedback/README.md) păstrează ID-ul, prioritatea, legătura către responsabil și criteriul observabil de închidere.

- P1 blochează corectitudinea, P2 semnalează o problemă importantă și P3 una minoră. Elimină rândul după acceptanță.
- Păstrează notele în reviziile citate, comparațiile în afara listei active și practicile stabile la responsabil.

| Întrebare | Regulă executabilă |
|---|---|
| Ce intrări aparțin rulării? | [Inventarul de intrări](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java) |
| Sunt aliniate edițiile? | [Paritatea edițiilor](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java) |
| Se pot urma legăturile și feedbackul? | [Ancore locale](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) · [Profilul de feedback](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java) |

## Limitele traducerii și ale verificării limbii

- **Audit pereche.** Verifică traseele menținute, explicațiile, comenzile, limbajele exemplelor și țintele relative. Sursele de execuție comune au propriul contract.
- **Probe native.** Controalele refuză proza engleză netradusă și comenzile schimbate. Scannerul sursei verifică limba comentariilor în afara literalelor de date.
- **Revizie editorială.** Compară sensul EN/RO cu sursele, diagramele și limitele fiecărei dovezi.

<details>
<summary><strong>Verificări ale responsabilului și auditul efectiv al documentelor pereche</strong></summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
$governanceClasspath = "atf-governance/target/classes$([IO.Path]::PathSeparator)lib/*"
java -cp $governanceClasspath com.atf.governance.TranslationRules '<english-root>' '<romanian-root>'
```

Folosește rădăcinile existente ale celor două ediții. Auditul respinge căile lipsă
și afișează indicații de reparare; nu regenerează traducerile.

</details>

## Alinierea aplicației și admiterea RAG

| Regulă | Limită verificată | Indiciu de reparare |
|---|---|---|
| SCENARIO-IDENTITY / SCENARIO-NEUTRAL | Șase metode Jupiter comune | Păstrează numele și intenția business; selectează motorul în furnizor |
| TRANSFER-PIN | Cinci identități de referință cu politici distincte | Păstrează commit-ul și hash-urile originale; nu confunda UI-only cu UI+API |
| BROWSER-PROVENANCE | Dovezi din traficul sesiunii reale | Separă pregătirea datelor de validarea cererilor observate |
| RAG-SOURCE / RAG-STALE | Inventar de surse și configurație complet | Recalifică sursele schimbate; nu actualiza doar hash-urile |
| RAG-NATIVE / RAG-IDENTITY | Metodă, motor și rezultat nominal | Păstrează XML-ul selecției reale, fără a înlocui identitatea prin număr |
| RAG-HTML / REPORT-VALUES | Celule originale și responsabilitatea checkpoint-ului | Restaurează dovezile așteptat/observat și PNG-ul sursă |
| RAG-RETENTION | Un singur lot final release-uri verificate | Verifică noii candidați înaintea curățării; păstrează eșecurile separat |

- **Dovezi istorice.** Verifică intrările declarate față de sursa capturată. [Contractul bibliotecii](ATF_Governance_Library.md) identifică probele producătorului și limitele lor.
- **Randare.** Deschide detaliile selectorilor lungi și verifică depășirea orizontală. [Procesul RAG](../RAG.md) verifică și sensul dovezii.
- **Structură.** [Probele documentare](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java) refuză legende împrumutate, proză de umplutură, exemple ascunse și elemente prea lungi. Diagnosticul indică regula, documentul și remedierea.

## Admiterea bibliotecii comune

- [Adoptarea bibliotecii](ATF_Governance_Library.md#library-adoption) definește calificarea la producător și acceptarea locală a perechii încărcate.
- [Aprobarea schimbărilor protejate](ATF_Test_Changes_Baseline.md#test-change-review) definește căile revizuite, aprobarea responsabilului și dovada nativă.

| Diagnostic | Indiciu de remediere | Dovadă nativă |
|---|---|---|
| `GOV-ROOT` / `GOV-INVENTORY-EMPTY` / `GOV-SCOPE` | Folosește o rădăcină canonică și restabilește inventarul obligatoriu complet. | [Admiterea domeniului](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L109-L114) |
| `GOV-COVERAGE-MISSING` | Execută fiecare regulă comună cerută de profilul local. | [Refuzul regulii omise](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L140-L141) |
| `GOV-ORIGIN` | Verifică dacă JAR-ul încărcat corespunde perechii publicate. | [Identitatea la rulare](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) |
| `GOV-NATIVE-DISCOVERY` | Restabilește toate identitățile Jupiter native anterioare. | [Descoperirea Jupiter](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L155) |

- Bugetele rămân locale: legende de 2–5 puncte, maximum 200 de caractere, proză de 224 de caractere fără destinațiile linkurilor și un singur fork de 128–512 MiB.

- Recalifică execuția când se schimbă intrările executabile. Dovezile istorice de browser păstrează fișierele originale și identitatea intrărilor.
- Componentele comune, documentația pereche și dovezile aplicației au fiecare propria verificare de admitere.
