# Feedback de mentenanță

Păstrăm constatările active și dovezile reviziei curente. Regulile acceptate
aparțin [guvernanței](../Governance.md) și [contractului de raportare](../Reporting.md).
[Istoricul revizuit anterior](https://github.com/crististefanita/atf_j8/blob/c09cd145a755215e704bebdfcd99075423448ce4/docs/feedback/README.md)
rămâne în Git; rezultatele istorice nu devin execuții curente.

## Constatare activă

| ID | Constatare | Stare | Acceptanță |
|---|---|---|---|
| F-035 | La 1100 px tabelul Actions de 456 px depășește containerul de aproximativ 440 px | DESCHIS — PRODUCĂTOR | [Reporting](../../atf-reporting/README.md): producătorul repară tabelul adaptabil; revizia TAB MCP nu acceptă scurtarea dovezilor |

| Prioritate /100 | Calitate observată /100 |
|---|---|
| 95 | 88 |

Pagina încape în viewport; scroll-ul este intern tabelului. HTML-ul selectat
rămâne original, fără copie CSS. Acceptanța funcțională nu califică întregul
renderer. Ultima inspecție vizuală rămâne cea din rularea anterioară.

## Revizie comparativă — 2026-12-01

| ID | Diferență verificată | Stare | Acceptanță |
|---|---|---|---|
| F-039 | Inventarul parțial putea rata schimbări în Core, SPI, descriptori sau modele Maven | ÎNCHIS | [Inventar de dovezi](../../atf-governance/src/main/java/com/atf/governance/evidence/EvidenceInputRules.java): responsabili selectați compleți și probe de omisiune/alterare |
| F-040 | Paritatea putea accepta rețete Java, relații Mermaid sau valori numerice diferite | ÎNCHIS | [Paritate](../../atf-governance/src/main/java/com/atf/governance/documentation/EditionParityRules.java): material executabil, topologie, tabele și numere corespondente |
| F-041 | ID-urile feedback-ului, responsabilitățile și notele comparative nu aveau validare proprie | ÎNCHIS | [Feedback](../../atf-governance/src/main/java/com/atf/governance/documentation/FeedbackRules.java): identități unice, responsabil activ și note 1–100 cu referințe fixate |
| F-042 | Un fișier existent putea ascunde o ancoră Markdown inexistentă | ÎNCHIS | [Navigare](../../atf-governance/src/main/java/com/atf/governance/documentation/MarkdownAnchors.java): ținte reale; exemplele, comentariile și data-id nu sunt ancore |

<a id="comparison-baselines"></a>

### Baze de comparație

| Referință | Revizie | Contracte inspectate |
|---|---|---|
| Consumator de biblioteci | a55f1ce | [Contract](https://github.com/crististefanita/atf_j1/blob/a55f1ce6b0b89f1b7447f439b39d002074455690/atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java); [Practică](https://github.com/crististefanita/atf_j1/blob/a55f1ce6b0b89f1b7447f439b39d002074455690/docs/README_Atf_DocumentationBestPractices.md) |
| Referință UI/API | 7267aac | [Contract](https://github.com/crististefanita/ATF_AI/blob/7267aac23aa42b6e03787eb87d033f4d444bb289/atf-governance/src/test/java/com/atf/governance/FeedbackGovernanceTest.java); [Practică](https://github.com/crististefanita/ATF_AI/blob/7267aac23aa42b6e03787eb87d033f4d444bb289/atf-governance/src/test/java/com/atf/governance/DocumentationPublicationGovernanceTest.java) |
| Whist | 1ba559a | [Contract](https://github.com/crististefanita/whist/blob/1ba559a4bc772b39292196de98930526eed171fa/atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseIntegrity.java); [Practică](https://github.com/crististefanita/whist/blob/1ba559a4bc772b39292196de98930526eed171fa/atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexGovernanceTest.java) |

Referințele au fost citite la reviziile commit-uite. Modificările locale în curs
din consumator și Whist sunt excluse. Nu le-am rulat testele în această revizie.
Comparația privește contractele sursă și designul controalelor, nu performanța,
acoperirea completă a produselor sau o calificare operațională comparată.

<a id="comparison-scorecard"></a>

### Note pe domeniul inspectat

| Axă | Curent | Consumator | UI/API | Whist |
|---|---|---|---|---|
| Responsabilitatea verdictului | 98 | 98 | 98 | 98 |
| Proveniența sursei și a dovezilor | 97 | 98 | 97 | 98 |
| Coeziunea modulelor și reutilizare | 96 | 97 | 96 | 96 |
| Documentație și navigare | 97 | 98 | 98 | 97 |
| Controale negative de guvernanță | 98 | 98 | 98 | 98 |
| Configurare și portabilitate | 96 | 97 | 96 | 96 |
| Mentenabilitatea feedback-ului | 97 | 98 | 98 | 98 |

Notele sunt aprecieri inginerești, cu o incertitudine de câteva puncte. Intervalul
95–97 indică o bază solidă cu limite explicite; 98–99 cere controale negative
largi și trasabilitate matură. Nicio notă nu certifică întregul proiect.

### Ce preluăm și ce rămâne distinct

- Consumatorul protejează perechile publicate și CodeSource; adoptăm inventarul responsabililor selectați, nu arhitectura aplicațiilor sale.
- Referința UI/API leagă revizia documentelor de sursă și protejează navigarea; întărim paritatea și ancorele locale.
- Whist verifică inventare exacte, rezultate JUnit și payload-uri; adoptăm distincția dintre execuție, retenție și istoric.
- Scenariul neutru și modulele mici rămân punctele noastre forte. Nu adăugăm un framework de release sau scenarii business.

### Dovada reviziei curente

Inventarul păstrat are 89 de legături de intrare: 33 per motor și 23 pentru
componentă. Include surse runtime, descriptori, POM-uri, configurație și perechea
Reporting selectată. Inventarul este declarat pe responsabili; nu pretinde că
fiecare clasă a fost executată sau că întregul lanț de furnizare este calificat.

Intrările suplimentare au fost comparate ca blob-uri brute cu revizia
89a29d001a427dd5afece2207325846fd4531db1. HTML/XML și identitatea originală a
execuției au rămas neschimbate. Extinderea metadatelor este o revizie
retrospectivă, nu o rulare E2E nouă. Nu s-au modificat sursele runtime sau ale aplicației.

Validare: 76 de teste locale de componentă/guvernanță, dintre care 47 de
guvernanță, și 21 de documente pereche. Sunt 14 controale noi cu probe negative
și reparații. XML-ul istoric TestSuite din target nu intră în totalul execuției
curente. Nu au fost rulate E2E sau testele referințelor.
