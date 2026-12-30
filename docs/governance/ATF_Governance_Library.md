# Biblioteca de guvernanță — distribuire și acceptanță

Governance Kit furnizează verificările reutilizabile. Proiectul stabilește politica locală și verifică publicația încărcată efectiv. Pentru instalare, consultă [ghidul binarului și al configurării Maven](../../lib/README.Governance.md).

<a id="library-adoption"></a>

## De la publicare la acceptarea locală

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Producer["Probe producător"] -->|califică| Pair["JAR/POM"]
    Pair -->|oferă reguli| Wrapper["JUnit local"]
    Profile["Profil local"] -->|alege domeniul| Wrapper
    Wrapper -->|verifică| Proof["Refuz și remediere"]
```

<details>
<summary><strong>Legendă — cine decide și ce dovedește</strong></summary>

- **Producătorul** califică regula comună și publică perechea cu probele ei native.
- **Consumatorul** declară inventarul, căile protejate, pragurile și scenariile selectate. Proiectul deține fișierele aprobate, cohorta Extent și dovezile fiecărui scenariu Shop.
- **Dovada nativă** verifică perechea încărcată, apoi exercită regula cu un caz admis și un refuz sau o remediere.

</details>

<details>
<summary><strong>Referințe — contractul adoptării și testele</strong></summary>

- [POM-ul proiectului](../../pom.xml) declară pregătirea și publicația selectată.
- Folosește cache-uri Maven distincte la rulări paralele. Într-un cache comun pe Windows, termină pregătirea înaintea JVM-urilor și serializează reinstalările.
- [Testul perechii încărcate](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) verifică identitatea la rulare. [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) leagă testele locale retrase de probele calificate ale producătorului.
- [Suita de adoptare](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L155) verifică calificarea producătorului și descoperirea locală Jupiter. Păstrează domeniul fiecărei recipise istorice.

</details>

<a id="library-ownership"></a>

## Decizii locale și dovezi executabile

| Ce furnizează kitul | Ce aparține proiectului | Dovadă nativă |
|---|---|---|
| Reguli Markdown, feedback și identitate | [Profilul documentației](../../atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java) | [Verificările documentației](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L187) · [Tabelele de dovezi](../../atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java) |
| Java, Maven și detectarea copiilor | [Direcția modulelor, limitele SDK și pragurile](../../atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) | [Încălcare și remediere](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L67) · [Responsabilități](../../atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java) |
| Declarații de teste Java și XML nativ | [Șase scenarii Shop și dovezile între motoare](../../atf-governance/contracts/shop/evidence-contract.json) | [Alinierea scenariilor](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) · [Refuzul altei execuții](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java#L43) |
| Poarta schimbărilor protejate | [Căi, aprobări și recipise](ATF_Test_Changes_Baseline.md#test-change-review) | [Controlul schimbărilor protejate](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java#L17) |
| Identitatea publicației | Perechile Governance Kit și Extent încărcate | [Testul kitului](../../atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java#L59) · [Testul perechii Reporting](../../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java#L94) |

<details>
<summary><strong>Limitele dovezilor — XML nativ, analiză și probele producătorului</strong></summary>

| Dovadă | Ce stabilește |
|---|---|
| [Cititorul de XML nativ](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) | O singură citire păstrează contoarele, rezultatele și proprietățile repetate. Admiterea cere exact o apariție `ui.engine` direct în suita originală și verifică selecția nominală. |
| [Probele producătorului](https://github.com/crististefanita/atf_j0/blob/1b69c44033ad642e1c1a554c6c121e2d8135be9f/atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java) · [Spațierea Java](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java) | Producătorul acoperă inventarele exacte și formele declarațiilor Java. Testele locale verifică domeniul modulelor și diagnosticul cu fișier și linie. |
| [Cititorul analizei statice](https://github.com/crististefanita/atf_j0/blob/351f868a1e9012f9b95937858230c6f24c259209/atf-governance-kit/src/main/java/atf/governance/reports/NativeAnalyzerReports.java) · [Profilul de calitate](https://github.com/crististefanita/atf_j0/blob/c3a0986fdf98ea27303ec6061aa634d65503bd33/atf-governance-kit/toolkit/README.md#profiles-and-native-checks) | Păstrează XML-ul original, versiunea instrumentului și inventarul surselor. Fișierele lipsă invalidează acoperirea chiar cu zero constatări. Păstrează separat rezultatele componentelor și evaluează regulile pe module înainte de a le face obligatorii. |
| [Verificarea opțională cu Node](https://github.com/crististefanita/atf_j0/blob/db44704c/atf-governance-kit/toolkit/README.md) | Compară identitățile Surefire și rezultatele numerice. Consemnează versiunea, domeniul și rezultatul verificării independente. |

</details>

<a id="library-review-handoff"></a>

## Unde predă LangGraph controlul

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Context["Context citat"] -->|salvează| Checkpoint["Checkpoint"]
    Checkpoint -->|compară intrări| Inputs{"Intrări identice?"}
    Inputs -->|cere verdict| Native["Verificator nativ"]
    Inputs -->|are verdict| Saved["Verdict păstrat"]
    Inputs -->|schimbate| Stop["Oprire reluare"]
```

<details>
<summary><strong>Legendă — context și autoritate</strong></summary>

- **Contextul** orientează revizia. Checkpointul păstrează sursele recuperate și identitatea intrărilor până la reluare.
- **Verificatorul nativ** decide admiterea dovezilor. Cu aceleași intrări, pilotul refolosește verdictul păstrat sau apelează verificatorul. Schimbarea intrărilor oprește reluarea.

</details>

<details>
<summary><strong>Referințe — contractul reluării și probele</strong></summary>

- [Contractul reluării LangGraph](../RAG.md#langgraph-review) stabilește regulile de execuție și reîncercare.
- [Adaptorul pilotului](../../atf-rag/pilot/pilot.mjs#L81) restaurează checkpointul și verifică intrările. [Testul negativ](../../atf-rag/pilot/pilot.test.mjs#L118) verifică oprirea timpurie.

</details>

<a id="library-feedback"></a>

## Unde raportezi o constatare

| Cine răspunde de schimbare | Unde o consemnezi | Ce o închide |
|---|---|---|
| Regula reutilizabilă sau cititorul unui instrument | [Feedbackul producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/feedback/ATF_Governance_Library_Feedback.md) · [Registrul producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md) | ID-ul regulii, fișierul sau raportul afectat, încălcarea minimă și remedierea, perechea calificată |
| Politica sau adoptarea locală | [Feedback local](../feedback/README.md) · [Selecția de guvernanță](../../atf-governance/README.md) | Test nativ legat de sursă, refuz și remediere, documentație în ambele ediții |
