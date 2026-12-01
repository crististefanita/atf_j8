# Guvernanță constructivă

Fiecare constatare indică regula, sursa și repararea. Controalele negative trebuie
să respingă intrarea modificată și să accepte corecția efectivă.

| Regulă | Contract protejat | Direcția de reparare |
|---|---|---|
| GENERIC-IDENTITY | Identități de sursă reutilizabile | Folosește pachete com.atf, coordonate generice și linkuri relative |
| PACKAGE-OWNER / PACKAGE-PATH | Fiecare sursă Java aparține modulului său | Păstrează main și test în namespace-ul responsabilului |
| SDK-OWNER | API-urile furnizorilor rămân în adaptoare | Folosește API-ul UI neutru în pagini și teste business |
| MAVEN-OWNER | Dependențele respectă scope-urile | Păstrează compoziția aplicației și JUnit în test în afara responsabililor lor |
| LIBRARY-SOURCE / LIBRARY-ORIGIN | Renderer-ul publicat este consumat efectiv | Restaurează perechea exactă și verifică hash-ul JAR-ului încărcat |
| CODE-ENGLISH | Cod, comentarii și diagnosticări în engleză | Păstrează valorile localizate ca date; revizuiește manual sensul textului |
| DOC-COMMAND / DOC-DISCLOSURE | Operațiunile nu ascund strategia | Folosește secțiuni colapsate și echilibrate pentru comenzi |
| DOC-DIRECTION / DOC-LEGEND / DOC-READING | Documentele explică fluxul concis | Folosește diagrame orizontale, legende, tabele echilibrate și paragrafe focalizate |
| DOC-LINK | Legăturile urmează refactorizarea | Repară ținta relativ la acest proiect |
| DOC-TECHNOLOGY | Tehnologiile publice urmează modelele selectate | Citește versiunile din POM-uri; păstrează rolul și legătura responsabilului |
| DOC-DIAGRAM-SIZE | Diagramele de flux explică o relație utilă | Folosește minimum trei noduri și o legendă pentru fiecare diagramă |
| REPORT-AUDIT / REPORT-NAME | Dovezile Extent rămân trasabile de la evenimentul sursă la HTML-ul păstrat | Păstrează `GIVEN → WHEN → THEN → RESULT`, valorile așteptat/observat și numele explicit `extent-report.html`; repară împreună adaptorul și proba componentei |
| DOC-FENCE | Exemplele rămân distincte de markup-ul activ | Închide blocurile de cod; tag-urile literale nu pot ascunde comenzi necolapsate |
| DOC-PAIR / DOC-TRANSLATION | Corespondența documentelor EN/RO | Păstrează căile, comenzile și țintele în timp ce traduci explicațiile |
| RUNNER-JUPITER / RUNNER-OWNER | Un singur runner și un adaptor cu limite clare | Folosește adnotări Jupiter; API-ul său rămâne în atf-junit, iar motoarele și launcher-ele în test |
| IMPORT-EXPLICIT | Dependențe Java vizibile | Înlocuiește importurile wildcard cu tipurile folosite efectiv |
| JUNIT-MEMORY | JVM de testare cu limite clare | Păstrează un singur heap de 128m..512m, un fork și verificarea memoriei native |
| DOC-DIAGRAM-RELATIONS / DOC-REFERENCES | Diagrame utile și trasabile | Păstrează două relații reale distincte, legendă locală și referințe sursă colapsate |

## Practici revizuite

```mermaid
flowchart LR
    Change["Schimbare deținută"] --> Check["Parsare și inspecție"]
    Check --> Finding["Regulă, sursă, reparație"]
    Finding --> Probe["Probă de respingere și reparare"]
    Probe --> Review["Revizie sursă și dovezi"]
```

<details>
<summary>Legendă — decizii și limite</summary>

