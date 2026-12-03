# Biblioteca de guvernanță — distribuire și acceptanță

## Pe scurt

Biblioteca comună separă mecanismul de politică: o corecție a algoritmului se întreține o singură dată, iar fiecare proiect își verifică propriile cerințe. [Ghidul binar](../lib/README.Governance.md) descrie coordonata și integrarea.

| Nivel | Comun | Local |
|---|---|---|
| Documentație | Structură, stil, proză, diagrame și legături | Limbă, inventar și excepții aprobate |
| Surse | Modele lexicale și fapte structurale | Graful modulelor și regulile aplicației |
| Acceptanță | Intrări obligatorii și diagnostice cu hint-uri | Wrapper-e JUnit și selecție de suită |
| XML nativ | Identități, totaluri și rezultate ale testelor | Proprietatea motorului și corelarea cu auditul |
| Distribuire | JAR/POM identificat și ghid versionat | Integrarea și verificarea binarului încărcat |

Publicația activă este `atf.api:atf-governance-kit:1.0.0-g3`, cu dependența neutră `atf.api:atf-core:1.0.0-c6`. Dovezile istorice păstrează versiunile și hash-urile originale.

## Fluxul de verificare

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Policy["Profil local"] -->|configurează| Scan["Governance Kit<br/>reguli comune"]
    Input["Inventar explicit"] -->|furnizează| Scan
    Scan -->|explică| Finding["Constatări + hint-uri"]
    Finding -->|informează| Wrapper["Wrapper JUnit local"]
    Wrapper -->|verifică| Verdict["Verdict + dovezi"]
```

<details>
<summary><strong>Legendă — responsabilități și rezultat</strong></summary>

- Săgețile urmăresc datele: inventarul și profilul intră în algoritm, iar constatările ajung la testul local.
- Biblioteca descrie încălcarea și remedierea; wrapper-ul decide verdictul folosind și cerințele locale.
- Schema descrie procesul de guvernanță, nu execuția scenariilor aplicației.

</details>

<details>
<summary><strong>Referințe — surse ale contractului</strong></summary>

- [POM-ul proiectului](../pom.xml) declară bootstrap-ul și versiunea livrată.
- [Ghidul de integrare](../lib/README.Governance.md) separă mecanismele comune de responsabilitățile locale.
- [Cititorul nativ comun](https://github.com/crististefanita/atf_j0/blob/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) reconciliază identitățile, totalurile și rezultatele Surefire.
- [Exemplul de integrare la consumator](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java#L32) verifică o regulă comună pe o intrare invalidă și pe corecția ei.
- [Testul local de admitere](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) aplică modelul rapoartelor native și verificării motorului.

</details>

## Granițe și personalizare

Acest proiect consumă binarul și păstrează wrapper-ele JUnit native. Sursele bibliotecii și testele producătorului nu se copiază în proiect.

- Profilul declară explicit limba și cerințele de orientare; un root absent nu selectează automat un set mai mic de reguli.
- Modulele, release-urile, pragurile și excepțiile aprobate aparțin proiectului. Regulile aplicației și autoritatea dovezilor rămân la consumator.
- Un wrapper poate adăuga verificări documentate. Nu poate elimina reguli obligatorii, ascunde încălcări sau transforma un inventar gol în succes.

## Distribuire și portabilitate

Mecanismele reutilizabile și autoritatea au responsabili separați:

| Mecanism | Execuție comună | Autoritate locală |
|---|---|---|
| Admiterea surselor | Un lot Java admis, spațiere și namespace-uri | Graful modulelor, responsabili SDK și limite pentru surse |
| Documentație | Proiecție Markdown, suport pentru diagrame și schemă de feedback | Etichete, priorități, limbi și limitele legendelor |
| Identitatea dovezilor | Inventare canonice exacte și citiri Git cu limite | Responsabili obligatorii și mod curent sau istoric |
| Descoperire nativă | Identități obligatorii și verificarea publicației încărcate | Teste existente, intrări negative și reparări reale |

Numele de compatibilitate rămân fațade subțiri. Redenumirea unei implementări copiate nu o transformă în politică locală; controlul comun al responsabilității verifică aceste surse prin același wrapper folosit de proba negativă.

Perechile fizice din `lib/` și POM-urile publicate păstrează dependențele tranzitive. Bootstrap-ul rulează din rădăcina proiectului și folosește căi relative; nu cere checkout-uri vecine sau directoare personale.

Pentru consumatori rulați în paralel, folosiți repository-uri Maven locale distincte prin `-Dmaven.repo.local`. Într-un cache comun, terminați bootstrap-ul înaintea JVM-urilor native și serializați reinstalările; Windows poate bloca JAR-urile încărcate.

| Control | Dovadă cerută | Eșec care trebuie detectat |
|---|---|---|
| Identitate | Coordonată și SHA-256 pentru JAR/POM | Pereche modificată sau versiune greșită |
| Încărcare | Originea clasei și hash-ul binarului încărcat | Clasă din surse sau alt cache |
| Intrări | Inventar explicit, real și nevid | Root greșit, fișier absent, duplicat sau ieșire din proiect |
| Acoperire | ID-uri obligatorii și teste JUnit descoperite | Regulă omisă sau selecție fără teste |
| Compatibilitate | Fixture-uri invalide și reparate în wrapper-ele native | Schimbare de verdict sau pierdere de diagnostic |

## Verificare și limite

Pentru versiunea `1.0.0-g2`, fiecare ediție a trecut 110 teste de guvernanță și 20 de teste ale celorlalte module ale reactorului Maven. Cele 27 de rapoarte JUnit din fiecare ediție consemnează zero eșecuri, erori sau teste sărite. [Măsurătorile GOV-006](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/evidence/GOV-006/README.md) descriu costul analizării surselor într-un singur lot.

| Versiunea bibliotecii | Producător | Dovezi ale consumatorului la adoptarea g3, per ediție |
|---|---|---|
| `1.0.0-g3` | 128 de teste; fără eșecuri, erori sau teste omise | 110 teste de guvernanță + 20 în celelalte module ale reactorului; 27 de rapoarte originale |

Cele 130 de identități de test din rularea de adoptare au corespuns selecției g2 acceptate. Calificarea documentației și a bibliotecii rămâne separată de dovezile execuției aplicației.

- Proiecția `JavaSourceFacts.references` conține identificatori și selecții de membri; numele referințelor de metodă cer AST-ul expus sau `codeOnly`.
- Wrapper-ul păstrează regula locală și fixture-ul negativ pentru sintaxa pe care o guvernează.
- Ediția `1.0.0-g3` repară identitățile logice ale fragmentelor de adnotări fără pachet. Wrapper-ele locale decid în continuare acceptanța consumatorului; cele 128 de teste trecute ale producătorului califică separat ediția comună.

Rulați wrapper-ele locale după instalarea perechii distribuite. Un raport al producătorului nu reprezintă execuția testelor acestui proiect.

Dovezile istorice își păstrează intrările și limitele. O modificare de POM sau documentație cere o verificare nouă pentru acel domeniu; recalcularea hash-urilor nu este reexecutare.

<details>
<summary><strong>Comenzi — pregătire Maven</strong></summary>

```powershell
mvn -B -ntp validate
```

Folosiți apoi selecția de guvernanță documentată în README-ul modulului local. Nu folosiți execuții E2E pentru a demonstra proprietăți care se verifică prin teste de componentă.

</details>
