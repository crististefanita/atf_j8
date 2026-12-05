# Selecție nativă și admitere timpurie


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

<a id="langgraph-pilot-scope"></a>

<details>
<summary><strong>Domeniul pilotului LangGraph</strong></summary>

```yaml
testChanges:
  - id: F-083-EN
    status: ACTIVE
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
    status: ACTIVE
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
