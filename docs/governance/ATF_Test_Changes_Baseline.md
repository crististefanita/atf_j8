# Registrul schimbărilor de teste

## Pe scurt

Proiectul răspunde de testele și controalele proprii. Producătorul bibliotecii întreține regulile comune. Registrul leagă schimbările protejate de domeniul revizuit și de rezultatul nativ.

## Ce intră în revizie

- Surse și date de test. Revizuiește aserțiunile, selecția, acoperirea și așteptările pe care le exprimă.
- Configurația de compilare și rulare. Revizuiește efectele asupra execuției, raportării și dovezilor păstrate.
- La mutare, declară ambele căi și aprobă eliminarea celei inițiale.

[Profilul căilor protejate](../../atf-governance/contracts/test-change-paths.txt) definește domeniul local. Include sursele de test, fișierele POM și setările de rulare.

O [constatare de calitate](Code_Quality.md) identifică schimbarea de revizuit. Dacă remedierea atinge o cale protejată, registrul păstrează aprobarea și dovada nativă.

<a id="test-change-review"></a>

## De la schimbare la dovadă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Traseul unei schimbări de test
    accDescr: Domeniul trece prin aprobare, probă nativă și înregistrare.
    Scope["Domeniu"] -->|trimite| Owner["Aprobare"]
    Owner -->|aprobă| Proof["Dovadă"]
    Proof -->|verifică| Record["Registru"]
```

<details>
<summary><strong>Legendă — roluri și dovezi</strong></summary>

- **Domeniu.** Stabilește baza Git completă și căile protejate exacte. Starea `DRAFT` consemnează propunerea.
- **Aprobare.** Responsabilul modulului explică schimbarea și aprobă declarația `ACTIVE` în [feedback](../feedback/README.md). Verifică termenul și selecția nativă.
- **Dovadă.** Într-o copie de lucru izolată, folosește aceeași sursă pentru refuzul așteptat și rularea după remediere. Păstrează rezultatul original `TEST-CHANGE-REQUIRED` cu calea și baza.
- **Registru.** Responsabilul de guvernanță verifică rezultatele native și dovada asociată înainte de a marca intrarea `VERIFIED`.

</details>

<details>
<summary><strong>Referințe — politică și punct de intrare nativ</strong></summary>

- [Politica proiectului](Governance.md)
- [Punctul de intrare pentru revizie](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java)
- [Registrul bibliotecii comune](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md)

</details>

## Rularea reviziei

Înainte de compilare, compară căile declarate cu diferența protejată și confirmă selecția nativă pentru fiecare rulare. Păstrează rezultatele originale în afara copiei de lucru.

<details>
<summary><strong>Comenzi native și păstrarea dovezii</strong></summary>

- Folosește valorile din domeniul revizuit. Urmează [contractul de comenzi al producătorului](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/README.md) pentru a pregăti domeniul și a înregistra dovada.
- Retrage temporar aprobarea și rulează controlul pentru refuz. Restabilește aprobarea și folosește selecția pozitivă declarată, cu același identificator al domeniului.
- Păstrează fiecare fișier Surefire XML original. În CI, transmite baza completă a reviziei prin `ATF_TEST_CHANGE_BASE_REF`.

```powershell
$base = '<full ancestor Git SHA>'
$archive = '<path to the external evidence directory>'
$stamp = '<scope stamp prepared by the Governance Kit>'
$selection = '<exact positive Surefire selection from the control>'

mvn -B -ntp -pl atf-governance -am -DskipTests install
mvn -B -ntp -pl atf-governance "-Dtest=$selection" "-Datf.governance.testChanges.baseRef=$base" "-Datf.governance.testChanges.evidenceDirectory=$archive" "-Datf.governance.testChanges.runStamp=$stamp" test
```

</details>

<a id="ci-receipt-review"></a>
### Recipisă arhivată în Actions

Folosește [fluxul de revizie protejată](../../.github/workflows/test-change-review.yml) pentru a califica schimbările aprobate și a verifica recipisele originale.

<details>
<summary><strong>Calificarea și verificarea recepției arhivate</strong></summary>

| Intrare sau rezultat | Ce folosești |
|---|---|
| Bază de revizie | Strămoșul exact revizuit din istoricul candidatului. |
| Calificarea controalelor | Folosește identificatorii aprobați pentru refuz și selecția Maven declarată. Rularea care le produce publică recipisele. |
| Rularea cu recipisa | Selectează rularea reușită care a produs originalele. Fluxul restabilește arhiva din acea încercare. |
| Dovezile reviziei | Păstrează domeniul, diagnosticele și rezultatul nativ al reviziei. |

</details>

Fluxul verifică arhiva față de rularea și încercarea care au produs-o. Poarta nativă verifică apoi domeniul și selecția declarată.

## Controale verificate

Fiecare intrare consemnează o revizie încheiată. O revizie nouă folosește propria bază Git și aprobare, cu dovezi pentru domeniul modificat.

<details>
<summary><strong>Cum găsești rapoartele originale</strong></summary>

- Caută controlul după ID și deschide `receipts/<evidenceSha256>/receipt.properties` în arhiva externă.
- `scope.properties` identifică domeniul Git și sursa testată.
- Compară rapoartele originale `rejected-*.xml` și `passing-*.xml` enumerate în manifest.

</details>

<a id="source-retrieval-review"></a>

<details>
<summary><strong>Regăsirea surselor și CLI-ul nativ</strong></summary>

```yaml
testChanges:
  - id: F-077-EN
    status: VERIFIED
    evidenceSha256: 78cd01e1b3ece382914285215b8c3d3b87bd1f8a4db1d61732710702bf8ff72d
    base: 7d3fe0e48dc7bea963bac087e7770e029afc1671
    expires: 2027-01-03
    reason: Check README routes, RO and EN invoice paraphrases and source diversity while preserving original citations and the distinction between discovered and declared malformed UTF-8.
    proof: 'mvn -B -ntp -pl atf-rag,atf-governance -Dtest=SourceRetrievalTest,ReviewCliTest,ProtectedTestChangesIT -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
```

</details>

<details>
<summary><strong>Admiterea dovezilor și responsabilitatea pentru reguli</strong></summary>

```yaml
testChanges:
  - id: F-080-EN-ADMISSION
    status: VERIFIED
    evidenceSha256: d8ce9b06689bfc83b4e1b7ac61c481e1e08f185520f65b17dbc0fbedc71a2f68
    base: d84fd8c73ccafbba6d7c74a5b5d2534530f62814
    expires: 2027-01-03
    reason: Bind evidence admission, guide inventory and diagram limits to the exact changed governance sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
  - id: F-080-RO-ADMISSION
    status: VERIFIED
    evidenceSha256: 5858a6b4b9e397be36971d1f45cd4c20245e6a48ac2eb4818ee20a8ac8355a58
    base: 3d12bd998998265edf022f7957d525e05c4b4573
    expires: 2027-01-03
    reason: Bind evidence admission, guide inventory and diagram limits to the exact changed governance sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
  - id: F-080-EN-OWNERS
    status: VERIFIED
    evidenceSha256: d2ce37f382fc3d5459326fee5abdcbb5ef462885b5eeef6cb1bd27a9ae38ebfd
    base: 4c0909a70349572293aaff2449e525b64494fa7f
    expires: 2027-01-03
    reason: Retire producer-owned fixtures and expose a separate native report destination.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    allowDelete: true
    paths:
      - atf-governance/pom.xml
      - atf-governance/src/main/java/com/atf/governance/GovernanceOwnershipRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/evidence/HistoricalEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DiagramSupportRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java
      - atf-governance/src/test/resources/governance/producer-owned-tests.tsv
  - id: F-080-RO-OWNERS
    status: VERIFIED
    evidenceSha256: 171fb88ed3edfb56b578c00c50824fe2927f76a9f2124dceb038ce811fa3f5ab
    base: 08e7db56bbce0578b3cba008c685b580c3d58c0e
    expires: 2027-01-03
    reason: Retire producer-owned fixtures and expose a separate native report destination.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    allowDelete: true
    paths:
      - atf-governance/pom.xml
      - atf-governance/src/main/java/com/atf/governance/GovernanceOwnershipRules.java
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/evidence/HistoricalEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DiagramSupportRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/evidence/HistoricalEvidenceRulesTest.java
      - atf-governance/src/test/resources/governance/producer-owned-tests.tsv