- Săgețile arată ordinea reviziei, nu dependențe runtime.
- Un eșec util identifică regula exactă, poziția sursei și reparația.
- Structura trecută nu dovedește corectitudinea business, calitatea traducerii sau lizibilitatea randării.

</details>

<details>
<summary>Referințe — implementare și controale negative</summary>

[Reguli Java](../atf-governance/src/main/java/com/atf/governance/BoundaryRules.java);
[Structură Markdown](../atf-governance/src/main/java/com/atf/governance/MarkdownStructureRules.java);
[Probe de cod](../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java);
[Probe de documentație](../atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java).

</details>


Revizia urmează guvernanța curentă ATF_AI și catalogul de grafuri main_mcp fixat.
Regulile sunt adaptate surselor și ciclului Jupiter al acestui proiect;
implementarea Atlas originală rămâne în afara runtime-ului.

| Practică | Aplicare locală | Refuz observabil |
|---|---|---|
| O eroare fără legătură nu satisface controlul negativ | Compară regula exactă, calea sursă și indicația de reparare | Importul runner-ului vechi eșuează, chiar dacă exemplul literal trece |
| Relațiile din sursă preced stilul diagramei | Separă compoziția modulelor de ordinea execuției | Muchiile repetate și nodurile decorative sunt respinse |
| Fiecare graf își deține explicația | Pune legenda și referințele imediat sub el | Legenda altei secțiuni nu repară lipsa referințelor locale |
| Comportamentul existent rămâne vizibil în migrare | Rulează același scenariu și controalele native de lifecycle | Setup, cleanup, abandonul și lipsa comparațiilor păstrează rezultate distincte |

