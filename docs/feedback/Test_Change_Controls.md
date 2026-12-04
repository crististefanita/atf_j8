# Control activ pentru admiterea dovezilor

[Registrul modificărilor](../governance/ATF_Test_Changes_Baseline.md).

```yaml
testChanges:
  - id: F-080-EN-ADMISSION
    status: ACTIVE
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
    status: ACTIVE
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
```
