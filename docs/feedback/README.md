# Active feedback

Only pending work, ordered P1, P2, P3. The owner and observable closure criterion
determine when the row is removed. Stable contracts belong in
[governance](../governance/Governance.md). Use the [test-change register](../governance/ATF_Test_Changes_Baseline.md)
for protected test changes.

Route reusable checks through the [library contract](../governance/ATF_Governance_Library.md). The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) records producer-qualified replacements.

| ID | Priority | Owner | ToDo and closure criterion |
|---|---|---|---|
| F-078 | P2 | [Governance](../governance/Governance.md) | Qualify all six existing cases on both engines with XML, audit and Extent from the same run. Reject another run’s XML and missing comparisons in a passing report |
| F-081 | P2 | [Governance](../governance/Governance.md) | Retain native refusal and repair evidence for the testing matrix and profile checks. [Review scope](Testing_Selection_Review.md) |
| F-082 | P2 | [Governance](../governance/Governance.md) | Retain the native refusal and repair for the shared RAG selector profile. [Review scope](Testing_Selection_Review.md#rag-selection-scope) |
| F-083 | P2 | [RAG](../../atf-rag/README.md) | Retain the protected-change refusal and repair receipts for the pilot test lane. Link the native parity and replay evidence. [Review scope](Testing_Selection_Review.md#langgraph-pilot-scope) |
| F-069 | P3 | [Reporting](../../atf-reporting/README.md) | Match the original Extent reports to their saved execution evidence. Verify that Selenium report closure stays within 60 seconds. Route renderer defects to the library owner |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Add a path-specific diagnostic for malformed UTF-8. A mixed-corpus check must preserve valid citations and reject malformed sources selected explicitly |

<details>
<summary><strong>Closure evidence for test ownership and changes</strong></summary>

- **F-078.** Keep each original case XML, the audit with the HTML digest and the Extent report. Use the same evidence for the refusal and the repair.

</details>

<details>
<summary><strong>UI catalog governance review</strong></summary>

```yaml
testChanges:
  - id: UI-DOC-EN
    status: ACTIVE
    base: 5d109e7bcc859b9e2a7394d294f6cdbfc782d614
    expires: 2027-01-03
    reason: "Check that the UI catalog reflects the public methods on UiActions."
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT,com.atf.governance.DocumentationRulesTest test'
    paths:
      - atf-governance/src/main/java/com/atf/governance/DocumentationRules.java
```

</details>