Surse de ghidare: [guvernanța ATF_AI](https://github.com/crististefanita/ATF_AI/blob/main/docs/feedback/Actionable_Governance_Diagnostics.md)
și [catalogul fixat de grafuri](https://github.com/crististefanita/ATF_AI/blob/70a7279c2a9560d39e6bd2554cd2f96a88626692/src/main/java/com/ai/skills/atlas/contract/catalog/AtlasGraphRuleCatalog.java).
Verificările adoptate protejează structura declarată; revizia vizuală și semantică
stabilesc în continuare dacă explicația este utilă și corectă.

## Responsabilitatea sursei și a artefactului

| Control | Limită executabilă | Reparație |
|---|---|---|
| JAVA-SYNTAX | Parsarea Java completă precede celelalte verificări ale sursei | Repară sintaxa; arborii parțiali nu pot califica sursa |
| CODE-METHOD-SIZE / CODE-CLASS-SIZE | Declarațiile AST au maximum 100 / 320 de linii fizice | Separă responsabilitățile, păstrând oracolul și cauza erorii |
| RUNNER-JUPITER / RUNNER-OWNER | Importurile și referințele complete respectă același responsabil | Păstrează API-ul Jupiter în adaptor; motoarele și launcher-ele rămân de componentă |
| DOC-SUMMARY / DOC-COMMENT | Marcajele vizibile și echilibrate furnizează etichetele secțiunilor | Închide comentariile și etichetează fiecare detaliu colapsat |
| DOC-TABLE-SHAPE | Antetul, separatorul și corpul au coloane corespondente | Repară rândul; păstrează barele escape și din cod inline |

Fiecare diagramă menținută cere propria legendă și secțiune de referințe la sursă,
inclusiv în README-urile modulelor. Comentariile Mermaid și etichetele între
ghilimele nu furnizează relații; muchiile repetate sau nodurile izolate nu umflă fluxul.
Wrapper-ele Maven și prompturile shell respectă aceeași cerință a rețetelor colapsate.

Bugetele de dimensiune urmează
[contractul Code Quality fixat](https://github.com/crististefanita/ATF_AI/blob/70a7279c2a9560d39e6bd2554cd2f96a88626692/src/main/resources/skills/codequality/contracts/code-quality.yml).
Java 21 și Jupiter rămân baza locală. Regulile istorice TestNG și interdicțiile
API pentru versiuni Java mai vechi nu sunt copiate drept cerințe actuale.


Pachetele generice sunt `com.atf.<owner>`; coordonatele Maven locale folosesc com.atf.
Identitatea numerotată a checkout-ului rămâne în afara surselor reutilizabile și a
titlurilor. Versiunile externe și proveniența istorică a publicației rămân intacte.

Producătorul deține implementarea renderer-ului și testele sale native.
Consumatorul deține maparea evenimentelor, ciclul JUnit, testele adaptoarelor și
acceptanța proprie în browser. Încheierea unei acțiuni nu înlocuiește comparația business.

## Integritatea dovezilor și a edițiilor

| Contract | Control executabil | Limita dovezii |
|---|---|---|
| Intrări ale responsabililor selectați | REPORT-SOURCE-MISSING / REPORT-SOURCE-SCOPE / REPORT-STALE | Intrări declarate exacte, nu o urmă de execuție sau calificarea întregului lanț de furnizare |
| Ediții pereche | DOC-PAIR-EXECUTABLE / DOC-PAIR-GRAPH / DOC-PAIR-STRUCTURE | Cod, topologie, valori numerice din tabele și structură de lectură; sensul traducerii cere revizie |
| Navigare locală | DOC-ANCHOR | Fișierul Markdown trebuie să declare și fragmentul cerut; site-urile externe nu sunt calificate |
| Feedback | FEEDBACK-ID / FEEDBACK-OWNER / FEEDBACK-STATE / FEEDBACK-SCORE / FEEDBACK-BASELINE | Consistența înregistrărilor, responsabilitate și domeniu fixat; nu dovada că nota este meritată |

Inventarul leagă POM-urile modulelor selectate, Java/resursele de producție,
configurația, sursele/resursele testelor selectate și perechea Reporting fizică. Celălalt furnizor și
implementarea guvernanței rămân în afara domeniului acelei dovezi.
Intrările noi sau eliminate invalidează o chitanță păstrată parțial.

O revizie de metadate poate extinde proveniența doar după dovedirea identității
octeților față de baza sursă înregistrată. Păstrează HTML/XML originale și descrie
metoda retrospectivă. Intrările runtime schimbate cer o execuție calificată nouă;
un hash nou, singur, nu este o reparație.

Feedback-ul activ leagă responsabilul și acceptanța. Promovează regulile stabile
în acest ghid, apoi elimină explicațiile istorice închise din indexul activ,
păstrând revizia Git verificată. Notele comparative folosesc referințe distincte
fixate și limite explicite ale reviziei statice.

Politici pure pentru surse: [inventarul de intrări](../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java)
și [paritatea edițiilor](../atf-governance/src/main/java/com/atf/governance/documentation/EditionParityRules.java).

[Ancorele locale](../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownAnchors.java)
și [regulile feedback-ului](../atf-governance/src/main/java/com/atf/governance/documentation/FeedbackRules.java)
completează verificările documentelor, fără a adăuga scenarii în browser.

## Limitele traducerii și ale verificării limbii

Auditul pereche verifică fiecare cale Markdown menținută, prezența explicațiilor,
comenzile, limbajele blocurilor și țintele relative. Fișierele runtime comune
rămân identice. Mutațiile native resping engleza netradusă și comenzile modificate.

Verificarea caracterelor nu dovedește întregul sens în engleză sau română.
Revizuiește explicația completă față de codul live, inclusiv diagramele și limitele
dovezilor. Scannerul sursei verifică și comentariile în engleză în afara literalelor de date.

<details>
<summary>Verificări ale responsabilului și auditul efectiv al documentelor pereche</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
java -cp atf-governance/target/classes com.atf.governance.TranslationRules '<english-root>' '<romanian-root>'
```

Folosește rădăcinile existente ale celor două ediții. Auditul respinge căile lipsă
și afișează indicații de reparare; nu regenerează traducerile.

</details>
