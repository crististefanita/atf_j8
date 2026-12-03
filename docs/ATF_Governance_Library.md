# Biblioteca de guvernanță — distribuire și acceptanță

## Pe scurt

Integrarea Governance Kit folosește o pereche JAR/POM fixată și un profil local explicit. Testele native verifică o încălcare și remedierea ei prin API-ul publicat. Consultă [ghidul binarului](../lib/README.Governance.md).

| Mecanism comun | Decizie locală | Dovadă la consumator |
|---|---|---|
| Markdown și legături | Limbă, limite pentru legende și legături obligatorii pentru testare | [Testele documentației](../atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java) |
| Fapte Java și Maven | Sensul dependențelor, responsabilul SDK și limitele de sursă | [Verificările codului](../atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java) |
| Inventar și XML nativ | Responsabilii surselor, motorul browserului și identitatea raportului | [Admiterea dovezilor](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Identitatea publicației | ID-uri de reguli obligatorii și descoperirea nativă JUnit | [Testele de adoptare](../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) |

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

- Inventarul furnizează fișierele verificate.
- Profilul proiectului stabilește domeniul și limitele.
- Testele native verifică abaterea și remedierea ei.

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

[Politica de consum](../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) definește graful modulelor, inventarul documentelor și limitele verificate. Adaptorul local păstrează ID-urile publicate ale regulilor și adaugă fișierul afectat și comanda de reverificare. Testul de adoptare folosește același adaptor ca analiza proiectului.

## Distribuire și portabilitate

Perechile JAR/POM din `lib/` păstrează dependențele tranzitive. Maven le pregătește folosind căi relative la proiect. Testele verifică originea și hash-ul claselor încărcate efectiv.

Pentru consumatori rulați în paralel, folosiți repository-uri Maven locale distincte prin `-Dmaven.repo.local`. Într-un cache comun, terminați bootstrap-ul înaintea JVM-urilor native și serializați reinstalările; Windows poate bloca JAR-urile încărcate.

## Verificare și limite

Producătorul a calificat g3 cu 128 de teste native. Garda de descoperire a consumatorului consemnează trei cazuri transferate și verifică sursa fixată și numele raportului producătorului.

- Producătorul acoperă formele declarațiilor, comentariile și formatarea adnotărilor. [Testele producătorului](https://github.com/crististefanita/atf_j0/blob/efb945f81e8703c3b957bdcb1720464aa6b5f106/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java)
- Consumatorul verifică politica de separare prin linii goale, diagnosticul cu fișier și linie și o intrare remediată. [Testele consumatorului](../atf-governance/src/test/java/com/atf/governance/JavaSeparationRulesTest.java)

Rulează adaptoarele JUnit locale pentru calificarea versiunii curente. Dovezile istorice își păstrează domeniul, intrările și hash-urile originale.

<details>
<summary><strong>Comenzi — pregătire Maven</strong></summary>

```powershell
mvn -B -ntp validate
```

Folosiți apoi selecția de guvernanță documentată în README-ul modulului local. Nu folosiți execuții E2E pentru a demonstra proprietăți care se verifică prin teste de componentă.

</details>