```

</details>

<details>
<summary><strong>Adoptarea inițială a controlului comun</strong></summary>

```yaml
testChanges:
  - id: F-079-EN-G12-CURRENT
    status: VERIFIED
    base: d68e129e4759efce371f88c4402034fc89f6f20c
    expires: 2027-01-03
    reason: Wire the shared protected test-change gate and preserve localized governance paired with engine-neutral Shop component proof.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: 4f83bf8d7ab4fdba2a2cd59911f3562e3753c6a5fc262c2d6a4b2b7d39768424
    paths:
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - lib/library-provenance.json
      - pom.xml
  - id: F-079-RO-G12-CURRENT
    status: VERIFIED
    base: bcda856ffafdc02d6000cf14bf8596dd1881e45e
    expires: 2027-01-03
    reason: Wire the shared protected test-change gate and preserve localized governance paired with engine-neutral Shop component proof.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest,com.atf.governance.GovernanceRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: ba037d464ea4ec395cfcfe715d00a527601d847bc630a75de668dab7bc2a0df6
    paths:
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - lib/library-provenance.json
      - pom.xml
```

</details>

<details>
<summary><strong>Rularea nativă și dovezile Extent originale</strong></summary>

```yaml
testChanges:
  - id: F-078-EN-RUN
    status: VERIFIED
    evidenceSha256: f5bd6c1ff3541360cdbc37f8329670b5fdfb42d19341c6278857cf005d420938
    base: a7a48cdffbb742ae2c1eaef14fe279c3251441b0
    expires: 2027-01-03
    reason: Bind the original Surefire case output to the audited Extent run and reject foreign run evidence.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
  - id: F-078-RO-RUN
    status: VERIFIED
    evidenceSha256: 840e2ba1e7e6246cd61c28101625c01622a33f8dd49c42a28c93817a7c88554d
    base: 689a9f3f0cf8f002b2e0e48f47c0cc01ff322e09
    expires: 2027-01-03
    reason: Bind the original Surefire case output to the audited Extent run and reject foreign run evidence.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
```

</details>

<details>
<summary><strong>Guvernanța catalogului UI</strong></summary>

```yaml
testChanges:
  - id: UI-DOC-EN
    status: VERIFIED
    evidenceSha256: 58aec82ff4bbe007bbe5b1149e59ed90117663de5d9d4d5be3bed61493e90119
    base: 5d109e7bcc859b9e2a7394d294f6cdbfc782d614
    expires: 2027-01-03
    reason: "Check that the UI catalog reflects the public methods on UiActions."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
  - id: UI-DOC-RO
    status: VERIFIED
    evidenceSha256: cceca57995b56010fd23d3bb2d08aa354a6925d0ddf8ff0ffa4217592d07b80d
    base: 9822d69f18d3035758482d4debb21f9807a0f58e
    expires: 2027-01-03
    reason: "Verifică dacă documentația UI reflectă metodele publice din UiActions."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
```

</details>

<a id="langgraph-pilot-evidence"></a>

<details>
<summary><strong>Pilotul LangGraph și aprobarea nativă</strong></summary>

- [Ghidul RAG](../RAG.md) arată cum se rulează pilotul opțional.
- Dovezile native leagă fiecare schimbare aprobată de refuzul și remedierea originale pe baza Git exactă.
- Deschide manifestul pilotului la `pilot/2f0b057d8ece6809ab230c65da408bca5c7c5c1106e0587e17fe0f4ed9c640aa/manifest.json` în aceeași arhivă externă. Manifestul leagă dovezile native de rulările reluate și de amprentele fișierelor.
- Dovezile de reluare acoperă un verdict nativ pozitiv, un refuz nativ și refuzul dovezilor schimbate înainte de verificare.

```yaml
testChanges:
  - id: F-083-EN
    status: VERIFIED
    evidenceSha256: e8efb75a826185ad2c005bcb82a216240b8ee13cd8e25ca47c6964515d00cb40
    base: 6a63bc91de2cbb8ad2afbc7fdde8e3affb184d6d
    expires: 2027-01-03
    reason: Bind the local LangGraph pilot, dependency lock, native adapter and replay tests to the protected scope.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest test'
    paths:
      - atf-governance/pom.xml
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/package-lock.json
      - atf-rag/pilot/package.json
      - atf-rag/pilot/pilot.mjs
      - atf-rag/pilot/pilot.test.mjs
      - atf-rag/pilot/review-inputs.mjs
  - id: F-083-RO
    status: VERIFIED
    evidenceSha256: bfae7a458342403770b1497692e991048c4a3b1a29e5cb40000868f1f44eeca4
    base: 2773bed7a9660a6c9233aa48c78d449f9a00d9e2
    expires: 2027-01-03
    reason: Bind the local LangGraph pilot, dependency lock, native adapter and replay tests to the protected scope.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest test'
    paths:
      - atf-governance/pom.xml
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/package-lock.json
      - atf-rag/pilot/package.json
      - atf-rag/pilot/pilot.mjs
      - atf-rag/pilot/pilot.test.mjs
      - atf-rag/pilot/review-inputs.mjs
```

</details>

<details>
<summary><strong>Compilarea exemplelor UI</strong></summary>

```yaml
testChanges:
  - id: UI-API-EN
    status: VERIFIED
    evidenceSha256: 54ab9974973285d90d0a5491f2cd81b72ba9dafc3bc0623d915f79c98994c315
    base: 102aea78482872a07267c8a9cf453085f2f4fbd6
    expires: 2027-01-03
    reason: "Compile the documented examples against the current UI API and reject invalid calls."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.UiCatalogExamplesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/UiCatalogExamplesTest.java
  - id: UI-API-RO
    status: VERIFIED
    evidenceSha256: b95d1675397af631886b850538b668da92b57b78cdd897010f27f0bdc49fe96d
    base: 76e4429bffebaaeb3f51c452a96fcba0a42d6389
    expires: 2027-01-03
    reason: "Compilează exemplele documentate cu API-ul UI curent și respinge apelurile invalide."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.UiCatalogExamplesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/UiCatalogExamplesTest.java
```

</details>

<details>
<summary><strong>Guvernanța prozei concise</strong></summary>

```yaml
testChanges:
  - id: DOC-READ-EN
    status: VERIFIED
    evidenceSha256: df9c2ba9d971896b7633d79ee6e6f61593668abdc7921f8e36104c8f401a7d39
    base: 1b76aabdedbf944e22f4c87963b0c3e0798d8ee1
    expires: 2027-01-03
    reason: "Bound visible prose and explain how to repair a dense paragraph."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
  - id: DOC-READ-RO
    status: VERIFIED
    evidenceSha256: d3240426e7224eb6309257b696255ec5e48546d9648e7d5a117e282b01e6da8a
    base: d1c1bb2fe5c85d1a973454f4456688d709df730d
    expires: 2027-01-03
    reason: "Limitează proza vizibilă și explică remedierea potrivită pentru fiecare paragraf dens."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
```

</details>

<details>
<summary><strong>Guvernanța prozei concise</strong></summary>

```yaml
testChanges:
  - id: DOC-DIAGRAM-EN
    status: VERIFIED
    evidenceSha256: a46e1698f56b6003bdb7c653f496f8956bb2476ce42a67d8e778fd3d6bbcddc0
    base: 80ce8f63730b08c7dd7159b558db14a5df13419b
    expires: 2027-01-03
    reason: "Keep the opening diagram focused on one question and explain how to repair it."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
  - id: DOC-DIAGRAM-RO
    status: VERIFIED
    evidenceSha256: 407512ede2713b59c8cf7128a2a3cb1317969df9130938f6b48924971a97e172
    base: 1f476faae880d81aca732f94ec69d4dd1ed63158
    expires: 2027-01-03
    reason: "Păstrează diagrama de intrare orientată pe o singură întrebare și explică remedierea."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
