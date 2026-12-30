# Promovarea perechii EN și RO

Proprietarul a aprobat toate cele 16 căi protejate din fiecare ediție pe bazele declarate. Califică testele selectate înainte de înregistrarea recipiselor.

```yaml
testChanges:
  - id: DEKA-PAIR-PROMOTION-EN
    status: ACTIVE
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
    status: ACTIVE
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
