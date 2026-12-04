# Biblioteca de guvernanță — distribuire și acceptanță

## Pe scurt

Integrarea Governance Kit folosește o pereche JAR/POM fixată și un profil local explicit. Testele native verifică o încălcare și remedierea ei prin API-ul publicat. Consultă [ghidul binarului](../../lib/README.Governance.md).

| Mecanism comun | Decizie locală | Dovadă la consumator |
|---|---|---|
| Reguli Markdown, feedback și identitate | Limbă, limite ale legendelor, formatul feedbackului activ și denumiri publicate | [Verificările proiectului](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |
| Tabele Markdown de dovezi | Antete vizibile, operații urmărite și directoarele de test permise | [Verificările ghidului de testare](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) |
| Surse Java, Maven și detectarea copiilor | Surse obligatorii, sensul dependențelor și responsabilul SDK | [Testele de responsabilitate](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java) |
| Declarații de teste Java | Identitățile scenariilor Shop și o singură sursă de test pentru ambele motoare | [Alinierea scenariilor](../../atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java) |
| Inventar și XML nativ | Responsabilii surselor, motorul browserului și identitatea raportului | [Admiterea dovezilor](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Controlul schimbărilor de teste | Căile protejate, verificările de guvernanță și registrul responsabilului | [Control JUnit](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java) · [Registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md) |
| Identitatea publicației | Perechile JAR/POM încărcate pentru Governance Kit și Extent | [Adoptarea kitului](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) · [Perechea Extent](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |

Publicația activă este `atf.api:atf-governance-kit:1.0.0-g12`, cu dependența neutră `atf.api:atf-core:1.0.0-c6`. Dovezile istorice păstrează versiunile și hash-urile originale.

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

- Inventarul furnizează fișierele verificate.
- Profilul proiectului stabilește domeniul și limitele.
- Testele native verifică abaterea și remedierea ei.

</details>

<details>
<summary><strong>Referințe — surse ale contractului</strong></summary>

- [POM-ul proiectului](../../pom.xml) declară bootstrap-ul și versiunea livrată.
- [Ghidul de integrare](../../lib/README.Governance.md) separă mecanismele comune de responsabilitățile locale.
- [Cititorul nativ comun](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) reconciliază identitățile, totalurile și rezultatele Surefire.
- [Exemplul de integrare la consumator](https://github.com/crististefanita/atf_j1/blob/5e9b60b6ca303a7b551886e68de8d2816608954b/atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java#L32) verifică o regulă comună pe o intrare invalidă și pe corecția ei.
- [Registrul local al schimbărilor de teste](ATF_Test_Changes_Baseline.md) aplică politica proiectului pentru căile protejate și dovada nativă a documentației de testare. [Registrul de referință](https://github.com/crististefanita/atf_j1/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) leagă feedbackul responsabilului, căile Git exacte și dovada nativă. [Feedbackul producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) · [Feedbackul local](../feedback/README.md)
- [Cazurile de dovezi ale producătorului](https://github.com/crististefanita/atf_j0/blob/1b69c44033ad642e1c1a554c6c121e2d8135be9f/atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java) acoperă fișierele fixate în Git și inventarele exacte ale catalogului.
- [Testul local de admitere](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) aplică modelul rapoartelor native și verificării motorului.

</details>

## Granițe și personalizare

[Politica de consum](../../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) definește graful modulelor și limitele verificate. [Politica dovezilor Shop](../../atf-governance/contracts/shop/evidence-contract.json) stabilește identitățile scenariilor selectate și dovezile pentru ambele motoare. Testele native aplică mecanismele publicate acestor decizii locale.

Producătorul testează rezolvarea adnotărilor Java și comportamentul parserului XML. Adaptorul Shop verifică cele șase metode selectate și marcajul motorului. Admiterea dovezilor cere o singură apariție a `ui.engine` în document, declarată direct în suita originală.

Testele native apelează direct regulile comune pentru feedback, denumiri și detectarea codului copiat. Amprentele surselor și artefactelor folosesc același mecanism publicat de inventariere. Deciziile locale stabilesc fișierele aprobate, componența lotului Extent și dovezile necesare fiecărui scenariu Shop.

| Domeniul feedbackului | Responsabil | Dovadă de închidere |
|---|---|---|
| Defect în regula comună sau în interpretarea raportului unui instrument | Producătorul Governance Kit | Încălcare minimă și remediere, ID de regulă păstrat, JAR/POM calificat |
| Politică sau adoptare locală | Acest proiect | Test local legat de sursă, caz negativ, remediere și ambele ediții ale documentației |

Folosește [registrul de feedback al producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) pentru mecanisme comune. Include ID-ul regulii, fișierul sau raportul afectat și constatarea așteptată. În acest proiect, păstrează acțiunile de adoptare în [feedbackul activ](../feedback/README.md).

Acceptă o publicație după calificarea producătorului, verificarea binarului încărcat și testele consumatorului. Reverifică politicile locale pe sursa curentă, inclusiv cazul negativ și remedierea lui.

Revizia dovezilor citește fiecare suită nativă o singură dată. Cititorul comun returnează contoarele originale, rezultatele testelor și proprietățile repetate. Adaptorul local cere o singură etichetă a motorului și verifică scenariul nominal față de contractul său de execuție.

## Distribuire și portabilitate

Perechile JAR/POM din `lib/` păstrează dependențele tranzitive. Maven le pregătește folosind căi relative la proiect. Testele verifică originea și hash-ul claselor încărcate efectiv.

Pentru consumatori rulați în paralel, folosiți repository-uri Maven locale distincte prin `-Dmaven.repo.local`. Într-un cache comun, terminați bootstrap-ul înaintea JVM-urilor native și serializați reinstalările; Windows poate bloca JAR-urile încărcate.

## Verificare și limite

Perechea publicată include reguli comune pentru documentație, Java și dovezi. Recipisa consemnează binarul exact, intrările sigilate și identitățile cazurilor din rapoartele Surefire originale.

- [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) leagă fiecare test retras din proiectul consumator de cazul calificat al producătorului.
- [Testul de adoptare](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verifică sigiliul surselor, cazurile producătorului, JAR-ul încărcat și descoperirea testelor locale.

- `MavenSourceOwnership` verifică rădăcinile Java convenționale din modulele declarate direct în reactorul Maven. Testul local păstrează ordinea modulelor, directorul fiecărui pachet și limitele SDK. [Controlul surselor](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

- Producătorul acoperă formele declarațiilor, comentariile și formatarea adnotărilor. [Testele producătorului](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java)
- Consumatorul verifică separarea prin linii goale, diagnosticul cu fișier și linie și o intrare remediată în testul granițelor de sursă. [Controalele consumatorului](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java)

Rulează adaptoarele JUnit locale pentru calificarea versiunii curente. Dovezile istorice își păstrează domeniul, intrările și hash-urile originale.

Pentru analiza statică, păstrează XML-ul original, versiunea fixată a instrumentului și fișierele sursă selectate. Cititorul comun verifică acoperirea raportului față de acel inventar. [Cititorul publicat pentru analiză](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeAnalyzerReports.java)

- Consideră verificarea eșuată dacă lipsesc fișiere, chiar când analizorul raportează zero constatări.
- Rulează din nou testele de componentă ale modulului afectat. Păstrează rezultatele lor separat de dovada analizei statice.
- Analizează constatările din profilul comun Checkstyle pe reguli și module înainte ca o regulă să devină obligatorie. [Profilul de calitate publicat](https://github.com/crististefanita/atf_j0/blob/c3a0986fdf98ea27303ec6061aa634d65503bd33/atf-governance-kit/toolkit/README.md#profiles-and-native-checks)

Cititorul Node publicat opțional verifică independent identitățile Surefire și rezultatele numerice. Admiterea Java verifică apartenența directă la suită, forma exactă a contoarelor și dovada motorului. Consemnează versiunea instrumentului, domeniul și rezultatul verificării. [Contractul instrumentelor](https://github.com/crististefanita/atf_j0/blob/db44704c/atf-governance-kit/toolkit/README.md)

<details>
<summary><strong>Comenzi — pregătire Maven</strong></summary>

```powershell
mvn -B -ntp validate
```

Folosiți apoi selecția de guvernanță documentată în README-ul modulului local. Nu folosiți execuții E2E pentru a demonstra proprietăți care se verifică prin teste de componentă.

</details>
