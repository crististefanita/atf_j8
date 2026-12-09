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
| DOC-LEGEND-BULLETS / DOC-LEGEND-READING | Explicații schematice în locul blocurilor de paragrafe | Folosește 2–5 bullet-uri directe de cel mult 200 de caractere sursă; păstrează relația și limita dovezii |

| DOC-DOCS-ROUTE / DOC-GUIDE-ROUTE | Rute vizibile către harta documentației și ghidurile curente | Leagă harta din rădăcină și fiecare ghid din hartă; comentariile, exemplele și detaliile colapsate nu pot furniza ruta |

| DOC-CURRENT-EVIDENCE | Ghidul verificării trimite la calificarea selectată în catalog | Actualizează traseul vizibil în ambele ediții; comentariile și exemplele ascunse nu pot furniza navigarea |
| APP-OWNER-REACTOR / APP-OWNER-SCOPE / APP-OWNER-SELECTION | Un singur responsabil Shop pentru scenarii și helper-e | Păstrează runner-ul și furnizorii în scope test; profilul ui adaugă metodele existente fără suprimarea controalelor |

## Practici revizuite

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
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

[Reguli Java](../../atf-governance/src/main/java/com/atf/governance/BoundaryRules.java);
[Structură Markdown](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java);
[Probe de cod](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java);
[Probe de documentație](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java).

</details>

| Practică | Aplicare locală | Refuz observabil |
|---|---|---|
| O eroare fără legătură nu satisface controlul negativ | Compară regula exactă, calea sursă și indicația de reparare | Importul runner-ului vechi eșuează, chiar dacă exemplul literal trece |
| Relațiile din sursă preced stilul diagramei | Separă compoziția modulelor de ordinea execuției | Muchiile repetate și nodurile decorative sunt respinse |
| Fiecare graf își deține explicația | Pune legenda și referințele imediat sub el | Legenda altei secțiuni nu repară lipsa referințelor locale |
| Comportamentul existent rămâne vizibil în migrare | Rulează același scenariu și controalele native de lifecycle | Setup, cleanup, abandonul și lipsa comparațiilor păstrează rezultate distincte |

## Responsabilitatea sursei și a artefactului

Regulile pentru surse împart un singur JavaSourceContext admis în controlul nativ al inventarului. Profilul declară granițele proiectului; numele de compatibilitate apelează algoritmii comuni.

Schimbarea namespace-ului nu poate ascunde motoare de guvernanță copiate.

| Control | Limită executabilă | Reparație |
|---|---|---|
| GOV-SOURCE-OWNER | Sursele Java aparțin unui modul declarat în reactor | Mută fișierul indicat în `src/main/java` sau `src/test/java` al modulului |
| JAVA-SYNTAX | Parsarea Java completă precede celelalte verificări ale sursei | Repară sintaxa; arborii parțiali nu pot califica sursa |
| GOV-SOURCE-BATCH / GOV-LEGACY-TYPE | Un singur task de surse și un singur responsabil pentru algoritmii comuni | Restaurează delegarea comună; păstrează proba negativă cu motorul copiat și repararea efectivă |
| RAG-OWNER-ROOT / REPORT-SOURCE-SCOPE | Responsabilii surselor și SPI există și conțin fișiere reale | Restaurează responsabilul lipsă; păstrează dovezile istorice și nu reduce profilul pentru a trece o captură nouă |
| CODE-METHOD-SEPARATION | Declarațiile consecutive de metode sau constructori au o linie fizică goală | Păstrează documentația și anotările la declarația lor; liniile din comentarii nu furnizează separarea |
| CODE-METHOD-SIZE / CODE-CLASS-SIZE | Declarațiile AST au maximum 100 / 320 de linii fizice | Separă responsabilitățile, păstrând oracolul și cauza erorii |
| RUNNER-JUPITER / RUNNER-OWNER | Importurile și referințele complete respectă același responsabil | Păstrează API-ul Jupiter în adaptor; motoarele și launcher-ele rămân de componentă |
| DOC-SUMMARY / DOC-COMMENT | Marcajele vizibile și echilibrate furnizează etichetele secțiunilor | Închide comentariile și etichetează fiecare detaliu colapsat |
| DOC-TABLE-SHAPE | Antetul, separatorul și corpul au coloane corespondente | Repară rândul; păstrează barele escape și din cod inline |

[Bunele practici](../architecture/BestPractices.md) dețin standardul concis de redactare pentru documentație și teste.

Controlul tehnologiilor citește Markdown operativ: comentariile, exemplele în blocuri de cod și secțiunile fără legătură nu pot furniza un rând lipsă.

Rolurile trimit spre declarații selectate, inclusiv dependențele pentru configurare și verificarea HTML.

Fiecare diagramă menținută cere propria legendă și secțiune de referințe la sursă, inclusiv în README-urile modulelor.

Comentariile Mermaid și etichetele între ghilimele nu furnizează relații; muchiile repetate sau nodurile izolate nu umflă fluxul.

Wrapper-ele Maven și prompturile shell respectă aceeași cerință a rețetelor colapsate.

Testul local al granițelor sursei verifică fișierul, linia și remedierea raportate pentru lipsa unei linii goale. Suita fixată a producătorului acoperă spațiile, comentariile, adnotările și formele declarațiilor Java.

Consultă [controalele locale](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) și [calificarea bibliotecii](ATF_Governance_Library.md).

Bugetele declarate de dimensiune păstrează responsabilitățile mici. Java 21 și
Jupiter rămân baza selectată.

Pachetele generice sunt `com.atf.<owner>`; coordonatele Maven locale folosesc com.atf. Identitatea numerotată a checkout-ului rămâne în afara surselor reutilizabile și a titlurilor.