```

</details>

<a id="ui-operation-proof-review"></a>

<details>
<summary><strong>Dovezi verificate pentru operațiile UI</strong></summary>

```yaml
testChanges:
  - id: DOC-UI-PROOF-EN
    status: VERIFIED
    evidenceSha256: 1cd6a98d04dc96a10525c40f3d2cf8960e8af947331802de33f55c86c8662307
    base: 071fc310f56612463ab26e64820e2c76b392c7c4
    expires: 2027-01-03
    reason: Keep the operation matrix in the detailed guide and report a missing component evidence link at its row.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: DOC-UI-PROOF-RO
    status: VERIFIED
    evidenceSha256: 7347044520703d12bae0c30c3c8e8dbbde756a8cc7fd85ad9555e8506ff32c4b
    base: b637bd16814056983803936d52147547a6fcd7f0
    expires: 2027-01-03
    reason: Keep the operation matrix in the detailed guide and report a missing component evidence link at its row.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>

<details>
<summary><strong>Recepțiile strategiei de testare</strong></summary>

Înregistrările istorice păstrează identificatorii și formulările legate de dovezile lor.

```yaml
testChanges:
  - id: J8-CANONICAL-TEST-STRATEGY-EN
    status: VERIFIED
    base: 4f1d0bdc4edd7996fb0438e2a2d3ca3d9e6bc9af
    expires: 2027-01-03
    reason: Require the canonical testing strategy and its visible route in the native JUnit documentation review.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: ec4522dbf9fa3c572c515cda90466fe9c3f080e401503673de3267d2bcc7d292
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: J8-CANONICAL-TEST-STRATEGY-RO
    status: VERIFIED
    base: b879839bd09691d58e49e0e0529e795dbe055d6b
    expires: 2027-01-03
    reason: Require the canonical testing strategy and its visible route in the native JUnit documentation review.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    evidenceSha256: 8b49f8297c345330a379614a82a04f1ecd47da7b8cb12e49eeefb076cb93dcf3
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>


## Dovezi pentru directoarele de guvernanță

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-GOVERNANCE-DIRECTORIES-20261209-EN
    status: VERIFIED
    evidenceSha256: 28981a4a87acef5bb5ec6f575984c20ef4b472aceec5dba83c73c635fe33aa01
    allowDelete: true
    base: d02bbd5d5277f056d3b624b52e191592820f0728
    expires: 2027-03-09
    reason: Group production review and Maven rules by responsibility and apply the published J0 package budget.
    proof: 'mvn -o -pl atf-governance "-Dtest=JavaGovernanceTest,ProtectedTestChangesIT,GovernanceRulesTest,ReviewContractTest,EvidenceAdmissionTest,SelectionEvidenceRulesTest,RenderingReviewTest,ApplicationAlignmentTest,ApplicationOwnershipRulesTest,ExternalReviewTest,SharedGovernanceAdoptionTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/MavenProfiles.java
      - atf-governance/src/main/java/com/atf/governance/MavenRules.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/maven/MavenProfiles.java
      - atf-governance/src/main/java/com/atf/governance/maven/MavenRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/DocumentationReceiptReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EngineParity.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidencePolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ParityPolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/RenderingReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ReviewContract.java
      - atf-governance/src/main/java/com/atf/governance/review/ReviewInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/SelectionEvidenceRules.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/EngineParity.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/ParityPolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/ReviewContract.java
      - atf-governance/src/main/java/com/atf/governance/review/presentation/RenderingReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/DocumentationReceiptReview.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ExternalReviewTest.java
      - atf-governance/src/test/java/com/atf/governance/review/RenderingReviewTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewContractTest.java
      - atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java
  - id: J8-GOVERNANCE-DIRECTORIES-20261209-RO
    status: VERIFIED
    evidenceSha256: 8a5d99d3cc5c4457f42c308876f80bc804eb4826241cb8a801deff056d907a57
    allowDelete: true
    base: 74606f07b54adf27e694df15838eef70a6ee9964
    expires: 2027-03-09
    reason: Grupează regulile Maven și de evaluare după responsabilitate și aplică pragul de pachete publicat în J0.
    proof: 'mvn -o -pl atf-governance "-Dtest=JavaGovernanceTest,ProtectedTestChangesIT,GovernanceRulesTest,ReviewContractTest,EvidenceAdmissionTest,SelectionEvidenceRulesTest,RenderingReviewTest,ApplicationAlignmentTest,ApplicationOwnershipRulesTest,ExternalReviewTest,SharedGovernanceAdoptionTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/GovernanceProfiles.java
      - atf-governance/src/main/java/com/atf/governance/MavenProfiles.java
      - atf-governance/src/main/java/com/atf/governance/MavenRules.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/maven/MavenProfiles.java
      - atf-governance/src/main/java/com/atf/governance/maven/MavenRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/DocumentationReceiptReview.java
      - atf-governance/src/main/java/com/atf/governance/review/EngineParity.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidencePolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ParityPolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/RenderingReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ReviewContract.java
      - atf-governance/src/main/java/com/atf/governance/review/ReviewInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/SelectionEvidenceRules.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/EngineParity.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/ParityPolicy.java
      - atf-governance/src/main/java/com/atf/governance/review/contract/ReviewContract.java
      - atf-governance/src/main/java/com/atf/governance/review/presentation/RenderingReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/DocumentationReceiptReview.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/GovernanceRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ExternalReviewTest.java
      - atf-governance/src/test/java/com/atf/governance/review/RenderingReviewTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewContractTest.java
      - atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java
```

</details>


## Dovezi pentru pachetele reactorului

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-REACTOR-PACKAGES-20261209-EN
    status: VERIFIED
    evidenceSha256: 789cfaf0364660c94b4424254481637a33eab728aff2913ba1826fd4d3ffb828
    allowDelete: true
    base: 535a6ac9e437fba10b18f2089c4f0858c2fd4570
    expires: 2027-03-09
    reason: Separate the audit contracts and governance test owners, and apply the J0 budget to both source sets.
    proof: 'mvn -o -pl atf-governance "-Dtest=JavaGovernanceTest,ProtectedTestChangesIT,GovernanceRulesTest,ReviewContractTest,EvidenceAdmissionTest,SelectionEvidenceRulesTest,RenderingReviewTest,ApplicationAlignmentTest,ApplicationOwnershipRulesTest,ExternalReviewTest,SharedGovernanceAdoptionTest,DocumentationRulesTest,ArtifactReleaseTest,ReportingPublicationTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ReportingPublicationTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/ShopScenarioSources.java
      - atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/application/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/application/ShopScenarioSources.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ReportingPublicationTest.java
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/AccountStageTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/CheckoutStageTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
      - atf-ui/src/test/java/com/atf/ui/UiContractTest.java
      - atf-ui/src/test/java/com/atf/ui/api/BrowserApiTest.java
  - id: J8-REACTOR-PACKAGES-20261209-RO
    status: VERIFIED
    evidenceSha256: 9976d155ac58c3121e85e41fc8c7a6be8e171d2f614168c50dc538214b65def8
    allowDelete: true
    base: f22a4c4f1deef565552d90afe10be5f6a0120b9d
    expires: 2027-03-09
    reason: Separă contractele de audit și responsabilitățile testelor, apoi aplică pragul J0 ambelor seturi de surse.
    proof: 'mvn -o -pl atf-governance "-Dtest=JavaGovernanceTest,ProtectedTestChangesIT,GovernanceRulesTest,ReviewContractTest,EvidenceAdmissionTest,SelectionEvidenceRulesTest,RenderingReviewTest,ApplicationAlignmentTest,ApplicationOwnershipRulesTest,ExternalReviewTest,SharedGovernanceAdoptionTest,DocumentationRulesTest,ArtifactReleaseTest,ReportingPublicationTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/ReportingPublicationTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/ShopScenarioSources.java
      - atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java
      - atf-governance/src/test/java/com/atf/governance/application/ApplicationOwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/application/ShopScenarioSources.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ReportingPublicationTest.java
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/AccountStageTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/CheckoutStageTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
      - atf-ui/src/test/java/com/atf/ui/UiContractTest.java
      - atf-ui/src/test/java/com/atf/ui/api/BrowserApiTest.java
