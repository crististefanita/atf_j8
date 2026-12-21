# Governance

## At a glance

Choose the guide that owns the policy or verification you need.

Test changes for GAT reactor, Practice Shop, Selenium, Playwright and native evidence stay with this project. The library producer maintains the [shared libraries](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) and [their test controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

- [Governance library — distribution and acceptance](ATF_Governance_Library.md)
- [Java code quality](Code_Quality.md)
- [Constructive governance](Governance.md)

[Parent index](../README.md).

## Protected test changes

Use the [test-change register](ATF_Test_Changes_Baseline.md) to review a protected change.
The [native gate](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java) checks the active owner control against the exact Git scope.

## Project-specific checks

- [ApplicationAlignmentTest](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) — Practice Shop scenario alignment for Selenium and Playwright.
- [EvidenceAdmissionTest](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) — native invocation evidence and browser identity.
- [JavaGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java) applies the published eight-file package budget to the authored production and test packages in each reactor module.
