# Selecție nativă și admitere timpurie

[Matricea operațiilor UI](../testing/ATF_TestingStrategy.md#ui-operation-proof) include verificarea dovezilor. Un link de componentă lipsă indică rândul și remedierea. [Control verificat](../governance/ATF_Test_Changes_Baseline.md#ui-operation-proof-review).

## Regăsirea surselor

F-077 urmărește linkurile obișnuite din README în inventarul admis. [Controalele componentei RAG](../../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) verifică identitatea sursei și ambele cazuri UTF-8 invalid. [Testele rutelor bilingve](../../atf-rag/src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java) verifică reformulările despre factură.

[Controlul CLI nativ](../../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) verifică citările originale și diagnosticele în JVM-uri distincte.

[Control verificat](../governance/ATF_Test_Changes_Baseline.md#source-retrieval-review).

## Responsabilii execuției și admiterea ciclului de viață

F-095 leagă intrările execuției de responsabilii declarați ai aplicației. [Ghidul rezultatelor](../testing/Results.md#read-one-engine-report) indică schema de ciclu de viață admisă de poarta nativă.

[Controlul verificat](../governance/ATF_Test_Changes_Baseline.md#execution-owner-and-lifecycle-review).

<details>
<summary><strong>Selecție nativă și admitere timpurie</strong></summary>

```yaml
testChanges:
  - id: F-081-EN
    status: ACTIVE
    base: 3a87c359feb4c65e1931d6937b4cd1991e40fb97
    expires: 2027-01-03
    reason: Bind matrix navigation and browser and Shop selectors to the native Maven declarations.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: F-081-RO
    status: ACTIVE
    base: bb535e9e4726f7fcedfe4f9af19b649306f9341f
    expires: 2027-01-03
    reason: Bind matrix navigation and browser and Shop selectors to the native Maven declarations.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>

<a id="rag-selection-scope"></a>

<details>
<summary><strong>Domeniul selecțiilor RAG</strong></summary>

```yaml
testChanges:
  - id: F-082-EN
    status: ACTIVE
    base: 382b9ec1585be5e4ed47ae4508df87d03b1e6c70
    expires: 2027-01-03
    reason: Bind the local RAG selection table to the shared Markdown rule and exact test sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
  - id: F-082-RO
    status: ACTIVE
    base: de7c563326c0e5561ab8c21958ad19c435fdd91c
    expires: 2027-01-03
    reason: Bind the local RAG selection table to the shared Markdown rule and exact test sources.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
```

</details>

<a id="shop-evidence-diagram-scope"></a>

<details>
<summary><strong>Modurile de verificare Shop</strong></summary>

```yaml
testChanges:
  - id: F-084-EN
    status: ACTIVE
    base: 27f38b4768637e2c7514836c050ebc3d63c633d4
    expires: 2027-01-03
    reason: Prevent the Shop strategy diagram from combining independent evidence modes or bypassing the verdict.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
  - id: F-084-RO
    status: ACTIVE
    base: c4c1837f3f208392052012d7c3d284a9b3328289
    expires: 2027-01-03
    reason: Prevent the Shop strategy diagram from combining independent evidence modes or bypassing the verdict.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.documentation.TestingDocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
```

</details>

<details>
<summary><strong>Controlul publicării Governance Kit</strong></summary>
```yaml
testChanges:
  - id: GOVERNANCE-KIT-G19-EN
    status: ACTIVE
    base: e5566374b918cdc7b9474fbfd90fa929023cd4d9
    expires: 2027-01-03
    reason: Select the qualified producer pair and retain the local governance and binary admission.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - pom.xml
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - lib/library-provenance.json
  - id: GOVERNANCE-KIT-G19-RO
    status: ACTIVE
    base: 5448a28f69a77af1fa3245a22b210009c31fe687
    expires: 2027-01-03
    reason: Select the qualified producer pair and retain the local governance and binary admission.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - pom.xml
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - lib/library-provenance.json

```

</details>

<a id="catalog-route-scope"></a>

## Identitatea produsului în catalog

[Testul de componentă al catalogului](../../atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java#L18) verifică ruta aleasă din card față de o pagină de detalii cu același nume și alt ID.

[Control verificat](../governance/ATF_Test_Changes_Baseline.md#catalog-identity-review).