Versiunile externe și proveniența istorică a publicației rămân intacte.

Producătorul deține implementarea renderer-ului și testele sale native. Consumatorul deține maparea evenimentelor, ciclul JUnit, testele adaptoarelor și acceptanța proprie în browser.

Încheierea unei acțiuni nu înlocuiește comparația business.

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
| Intrări ale responsabililor selectați | REPORT-SOURCE-MISSING / REPORT-SOURCE-SCOPE / REPORT-STALE | Intrări declarate exacte, nu o urmă de execuție sau calificarea întregului lanț de furnizare |
| Ediții pereche | DOC-PAIR-EXECUTABLE / DOC-PAIR-GRAPH / DOC-PAIR-STRUCTURE | Cod, topologie, valori numerice din tabele și structură de lectură; sensul traducerii cere revizie |
| Navigare locală | DOC-ANCHOR | Fișierul Markdown trebuie să declare și fragmentul cerut; site-urile externe nu sunt calificate |
| Feedback | FEEDBACK-ID / FEEDBACK-PRIORITY / FEEDBACK-OWNER / FEEDBACK-ACTIVE / FEEDBACK-CONTENT | Doar lucrări locale active; fără evaluări, comparații, rânduri închise sau istoric de execuții |

| Domeniu | Conținut |
|---|---|
| Legat de rulare | POM-urile selectate, Java și resursele de producție, configurația, testele și resursele selectate, perechea Reporting fizică |
| În afara selecției | Celălalt furnizor și implementarea guvernanței |

Intrările noi sau eliminate invalidează o chitanță păstrată parțial.

O revizie de metadate poate extinde proveniența doar după dovedirea identității octeților față de baza sursă înregistrată. Păstrează HTML/XML originale și descrie metoda retrospectivă.

Intrările runtime schimbate cer o execuție calificată nouă; un hash nou, singur, nu este o reparație.

Indexul de feedback este registrul ToDo-urilor active, nu o evaluare sau arhivă. Folosește ID, prioritate P1/P2/P3, responsabil local cu link și criteriu observabil.

P1 blochează corectitudinea, P2 este important, iar P3 este minor. Elimină rândul după acceptanță; nu păstra rânduri CLOSED.

Notele aparțin dovezilor de revizie citate; cercetarea comparativă rămâne în afara listei active. Practicile stabile aparțin acestui ghid.

Doar HTML-ul Extent acceptat aparține artefactelor. Păstrează recipisele de execuție și guvernanță într-un director extern explicit de dovezi, în afara feedback-ului.

Politici pure pentru surse: [inventarul de intrări](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java)
și [paritatea edițiilor](../../atf-governance/src/main/java/com/atf/governance/TranslationRules.java).

[Ancorele locale](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java)
și [verificarea comună cu profilul local de feedback](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java)
completează verificările documentelor, fără a adăuga scenarii în browser.

## Limitele traducerii și ale verificării limbii

Auditul pereche verifică fiecare cale Markdown menținută, prezența explicațiilor, comenzile, limbajele blocurilor și țintele relative. Fișierele runtime comune rămân identice.

Mutațiile native resping engleza netradusă și comenzile modificate.

Verificarea caracterelor nu dovedește întregul sens în engleză sau română. Revizuiește explicația completă față de codul live, inclusiv diagramele și limitele dovezilor.

Scannerul sursei verifică și comentariile în engleză în afara literalelor de date.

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

Dovezile istorice se verifică față de blob-urile Git fixate, fără să fie declarate acceptanță curentă. [Procesul RAG](../RAG.md) cere separat revizie semantică și vizuală.

Revizia vizuală deschide detaliile tuturor selectorilor lungi și respinge tăierea orizontală după deschidere.

[Verificările explicațiilor diagramelor](../../atf-governance/src/main/java/com/atf/governance/DocumentationRules.java) și [probele de încălcare și remediere](../../atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java) resping legendele împrumutate, paragrafele decorative, exemplele ascunse și elementele prea lungi.

Constatările indică documentul, regula, remedierea și comanda de reverificare.

Biblioteca comună verifică intrările declarate față de obiectele Git fixate. [Contractul bibliotecii](ATF_Governance_Library.md) identifică probele producătorului și limitele dovezii istorice.

## Admiterea bibliotecii comune

[Registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md) consemnează baza
exactă, domeniul, responsabilul și dovada. Controlul nativ selectat indică unde
trebuie reparat un control sau dovada sa.

[Modulul de guvernanță](../../atf-governance/README.md) păstrează politicile locale și identitățile Jupiter. Mecanica comună vine din perechea fixată; implementările parsării nu sunt copiate în consumator.

- `GOV-ROOT` / `GOV-INVENTORY-EMPTY` / `GOV-SCOPE` refuză domeniul obligatoriu gol, lipsă sau necanonic.
- `GOV-COVERAGE-MISSING` refuză regulile comune obligatorii care nu au fost executate.
- `GOV-ORIGIN` și `GOV-NATIVE-DISCOVERY` cer JAR-ul real și toate identitățile native anterioare.
- Bugetele rămân locale: legende de 2–5 puncte, maximum 200 de caractere, proză de 224 de caractere fără destinațiile linkurilor și un singur fork de 128–512 MiB.

Dovezile originale de browser își păstrează octeții capturați și identitățile intrărilor. Integritatea istorică nu stabilește acceptarea curentă: intrările executabile schimbate cer o execuție nouă calificată.

Calificarea componentei comune și auditul perechii își păstrează domeniile distincte și nu înlocuiesc dovezile aplicației.
