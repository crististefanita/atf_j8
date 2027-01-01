# Regăsirea surselor din README-urile reale

Revizia de guvernanță verifică dacă README-ul proprietar conduce la testul numit sau la secțiunea de paritate. Păstrează refuzul nativ și cele șase rute verificate în fiecare ediție.

<details>
<summary><strong>Selecția nativă pentru rutele README</strong></summary>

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
