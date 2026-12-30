# Domeniul remedierii guvernanței

Controlul acoperă pachetul de documentație, inventarul fișierelor, descoperirea testelor și traseele dovezilor. Cele două fișiere martor au din nou separatoare între metode.

<details>
<summary><strong>Admitere nativă și domeniul reviziei</strong></summary>

```yaml
testChanges:
  - id: F-093-GOVERNANCE-REPAIR
    status: ACTIVE
    base: 7d3fe0e48dc7bea963bac087e7770e029afc1671
    expires: 2027-01-03
    reason: Verify packaged documentation tools, pinned workflow references, native discovery and the retained Shop evidence.
    proof: 'mvn -B -ntp -pl atf-governance,atf-shop -Dtest=ProtectedTestChangesIT,ProjectGovernanceTest,SharedGovernanceAdoptionTest,TechnologyRulesTest,OwnershipRulesTest,ArtifactReleaseTest,TestingDocumentationRulesTest,CheckoutStageTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - .gitattributes
      - .github/workflows/code-quality.yml
      - atf-governance/src/test/java/com/atf/governance/OwnershipRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java
      - atf-governance/src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java
      - atf-governance/src/test/java/com/atf/governance/TechnologyRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/documentation/ReusableIdentityText.java
      - atf-governance/src/test/java/com/atf/governance/documentation/TestingDocumentationRulesTest.java
      - atf-governance/src/test/java/com/atf/governance/publication/ArtifactReleaseTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
```

</details>
