# Native selection and early admission

The [UI operation matrix](../testing/ATF_TestingStrategy.md#ui-operation-proof) owns the proof check. A missing component link identifies its row and repair. [Verified control](../governance/ATF_Test_Changes_Baseline.md#ui-operation-proof-review).

## Source retrieval

F-077 follows ordinary README links within the admitted inventory. The [RAG component controls](../../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) check source identity and both invalid UTF-8 paths. The [bilingual route tests](../../atf-rag/src/test/java/com/atf/rag/BilingualReadmeRoutesTest.java) check invoice paraphrases.

The [native CLI control](../../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) checks the original citations and diagnostics in real JVMs.

[Verified control](../governance/ATF_Test_Changes_Baseline.md#source-retrieval-review).

## Execution owners and lifecycle admission

F-095 binds execution inputs to declared application owners and checks the published lifecycle schema described in the [result guide](../testing/Results.md#read-one-engine-report).

[Verified control](../governance/ATF_Test_Changes_Baseline.md#execution-owner-and-lifecycle-review).

<details>
<summary><strong>Native selection and early admission</strong></summary>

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
<summary><strong>RAG selection scope</strong></summary>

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
<summary><strong>Shop evidence modes</strong></summary>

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
<summary><strong>Governance Kit publication control</strong></summary>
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

## Catalog route identity

The [catalog component test](../../atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java#L18) checks the route chosen at the product card against a detail page with the same name and a different ID.

[Verified control](../governance/ATF_Test_Changes_Baseline.md#catalog-identity-review).