```

</details>


## Dovezi pentru integrarea auditului Core

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-AUDIT-CONSUMER-20261210-EN
    status: VERIFIED
    evidenceSha256: cac3ffc699bce6d3ace588e1596850e581e73d3b41e369a63f2d187752abdc57
    allowDelete: false
    base: 76f9d69bb44e3c39f01406ec75c07e7946c2b4b5
    expires: 2027-03-09
    reason: Keep the existing core audit contract test on the relocated UiAuditEvent type.
    proof: 'mvn -o -pl atf-core,atf-ui,atf-reporting,atf-junit,atf-governance "-Dtest=ConfigurationTest,UiContractTest,ReportAdapterTest,BrowserApiReportTest,JUnitAdapterTest,JavaGovernanceTest,ProtectedTestChangesIT" -Dsurefire.failIfNoSpecifiedTests=false clean test'
    paths:
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
  - id: J8-AUDIT-CONSUMER-20261210-RO
    status: VERIFIED
    evidenceSha256: 474af7793710eb3eb9a9a6348a66b18efb2173ce69d7a418dadaed3ddae41bac
    allowDelete: false
    base: 48c428b8987f54a0d090bc283dcd6a894276f494
    expires: 2027-03-09
    reason: Păstrează testul contractului de audit din Core după mutarea tipului UiAuditEvent.
    proof: 'mvn -o -pl atf-core,atf-ui,atf-reporting,atf-junit,atf-governance "-Dtest=ConfigurationTest,UiContractTest,ReportAdapterTest,BrowserApiReportTest,JUnitAdapterTest,JavaGovernanceTest,ProtectedTestChangesIT" -Dsurefire.failIfNoSpecifiedTests=false clean test'
    paths:
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
```

</details>

<a id="reusable-naming"></a>

<details>
<summary><strong>Denumiri reutilizabile</strong></summary>

```yaml
testChanges:
  - id: REUSABLE-NAMING-EN
    status: VERIFIED
    evidenceSha256: 1e882173cc926af657d43be3e189e311761085209c5944d5f8d8045cba09bb6a
    allowDelete: false
    base: 3c1b036500705c77774177b5b94346891d65c13e
    expires: 2027-01-03
    reason: Confirm generic identities in maintained sources while preserving the original verified controls.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
  - id: REUSABLE-NAMING-RO
    status: VERIFIED
    evidenceSha256: 9c2161a4c5aa65cb320cbd5ccaa4d7cb009754511cfeeccce290314e4874045f
    allowDelete: false
    base: cbe9cbfd39de29c16f28072101fd4fd797b8f028
    expires: 2027-01-03
    reason: Confirm generic identities in maintained sources while preserving the original verified controls.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
```

</details>

## Ruta Shop si lizibilitatea dovezii

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: SHOP-REPORT-PARITY-EN
    status: VERIFIED
    evidenceSha256: ce1082c73e87847c4009198f2303aaa2c511f6e116f8afc3526d88dc62772178
    base: f6e239bbb8191805b31e904025e0ec64479309f4
    expires: 2027-01-03
    reason: Preserve the selected product route and make retained Shop checkpoints independently readable.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java
      - atf-shop/src/main/java/com/atf/shop/pages/CatalogPage.java
      - atf-shop/src/main/java/com/atf/shop/pages/ProductPage.java
      - atf-shop/src/main/java/com/atf/shop/validation/ShopEvidence.java
  - id: SHOP-REPORT-PARITY-RO
    status: VERIFIED
    evidenceSha256: 4ffa41f327b6fc01110e09151cca32336899ab347054ab8d3fd89605fd1211a7
    base: c0d98ad874b5a29548a6cf0d97cd5a4a80eb02f4
    expires: 2027-01-03
    reason: Verifica ruta produsului selectat si face validarile Shop pastrate lizibile pentru audit.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java
      - atf-shop/src/main/java/com/atf/shop/pages/CatalogPage.java
      - atf-shop/src/main/java/com/atf/shop/pages/ProductPage.java
      - atf-shop/src/main/java/com/atf/shop/validation/ShopEvidence.java
```

</details>

## Admiterea dovezilor pentru fluxul Shop

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: SHOP-QUALIFICATION-CATALOG-EN
    status: VERIFIED
    evidenceSha256: 61b2efd05a68faaa47302fb0935d8f3d2beb9c4200906f06ab8ce1de14379916
    base: 7fd9e29d42c39222f0504e4f6f1dea2f7f138267
    expires: 2027-01-03
    reason: Admit the new verified Shop cohort while preserving the original evidence and its checks.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
  - id: SHOP-QUALIFICATION-CATALOG-RO
    status: VERIFIED
    evidenceSha256: f98ff5e0893fd7b896e1b368eb429023e01f01dde2d6c7fee5ec98205fde35a4
    base: 63cc4a0cbbb2647680a6335163905c0302e5bb6c
    expires: 2027-01-03
    reason: Admite lotul Shop verificat si pastreaza dovezile si controalele lotului original.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
```

</details>

## REPORT-ARTIFACT-PATH-RO

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: REPORT-ARTIFACT-PATH-EN
    status: VERIFIED
    evidenceSha256: 946962ad9edad8b0f586f8d8f89ef9087027bb7e8e28d77aa288b0c0f48fada2
    base: c2ecfcb56c7630868d307c2f96cb28e959d24b96
    expires: 2027-01-03
    reason: Move the actual report output below the project artifacts root and verify the configured path.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .gitignore
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
  - id: REPORT-ARTIFACT-PATH-RO
    status: VERIFIED
    evidenceSha256: 2139a1364a3b38d35156d2e52cb84d7e26541f4ffb60e8f1dedd561f0bf3bdb7
    base: 6549d1be3538b8181ff2244942000db2ef46388e
    expires: 2027-01-03
    reason: Fixeaza iesirea rapoartelor sub directorul artifacts si verifica destinatia configurata.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .gitignore
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
```

</details>

## Revizia analizei statice

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-CODE-QUALITY-EN
    status: VERIFIED
    evidenceSha256: 1d19ecc019e12f13f8d5582ab501c231845e69491aa5dbc9bcadb3256cfa2af8
    base: 390e227c412f9826e92f5cfbc8c6265e92696394
    expires: 2027-01-05
    reason: Adopt the J0 quality profile, enroll native analyzer output and separate review data checks from citation verification.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .github/workflows/code-quality.yml
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/review/QualityReview.java
      - config/quality/checkstyle.xml
      - config/quality/pmd.xml
      - pom.xml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
  - id: J8-CODE-QUALITY-RO
    status: VERIFIED
    evidenceSha256: 46913d18e4f4d774f730fc7b6ea63334de6017bca2cf0c7c9bf17f3b63593fdf
    base: f99710214b592c4bc78d6594b020786bcfdf68ae
    expires: 2027-01-05
    reason: Adopta profilul de calitate J0, verifica rapoartele native si separa validarea datelor de verificarea citarilor.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .github/workflows/code-quality.yml
      - atf-governance/contracts/test-change-paths.txt
      - atf-governance/src/main/java/com/atf/governance/review/QualityReview.java
      - config/quality/checkstyle.xml
      - config/quality/pmd.xml
      - pom.xml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
```

</details>

## Revizia catalogului de rapoarte

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-REPORT-CATALOG-EN
    status: VERIFIED
    evidenceSha256: 9c94dc6cb98deb5ec04b9b92533ba1341157e6fb7d41301fc6853ae5a2f7bc8a
    base: ea46fe7aea3894c377e47a24f02e3817796af27f
    expires: 2027-01-05
    reason: Govern generated quality runs, bind the Reporting adoption receipt and read the complete library inventory for execution source verification.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
  - id: J8-REPORT-CATALOG-RO
    status: VERIFIED
    evidenceSha256: fc6c483a297584ccd783ab47309da997c4d8971c74ab9a9a333f21302ecfa981
    base: b6cf0b390846f958e6a8fd065344c4660726b405
    expires: 2027-01-05
    reason: Guverneaza rularile de calitate si dovada Reporting, cu inventarul complet al bibliotecilor pentru verificarea sursei executiei.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/EvidenceFiles.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
