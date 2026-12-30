# Governance repair scope

The control covers the documentation package, file inventory, test discovery and evidence routes. The two test fixtures have their method separators restored.

<details>
<summary><strong>Native admission and review scope</strong></summary>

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
