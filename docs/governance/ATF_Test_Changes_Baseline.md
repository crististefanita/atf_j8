# Registrul schimbărilor de teste

## Pe scurt

Schimbările protejate ale testelor cer o bază Git exactă, un responsabil și
dovezi native originale. [Biblioteca de guvernanță](ATF_Governance_Library.md)
furnizează clasificarea Git și verifică registrul și dovezile. Proiectul deține
[căile protejate](../../atf-governance/contracts/test-change-paths.txt) și
[punctul de intrare JUnit](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java).

[Indexul de guvernanță](README.md) leagă aceste controale de reactorul GAT și
Practice Shop. Consultă [politica locală](Governance.md) și
[controalele comune ale producătorului](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

## Ce trebuie revizuit

| Domeniu protejat | Obiectul reviziei |
|---|---|
| Sursele de test din reactor și fișierele POM | Selecția, aserțiunile, acoperirea și datele de test |
| Sursele Shop și contractele | Așteptările de business, gestionarea datelor și sensul punctelor de verificare |
| JUnit, guvernanța și contractele lor | Execuția, politica și trasabilitatea |
| Configurațiile browserului, Shop, Extent, reviziei și compilării | Intrările execuției, dovezile și vizibilitatea |

Responsabilul Shop sau al modulului explică schimbarea și aprobă căile exacte.
Responsabilul guvernanței validează dovada nativă înainte de promovare.
Folosește SHA-ul complet al unui commit strămoș. Git include schimbările comise,
pregătite, nepregătite și fișierele neurmărite. O mutare cere aprobarea ambelor
căi și permisiunea de a șterge fișierul original.

## De la cerere la control verificat

1. Pune controlul `ACTIVE` într-un document dedicat de
   [feedback al responsabilului](../feedback/README.md) și leagă-l de sarcina
   deschisă. Declară un ID unic, baza fixă, expirarea, motivul, selecția nativă și
   căile exacte. Declară ștergerea când este necesară.
2. Rulează testele native selectate într-o copie de lucru izolată. Păstrează
   XML-urile Surefire originale și dovada domeniului în afara copiei. Folosește
   aceleași surse pentru respingere și rularea reușită.
3. Mută controlul în registru ca `VERIFIED`, cu amprenta dovezii. Verifică
   folosind dovada arhivată. Corelează baza, căile schimbate și sursele testate.
   Păstrează înregistrările anterioare cu baza și dovezile originale.

Un control lipsă, expirat sau cu altă bază nu poate autoriza o schimbare
protejată. O ștergere nedeclarată cere aprobare sau restaurare. La o constatare
privind dovezile, repetă verificarea nativă și păstrează rapoartele originale.

## Rularea reviziei

Controlul JUnit se selectează explicit. Rulările obișnuite de componentă și
guvernanță emit propriile verdicte. Pentru modificări ale testelor, furnizează
SHA-ul Git complet sau setează `ATF_TEST_CHANGE_BASE_REF` în CI. O copie fără
istoricul Git necesar bazei nu poate trece revizia selectată.

Înainte de compilare, verifică baza literală și lista exactă a căilor modificate.
Confirmă selecția controlului pentru refuz și selecția declarată pentru acceptare.

<details>
<summary><strong>Rulează controlul JUnit selectat și verificările de guvernanță</strong></summary>

```powershell
$base = '<full ancestor Git SHA>'
$archive = '<absolute path to the external evidence directory>'
$stamp = '<scope stamp printed by the Governance Kit>'
mvn -B -ntp -pl atf-governance -am -DskipTests install

$gate = 'com.atf.governance.ProtectedTestChangesIT'
$tests = @(
    $gate
    'com.atf.governance.DocumentationRulesTest'
    'com.atf.governance.GovernanceRulesTest'
    'com.atf.governance.documentation.TestingDocumentationRulesTest'
)
mvn -B -ntp -pl atf-governance "-Dtest=$($tests -join ',')" "-Datf.governance.testChanges.baseRef=$base" "-Datf.governance.testChanges.evidenceDirectory=$archive" "-Datf.governance.testChanges.runStamp=$stamp" test
```

[Contractul de comenzi al producătorului](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/README.md)
definește pregătirea domeniului și înregistrarea dovezii.

Prima comandă pregătește dependențele locale ale reactorului. Pentru
respingere, omite temporar intrarea `ACTIVE` în copia izolată și setează
`$tests = @($gate)` înainte să rulezi a doua comandă. XML-ul original al
controlului trebuie să indice `TEST-CHANGE-REQUIRED`, calea protejată reală și baza.

Restaurează intrarea și păstrează XML-ul original al fiecărei clase selectate
în rularea reușită. Selecția acoperă regulile modificate ale documentației de
testare și verificările native de guvernanță aferente.

</details>

## Ciclul de viață al controlului

| Stare | Ce păstrează | Următoarea decizie |
|---|---|---|
| `DRAFT` | Baza originală, căile exacte și selecția nativă | Obține dovezile originale de refuz și remediere |
| `ACTIVE` | Aprobarea curentă a responsabilului din feedback | Revizuiește baza fixă și confirmă modificările exacte |
| `VERIFIED` | Dovada calificată și legată de domeniul revizuit | Verifică hash-ul dovezii și rezultatele originale ale runnerului |

Pentru calificarea unui domeniu istoric, restaurează-l într-o copie de lucru izolată și obține aprobarea explicită a responsabilului pentru declarația `ACTIVE`.
O schimbare ulterioară cere propria bază și aprobare.
## Controale verificate

Refuzul și rularea după remediere au fost arhivate pentru fiecare domeniu Git exact.

| Control | Commit Git testat | Dovadă |
|---|---|---|
| F-080-EN-ADMISSION | [4c0909a70349](https://github.com/crististefanita/atf_j8/tree/4c0909a70349572293aaff2449e525b64494fa7f) | `d8ce9b06689b` |
| F-080-RO-ADMISSION | [08e7db56bbce](https://github.com/crististefanita/atf_j8/tree/08e7db56bbce0578b3cba008c685b580c3d58c0e) | `5858a6b4b9e3` |
| F-080-EN-OWNERS | [141ff27688d8](https://github.com/crististefanita/atf_j8/tree/141ff27688d877022e0eb8597d6330f3fc94f65b) | `d2ce37f382fc` |
| F-080-RO-OWNERS | [c5fcf107b529](https://github.com/crististefanita/atf_j8/tree/c5fcf107b5291a272f4d9deb3399e23d159ce9f3) | `171fb88ed3ed` |

Deschide `receipts/<evidenceSha256>/receipt.properties` în arhiva externă de dovezi.
Fișierul identifică `scope.properties` și rapoartele originale `rejected-*.xml` și `passing-*.xml`.
Folosește hash-ul complet din registrul de mai jos. Fiecare commit testat
trimite la sursa folosită pentru ambele rulări.

<details>
<summary><strong>Dovezile Surefire de refuz și remediere</strong></summary>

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

Ambele ediții folosesc acest registru. Fiecare control indică baza exactă și
dovada externă a ediției proprii.

<details>
<summary><strong>Dovezile native calificate ale adoptării inițiale</strong></summary>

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