```

</details>

## Revizia dovezilor de rețea

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-NETWORK-INSPECTOR-EN
    status: VERIFIED
    evidenceSha256: db21b93f6dc7c43a8583b21312fceda41f5f89705f16f48337422e5035b8dd96
    base: cd1ee193882dd377a817eda4f4d197fe7fe102ba
    expires: 2027-01-05
    reason: Protect the report component probes for causal request indexing, absent traffic and API observations on a failed checkpoint.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
  - id: J8-NETWORK-INSPECTOR-RO
    status: VERIFIED
    evidenceSha256: a5abfce54f198ab9dc8a86fa3be1f1b2ce229b2743b4787da31ad6385cd5cadd
    base: e580b08b90e89638f5c8b3b9cb149ee68e147ee8
    expires: 2027-01-05
    reason: Protejeaza probele de componenta pentru indexul cererilor, absenta traficului si observatiile API dintr-un checkpoint esuat.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
```

</details>

## REPORT-EVIDENCE-RO

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: REPORT-EVIDENCE-EN
    status: VERIFIED
    evidenceSha256: fb70861b1acb334ed818bf37ae94b79d0c2fc5eaec27005642e2494b3b113fee
    base: 0a72cd4ecf2768e2f5b42113cf9fe89cd6d02926
    expires: 2027-01-05
    reason: Bind the two report routes to their original Extent, audit, Surefire selection and captured source.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .gitattributes
      - .github/workflows/code-quality.yml
      - .gitignore
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/main/java/com/atf/governance/TechnologyRules.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
      - pom.xml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
  - id: REPORT-EVIDENCE-RO
    status: VERIFIED
    evidenceSha256: 2677a726325d64c8ebb89861cfb77cad5076bcfb36b67c747f69fa035f0e1775
    base: 9aa866c51b356328d92b5db5a1679daf7583519c
    expires: 2027-01-05
    reason: Leaga cele doua rute de raportare de originalele Extent, audit, selectia Surefire si sursa capturata.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .github/workflows/code-quality.yml
      - .gitignore
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/main/java/com/atf/governance/TechnologyRules.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-reporting/src/test/java/com/atf/reporting/BrowserApiReportTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
      - pom.xml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
```

</details>

## REPORT-COMPARISON-RO

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: REPORT-COMPARISON-EN
    status: VERIFIED
    evidenceSha256: 9d7f139c4ee8b9598067b85c08c1dd9a1c00247608aae11314d6b2f29fa60384
    base: c7eea04ece659d095deee41be6d626584eb16336
    expires: 2027-01-05
    reason: Compare the same executed Shop flow across the reporting refactor and retain the original audit, native result and Extent from each source.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .gitattributes
      - .github/workflows/code-quality.yml
      - .gitignore
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
      - atf-governance/src/main/java/com/atf/governance/evidence/PublishedShopCapture.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/main/java/com/atf/governance/TechnologyRules.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
  - id: REPORT-COMPARISON-RO
    status: VERIFIED
    evidenceSha256: 7cd3ee6f5163434d1af1e12834788b5e29edcd33c6b7688adc0a5736015b90fa
    base: db504e716140ca7f7d00906df8daf8abf2e559f8
    expires: 2027-01-05
    reason: Compara acelasi flux Shop inainte si dupa refactorizare si pastreaza auditul, rezultatul nativ si raportul Extent ale fiecarei surse.
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .gitattributes
      - .github/workflows/code-quality.yml
      - .gitignore
      - atf-core/src/test/java/com/atf/core/ConfigurationTest.java
      - atf-governance/src/main/java/com/atf/governance/evidence/PublishedShopCapture.java
      - atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/main/java/com/atf/governance/TechnologyRules.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java
      - config/atf.properties
      - config/atf.yaml
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
```

</details>

## BROWSER-MAINTENANCE-RO

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: BROWSER-MAINTENANCE-EN
    status: VERIFIED
    evidenceSha256: d5afdd3b6d5833b564368462a9212a2ef0ae2e9608f1bf9357f96a3358c693cc
    base: 2c767787d6e6767b2c1a55fac00f712aad6b1a02
    expires: 2027-01-05
    reason: Verify transactional browser capture and JUnit teardown, and move the native analyzer reader from scripts to its declared Maven owner.
    allowDelete: true
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .github/workflows/code-quality.yml
      - atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java
      - atf-governance/src/main/java/com/atf/governance/quality/CodeQualityEvidence.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
      - atf-playwright/src/test/java/com/atf/playwright/NavigationTrafficTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
  - id: BROWSER-MAINTENANCE-RO
    status: VERIFIED
    evidenceSha256: fe4e7f546f0fd2cf93f46709c08c8ab14d4f1cf74038ea82b389609950548cce
    base: 0be30cf46e15519e456357ae68ca88be2386ba1a
    expires: 2027-01-05
    reason: Verifica initializarea capturii si teardown-ul JUnit, si muta cititorul rezultatelor de analiza din scripts in modulul Maven responsabil.
    allowDelete: true
    proof: 'mvn -o -pl atf-governance -Dtest=ProtectedTestChangesIT test'
    paths:
      - .github/workflows/code-quality.yml
      - atf-api/src/test/java/com/atf/api/PassiveTrafficTest.java
      - atf-governance/src/main/java/com/atf/governance/quality/CodeQualityEvidence.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
      - atf-playwright/src/test/java/com/atf/playwright/NavigationTrafficTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumTrafficTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
      - scripts/CodeQualityEvidence.java
      - scripts/Run-CodeQuality.ps1
```

</details>

## Revizia parității Shop

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-SHOP-PARITY-EN
    status: VERIFIED
    evidenceSha256: 7d988792e55330d18e8a463958bf52f4988baa82c761cab2e4c5a2d58a1c3c31
    base: 4dd9040160de75e27a8e568141ee6dc4faaaa2c8
    expires: 2027-01-08
    reason: Apply the approved Shop contract repair and run the existing native gate for its exact protected paths.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/contracts/shop/shop-acceptance.json
      - atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
  - id: J8-SHOP-PARITY-RO
    status: VERIFIED
    evidenceSha256: 5dc24ab50595457cb1b775c950727fb0a1589c60d55881a2d8beeb48b0e91bb1
    base: a9ae8e566f0da57965f9d6a360c2f04da1737f54
    expires: 2027-01-08
    reason: Aplică remedierea aprobată a contractului Shop și verifică prin poarta nativă căile protejate declarate.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/contracts/shop/shop-acceptance.json
      - atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
```

</details>

## Revizia componentelor Shop

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-SHOP-COMPONENTS-EN
    status: VERIFIED
    evidenceSha256: 6348f335dc571cf818b8dbdf3c09e9542eab0faec6d48a84131b6a81c012999f
    base: 373358c44ef58dde4bfeeb00e1b1bbdc375082d4
    expires: 2027-01-08
    reason: Apply the requested Shop change and verify its exact protected paths with the native selection.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java
      - atf-shop/src/main/java/com/atf/shop/pages/ProductPage.java
      - atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
  - id: J8-SHOP-COMPONENTS-RO
    status: VERIFIED
    evidenceSha256: 2807ba00430611c6fb9085ec51c2417f6649114bc5f48e9f69ba9b53abcc5e2b
    base: f1f66c451228b5ba5ac205b3f9bbc531a4d5365f
    expires: 2027-01-08
    reason: Aplică schimbarea Shop cerută și verifică exact căile protejate în selecția nativă.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java
      - atf-shop/src/main/java/com/atf/shop/pages/ProductPage.java
      - atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
