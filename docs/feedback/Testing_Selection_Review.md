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
