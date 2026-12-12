# Selecție nativă și admitere timpurie

[Matricea operațiilor UI](../testing/ATF_TestingGuide.md#ui-operation-proof) include verificarea dovezilor. Un link de componentă lipsă indică rândul și remedierea. [Control verificat](../governance/ATF_Test_Changes_Baseline.md#ui-operation-proof-review).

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
  - id: GOVERNANCE-KIT-G19
    status: ACTIVE
    base: 5448a28f69a77af1fa3245a22b210009c31fe687
    expires: 2027-01-03
    reason: Selectează perechea calificată de producător și păstrează guvernanța locală și admiterea binarelor.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - pom.xml
      - atf-governance/src/main/java/com/atf/governance/ConsumerGovernancePolicy.java
      - lib/library-provenance.json

```

</details>

<details>
<summary><strong>Reusable naming</strong></summary>

```yaml
testChanges:
  - id: REUSABLE-NAMING-EN
    status: ACTIVE
    allowDelete: false
    base: 3c1b036500705c77774177b5b94346891d65c13e
    expires: 2027-01-03
    reason: Confirm generic identities in maintained sources while preserving the original verified controls.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.ProjectGovernanceTest,com.atf.governance.SharedGovernanceAdoptionTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
  - id: REUSABLE-NAMING-RO
    status: ACTIVE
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