```

</details>

## Revizia API-ului local Shop

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-SHOP-LOCAL-API-EN
    status: VERIFIED
    evidenceSha256: 0e374e171e9c57fc1a7b88f0b8887b1aaefd025413a15bf51158725829e5af9f
    base: 117f7a4544883c5f75d1ee00c7d269e6ea5112b4
    expires: 2027-01-08
    reason: Apply the requested Shop change and verify its exact protected paths with the native selection.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
  - id: J8-SHOP-LOCAL-API-RO
    status: VERIFIED
    evidenceSha256: 933399918f0ba0416b830075da9f08d74e97b1d2a11e6f4109b0395cad1b1521
    base: e9a4edcab4f8b86b73a11abe5ff6967a93d684ad
    expires: 2027-01-08
    reason: Aplică schimbarea Shop cerută și verifică exact căile protejate în selecția nativă.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
```

</details>

## Revizia fazelor de eliberare a browserului

<details>
<summary><strong>Dovadă nativă · selecții și căi</strong></summary>

```yaml
testChanges:
  - id: J8-RELEASE-PHASES-EN
    status: VERIFIED
    evidenceSha256: 2016d3c610bd5deee5f97916af34bfc9b4c4809d52a1599d27ec1ee38fb63cb1
    base: 213b6eb125e93345865198e9fbcf9ef8299b8ab1
    expires: 2027-01-08
    reason: Verify release phase measurements and forced Playwright shutdown with component probes.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
      - atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java
      - atf-junit/src/test/java/com/atf/junit/LifecycleFixtures.java
      - atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java
      - atf-playwright/src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java
      - atf-playwright/src/test/resources/playwright/forced-close.cjs
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java
  - id: J8-RELEASE-PHASES-RO
    status: VERIFIED
    evidenceSha256: 3a9fb70c3d04b2b22247e7141c70805463bcf21da4db8c1b36169d68a7351632
    base: 6f9fad95fe4e6328e1a731ec341abdf508327202
    expires: 2027-01-08
    reason: Verifică măsurarea fazelor de eliberare și oprirea forțată Playwright cu probe de componentă.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/review/SelectionEvidenceRulesTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
      - atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java
      - atf-junit/src/test/java/com/atf/junit/LifecycleFixtures.java
      - atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java
      - atf-playwright/src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java
      - atf-playwright/src/test/resources/playwright/forced-close.cjs
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java
```

</details>

<a id="execution-owner-and-lifecycle-review"></a>

## Responsabilii execuției și revizia ciclului de viață

Revizia F-095 înregistrată leagă intrările execuției de responsabilii aplicației și verifică schema publicată. Recipisele aparțin reviziei care le-a produs.

<details>
<summary><strong>Control verificat pentru execuție și ciclu de viață</strong></summary>

```yaml
testChanges:
  - id: F-095-J8-QUALITY
    status: VERIFIED
    evidenceSha256: 15b7079d60da2e6e32fd320247c135ed4e8b51c909bdc67c68b358a0c5c4ed84
    base: 7d3fe0e48dc7bea963bac087e7770e029afc1671
    expires: 2027-01-03
    reason: Bind execution pins to declared application owners and keep lifecycle documentation aligned with native admission.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=ProtectedTestChangesIT,ApplicationAlignmentTest,TestingDocumentationRulesTest,SelectionEvidenceRulesTest,EvidenceAdmissionTest,SourceInputReviewTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
```

```yaml
testChanges:
  - id: F-095-J8-REVIEW-FIXTURE
    status: VERIFIED
    evidenceSha256: a78c37bbc0aeb71c75a52a40903985bf4cb0019a45143d80ae43014ef1d3a091
    base: 1107ea578a26e88df59d1aeaed5033cfa455d86f
    expires: 2027-01-04
    reason: Give the replacement-policy test its declared execution owners so it exercises receipt binding.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.ReviewContractTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/review/ReviewContractTest.java
  - id: J8-EDITION-SEMANTICS-EN
    status: VERIFIED
    evidenceSha256: 69e1f6a5b9c4a86beedbf56b151face0d164ab81b2ea76d967ae112dd620e036
    base: cffe8de5a920bc0913cda64ba06f75f3df34a7dc
    expires: 2027-01-04
    reason: Verify bilingual Results admission and explain the Windows lock at the canonical Selenium test.
    proof: 'mvn -B -ntp -pl atf-selenium,atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.selenium.SeleniumProfileTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java
  - id: J8-04-SHOP-ORIGIN-EN
    status: VERIFIED
    evidenceSha256: 8d4863f560054b7866fa78ecdb4b35c716d17c743f378c1569ac0a04c5cef314
    base: e5cc7a73706f3d67e128f654cce89d8ba7e1b463
    expires: 2027-01-19
    reason: Bind the observed Reporting JAR and preserve the caller-requested Shop execution identity.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
  - id: J8-04-SHOP-ORIGIN-RO
    status: VERIFIED
    evidenceSha256: 21cb4dcfeda4b6a309697394ad84ed00ca7dc10004d0e89a3e2d72a0927d169a
    base: 05b42882d6c6d2ea62936f0abb02e6684c5037e1
    expires: 2027-01-19
    reason: Bind the observed Reporting JAR and preserve the caller-requested Shop execution identity.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/main/java/com/atf/junit/UiTestExtension.java
  - id: J8-SHOP-ROUTE-EN
    status: VERIFIED
    evidenceSha256: 6c1f50a6780b78049db51369ddde35886ca3a9b044e43d3d8a4ae33348b692b6
    base: af71b1fcef5f19b1a9ccbaae880c131657ec17ae
    expires: 2027-01-19
    reason: Exercise equivalent questions about the requested Shop execution in both languages.
    proof: 'mvn -B -ntp -pl atf-rag,atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.rag.SourceRetrievalTest test'
    paths:
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
  - id: J8-SHOP-ROUTE-RO
    status: VERIFIED
    evidenceSha256: 83eaf0519c4cb4ca5db598653f837b85f738290613e7594f582806e6e77f73aa
    base: 7d9aad0a73969c51b8081a9793faab234ddfde67
    expires: 2027-01-19
    reason: Exercise equivalent questions about the requested Shop execution in both languages.
    proof: 'mvn -B -ntp -pl atf-rag,atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.rag.SourceRetrievalTest test'
    paths:
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
```

</details>

<a id="paired-edition-review"></a>

## Revizia edițiilor pereche

<details>
<summary><strong>Controale verificate pentru edițiile pereche</strong></summary>

```yaml
testChanges:
  - id: EDITION-PARITY-EN
    status: VERIFIED
    evidenceSha256: f43a2dd005e0ce5076a4ddf96a3deeff20d5bab043d4c8547813957d5b56344e
    base: 17093f525a06ea433d34d77ad288da470cfecc09
    expires: 2027-01-19
    reason: Reconcile edition sources and preserve the declared policy and native coverage.
    proof: 'mvn -B -ntp -pl atf-selenium,atf-shop,atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.OwnershipRulesTest,com.atf.governance.SharedGovernanceAdoptionTest,com.atf.governance.TechnologyRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.publication.ArtifactReleaseTest,com.atf.governance.review.ReviewContractTest,com.atf.governance.review.SelectionEvidenceRulesTest,com.atf.governance.review.SourceInputReviewTest,com.atf.selenium.SeleniumProfileTest,com.atf.shop.flow.CheckoutStageTest test'
    paths:
      - .github/workflows/code-quality.yml
      - atf-governance/src/main/java/com/atf/governance/changes/TestChangeReceipt.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/TechnologyRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/GovernedIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
  - id: EDITION-PARITY-RO
    status: VERIFIED
    evidenceSha256: 8e3b28c439e97fe7060839fdc22fca2509fc48dd6301907f7ee375bec83828b2
    base: c206622e207167acdd3bcf77dce8907cac15309b
    expires: 2027-01-19
    reason: Reconcile edition sources and preserve the declared policy and native coverage.
    proof: 'mvn -B -ntp -pl atf-selenium,atf-shop,atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.ProjectGovernanceTest,com.atf.governance.OwnershipRulesTest,com.atf.governance.SharedGovernanceAdoptionTest,com.atf.governance.TechnologyRulesTest,com.atf.governance.documentation.TestingDocumentationRulesTest,com.atf.governance.publication.ArtifactReleaseTest,com.atf.governance.review.ReviewContractTest,com.atf.governance.review.SelectionEvidenceRulesTest,com.atf.governance.review.SourceInputReviewTest,com.atf.selenium.SeleniumProfileTest,com.atf.shop.flow.CheckoutStageTest test'
    paths:
      - .gitattributes
      - .github/workflows/code-quality.yml
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/changes/TestChangeReceipt.java
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/review/BundleReview.java
      - atf-governance/src/main/java/com/atf/governance/review/ExecutionInputs.java
      - atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/TechnologyRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/GovernedIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewContractTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java
      - atf-shop/src/main/java/com/atf/shop/flow/CheckoutStage.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
      - lib/library-provenance.json
```

