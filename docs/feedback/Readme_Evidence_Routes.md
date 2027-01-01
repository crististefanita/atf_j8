# Source retrieval on the live README routes

The governance review checks that each owner README leads to the named test or the parity section. Retain the native refusal and the six passing routes in each edition.

<details>
<summary><strong>Native selection for the README routes</strong></summary>

```yaml
testChanges:
  - id: README-EVIDENCE-ROUTES-EN
    status: ACTIVE
    base: b52dad148e466e488037e721c53b67dbed9a984a
    expires: 2027-01-03
    reason: Bind the catalog, receipt and parity queries to the actual owner README and the decisive source interval.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.ReviewCliTest,com.atf.governance.review.ReadmeEvidenceRoutesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/review/ReadmeEvidenceRoutesTest.java
      - atf-governance/src/test/resources/governance/readme-evidence-queries.csv
  - id: README-EVIDENCE-ROUTES-RO
    status: ACTIVE
    base: 35cad41d7c912560180a02fee3e0c1d88e453f48
    expires: 2027-01-03
    reason: Bind the catalog, receipt and parity queries to the actual owner README and the decisive source interval.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.JavaGovernanceTest,com.atf.governance.review.ReviewCliTest,com.atf.governance.review.ReadmeEvidenceRoutesTest test'
    paths:
      - atf-governance/src/test/java/com/atf/governance/review/ReadmeEvidenceRoutesTest.java
      - atf-governance/src/test/resources/governance/readme-evidence-queries.csv
```

</details>