</details>

## Execuția cerută la reluare

Revizia leagă de checkpoint ID-ul execuției furnizat de apelant și califică refuzul nativ al altei rulări.

<details>
<summary><strong>Execuția cerută la reluare</strong></summary>

```yaml
testChanges:
  - id: F-096-REPLAY-EXECUTION-EN
    status: VERIFIED
    evidenceSha256: f4bff3ee2c7c1fde60994169cebe61e8a35c96a0cebd0ee6b90be12288010b37
    base: 9764964c1880a0dc1a476e3657203741880410d8
    expires: 2027-01-09
    reason: Bind the caller-supplied execution ID to the replay checkpoint and retain native refusal of another Shop execution.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/pilot.test.mjs
  - id: F-096-REPLAY-EXECUTION-RO
    status: VERIFIED
    evidenceSha256: 61687b8f2a93bdacf61163c1b6af820ac12f3455f3f6070dd42538543d9f72f4
    base: 2c0f6959511b45ef9b8869efe3ff770b30db0490
    expires: 2027-01-09
    reason: Leagă ID-ul execuției furnizat de apelant de checkpoint și păstrează refuzul nativ al altei execuții Shop.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/pilot.test.mjs
```

</details>

## Intrările interfeței de revizie și execuția cerută

Interfața nativă acceptă întrebări UTF-8 și verifică execuția cerută în raportul capturat.

<details>
<summary><strong>Intrările interfeței de revizie și execuția cerută</strong></summary>

```yaml
testChanges:
  - id: F-097-CLI-CONTRACT-EN
    status: VERIFIED
    evidenceSha256: 398a30455d91087d0b6060b07175a1dac51d29a62cdebb55fc2d8c8b3702cabf
    base: 8a043d0a8f7c1b9d0f36f0e0c232a9a5f666596c
    expires: 2027-01-09
    reason: Preserve UTF-8 question input and bind native capture admission to the requested execution.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.ReviewCliTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
  - id: F-097-CLI-CONTRACT-RO
    status: VERIFIED
    evidenceSha256: 270bba80642e3e122751726a8aca2f8c69072e1c0da70660b9e300cce52c491b
    base: 445105ddd9a1b85da23af42c4c098b030cd1abad
    expires: 2027-01-09
    reason: Păstrează întrebările UTF-8 și leagă admiterea capturii native de execuția cerută.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.ReviewCliTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/GovernanceReview.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
```

</details>

## Verdictul nativ pentru execuție

Revizia distinge execuția refuzată de lipsa verdictului și verifică păstrarea recipisei originale.

<details>
<summary><strong>Verdictul nativ pentru execuție</strong></summary>

```yaml
testChanges:
  - id: F-098-NATIVE-VERDICT-EN
    status: VERIFIED
    evidenceSha256: 2332f7cd216c9e95285a9acf5a8b040063d4b16d74206e4746b7d728225e3889
    base: c1fcaf3b172fce94474b81070348f4277a910fd4
    expires: 2027-01-19
    reason: Distinguish a refused execution from a missing native verdict and preserve the original receipt.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.ReviewCliTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/pilot.test.mjs
  - id: F-098-NATIVE-VERDICT-RO
    status: VERIFIED
    evidenceSha256: 0843df44dbee499689aa37760a1502cf4dcde1af43930b4977fedbd0882a6b75
    base: c46674f273d0bf5197a726c14c6b07c44151831c
    expires: 2027-01-19
    reason: Distinge execuția refuzată de lipsa verdictului nativ și păstrează recipisa originală.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.ReviewCliTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/review/receipts/ReportRunReview.java
      - atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java
      - atf-rag/pilot/native-review.mjs
      - atf-rag/pilot/pilot.test.mjs
```

</details>

## Reluare după lipsa verdictului nativ

Tabelul de admitere leagă ieșirea JVM fără verdict de reluarea checkpointului original.

<details>
<summary><strong>Reluare după lipsa verdictului nativ</strong></summary>

```yaml
testChanges:
  - id: F-099-NATIVE-RETRY-EN
    status: VERIFIED
    evidenceSha256: 191b585d8e21b1764a3f4abb417c021ea7bf3af5e0a1baf57e3d295bb5e896f8
    base: e7eb955058362fa47f719ed92dc0e8c59a1157cd
    expires: 2027-01-19
    reason: Qualify the retry of an unchanged checkpoint after a real JVM exits without a native verdict.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-rag/pilot/pilot.test.mjs
  - id: F-099-NATIVE-RETRY-RO
    status: VERIFIED
    evidenceSha256: 6bba19e9f9dc286e1c1447b9a6ec8fe5dc5cd8ab7431ea387b53ac803ffb9c03
    base: 3aeec67e9a718efa6c0c3b6e7ef7fad1bb738039
    expires: 2027-01-19
    reason: Califică reluarea aceluiași checkpoint după ce un JVM real se închide fără verdict nativ.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.review.EvidenceAdmissionTest test'
    paths:
      - atf-rag/pilot/pilot.test.mjs
```

</details>

<a id="catalog-identity-review"></a>

## Verificarea identității în catalog

[Testul de componentă](../../atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java#L19) consemnează nepotrivirea rutelor când numele produselor coincid.

<details>
<summary><strong>Test de componentă pentru identitatea produsului</strong></summary>

```yaml
testChanges:
  - id: F-100-CATALOG-IDENTITY-EN
    status: VERIFIED
    evidenceSha256: 197e23373344bc6d473c1de06207c38988a1eadd2df3d7de34d5c006a52d5792
    base: 75c9aef9fc3c2a52521e9f37a1d32186d46ae8d5
    expires: 2027-01-03
    reason: Prove that catalog navigation rejects a different product ID even when the displayed name matches.
    proof: 'mvn -B -ntp -pl atf-governance,atf-shop -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.shop.pages.CatalogNavigationTest test'
    paths:
      - atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java
  - id: F-100-CATALOG-IDENTITY-RO
    status: VERIFIED
    evidenceSha256: 15ce6d72575677625be5f8706ea3eb5325a76116edc438eff33867f12e956126
    base: 34d7b7318c9ec8084a5c3965afbbe24a9ae64a15
    expires: 2027-01-03
    reason: Prove that catalog navigation rejects a different product ID even when the displayed name matches.
    proof: 'mvn -B -ntp -pl atf-governance,atf-shop -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.shop.pages.CatalogNavigationTest test'
    paths:
      - atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java
```

</details>

<a id="junit-readability-review"></a>

## Lizibilitatea testelor Jupiter

Probele păstrează verdictul Jupiter, proprietatea browserului și dovezile de eliberare. Controlul de sursă verifică expresiile ternare imbricate.

<details>
<summary><strong>Lizibilitatea testelor Jupiter</strong></summary>

```yaml
testChanges:
  - id: F-101-JUNIT-READABILITY-EN
    status: VERIFIED
    evidenceSha256: da93d24e277f1f9e5ba0446048d2591459a8099472097550758d58e52148cfda
    base: 6152d87771eaf1860e3808da4c8dc4642c885cdf
    expires: 2027-01-06
    reason: Preserve the Jupiter controls and reject nested conditional expressions in Java test sources.
    proof: 'mvn -B -ntp -pl atf-governance,atf-junit -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.junit.JUnitAdapterTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java
  - id: F-101-JUNIT-READABILITY-RO
    status: VERIFIED
    evidenceSha256: 74e2af490eeca5fd6baec442b0d24a7a7d2717c28f527047e653e5c1a3e35b88
    base: 4949b6483551aa9ee2f096346ea13a552852b664
    expires: 2027-01-06
    reason: Păstrează controalele Jupiter și refuză expresiile ternare imbricate în sursele Java de test.
    proof: 'mvn -B -ntp -pl atf-governance,atf-junit -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.EvidenceAdmissionTest,com.atf.junit.JUnitAdapterTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java
      - atf-junit/src/test/java/com/atf/junit/JUnitAdapterTest.java
```

</details>

<a id="strategy-guide-route-review"></a>

## Legătura dintre Strategie și Ghid

Proba refuză o legătură lipsă sau ascunsă și admite ruta vizibilă după restaurare.

<details>
<summary><strong>Legătura dintre Strategie și Ghid</strong></summary>

```yaml
testChanges:
  - id: F-102-STRATEGY-GUIDE-EN
    status: VERIFIED
    evidenceSha256: 49ac34f86b21a0b1011335318ae9c9a415368dcb9c46c3585a2aa20745cb35ea
    base: 5da82432a157eda2d19cf3feec805f6d24d1ae65
    expires: 2027-01-07
    reason: Require the visible link from Strategy to Guide and verify refusal when it is missing.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: F-102-STRATEGY-GUIDE-RO
    status: VERIFIED
    evidenceSha256: 8d1dcf825494d8567c3f3eedb9b784e541162088bac07bce841f606a99dd88fe
    base: 604a113fc5543f636b8494fb25f7813e96ef0b77
    expires: 2027-01-07
    reason: Cere legătura vizibilă din Strategie către Ghid și verifică refuzul când lipsește.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>

<a id="testing-strategy-consolidation"></a>

## Strategie unică de testare

Verificarea admite inventarul cu legătură vizibilă la criterii și refuză un ghid concurent.

<details>
<summary><strong>Strategie unică de testare</strong></summary>

```yaml
testChanges:
  - id: F-103-TESTING-STRATEGY-EN
    status: VERIFIED
    evidenceSha256: 57d57c9033016b8a78d6a600ef432cb4e68adb5dc49c98eb67842f50d2b4ad7f
    base: 669aea73d65d083df49a11b7cce8b3c9b03c0366
    expires: 2027-01-07
    reason: Keep test levels and the UI proof matrix in Strategy and verify the direct route from the inventory.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: F-103-TESTING-STRATEGY-RO
    status: VERIFIED
    evidenceSha256: eb7e4e4731556721bd85bf74f62c4ce0310da0fa17993bed0712712f496171f3
    base: f3bc1f217aec2a3b8d4df59de4686961dd11f623
    expires: 2027-01-07
    reason: Concentrează nivelurile și matricea UI în Strategie și verifică traseul direct din inventar.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>

<a id="deka-pair-promotion"></a>

## Calificarea perechii pentru schimbările locale

<details>
<summary><strong>Rulările originale de calificare</strong></summary>

[Dovada originală a ediției engleze](https://github.com/crististefanita/atf_j8/actions/runs/52833542964/attempts/1) · [Dovada originală a ediției românești](https://github.com/crististefanita/atf_j8/actions/runs/52833551062/attempts/1)

```yaml
testChanges:
  - id: DEKA-PAIR-PROMOTION-EN
    status: VERIFIED
    evidenceSha256: c76bc67c0c4d46b39c6745783fd98d98ca67f77708936eaeaeaa56f60953cf5f
    base: 3b9606fa66b5698ceb8ec8eeb5b6a619fa215773
    expires: 2027-01-03
    reason: Qualify the two edition candidates with the reviewed source owners, exact evidence links, bilingual retrieval and the native Windows Chrome release contract.
    proof: 'mvn -B -ntp -pl atf-core,atf-api,atf-reporting,atf-rag,atf-shop-contracts,atf-governance,atf-selenium,atf-shop -Dtest=ConfigurationTest,ApiEvidenceTest,ReportAdapterTest,SourceRetrievalTest,BilingualReadmeRoutesTest,ShopApiRulesTest,OrderExpectationTest,GovernanceRulesTest,ProjectGovernanceTest,DocumentationRulesTest,TestingDocumentationRulesTest,EvidenceAdmissionTest,ReviewCliTest,OwnershipRulesTest,SharedGovernanceAdoptionTest,TechnologyRulesTest,ArtifactReleaseTest,CheckoutStageTest,com.atf.selenium.ProviderTest,SeleniumTrafficTest,SeleniumProfileTest,SeleniumBrowserComponentIT,SeleniumReleaseBrowserComponentIT,ProtectedTestChangesIT -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - .gitattributes
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/JavaDocumentationLinks.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/TechnologyRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/GovernedIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/ReusableIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-rag/src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java
  - id: DEKA-PAIR-PROMOTION-RO
    status: VERIFIED
    evidenceSha256: b4affd1c32276837e9a35bd4219000822a5cefc57c4f4d56b8492945f2028f9b
    base: d31908cd2a6654c9dc52082e7a1cdfdcb27af443
    expires: 2027-01-03
    reason: Qualify the two edition candidates with the reviewed source owners, exact evidence links, bilingual retrieval and the native Windows Chrome release contract.
    proof: 'mvn -B -ntp -pl atf-core,atf-api,atf-reporting,atf-rag,atf-shop-contracts,atf-governance,atf-selenium,atf-shop -Dtest=ConfigurationTest,ApiEvidenceTest,ReportAdapterTest,SourceRetrievalTest,BilingualReadmeRoutesTest,ShopApiRulesTest,OrderExpectationTest,GovernanceRulesTest,ProjectGovernanceTest,DocumentationRulesTest,TestingDocumentationRulesTest,EvidenceAdmissionTest,ReviewCliTest,OwnershipRulesTest,SharedGovernanceAdoptionTest,TechnologyRulesTest,ArtifactReleaseTest,CheckoutStageTest,com.atf.selenium.ProviderTest,SeleniumTrafficTest,SeleniumProfileTest,SeleniumBrowserComponentIT,SeleniumReleaseBrowserComponentIT,ProtectedTestChangesIT -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - .gitattributes
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
      - atf-governance/src/main/java/com/atf/governance/JavaDocumentationLinks.java
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/TechnologyRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/DocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/GovernedIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/ReusableIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-rag/src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java
      - atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumProfileTest.java
      - atf-selenium/src/test/java/com/atf/selenium/SeleniumReleaseBrowserComponentIT.java
```

</details>

<a id="readme-evidence-routes-review"></a>

## Rutele spre dovezi din README-urile reale

<details>
<summary><strong>Rulările originale de calificare</strong></summary>

[Calificarea ediției engleze](https://github.com/crististefanita/atf_j8/actions/runs/53191346573/attempts/1) · [Calificarea ediției române](https://github.com/crististefanita/atf_j8/actions/runs/53191412100/attempts/1)

```yaml
testChanges:
  - id: README-EVIDENCE-ROUTES-EN
    status: VERIFIED
    evidenceSha256: befe4f413d8a46a9d44c08ecb959692715413d3098eb49f9640f1cccec7cf484
    base: b52dad148e466e488037e721c53b67dbed9a984a
    expires: 2027-01-03
    reason: Bind the catalog, receipt and parity queries to the actual owner README and the decisive source interval.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.ReviewCliTest,com.atf.governance.review.ReadmeEvidenceRoutesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/review/ReadmeEvidenceRoutesTest.java
      - atf-governance/src/test/resources/governance/readme-evidence-queries.csv
  - id: README-EVIDENCE-ROUTES-RO
    status: VERIFIED
    evidenceSha256: facaef55a2d50b67e43964b82b8e18ca54a7137138d1766dcf2c0f8d83dc89d4
    base: 35cad41d7c912560180a02fee3e0c1d88e453f48
    expires: 2027-01-03
    reason: Bind the catalog, receipt and parity queries to the actual owner README and the decisive source interval.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.ReviewCliTest,com.atf.governance.review.ReadmeEvidenceRoutesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/review/ReadmeEvidenceRoutesTest.java
      - atf-governance/src/test/resources/governance/readme-evidence-queries.csv
```

</details>
