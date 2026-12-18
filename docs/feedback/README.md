# Active feedback

Only pending work, ordered P1, P2, P3. The owner and observable closure criterion determine when the row is removed.

Stable contracts belong in [governance](../governance/Governance.md). Use the [test-change register](../governance/ATF_Test_Changes_Baseline.md) for protected test changes.

Route reusable checks through the [library contract](../governance/ATF_Governance_Library.md). The [transfer inventory](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) records producer-qualified replacements.

| ID | Priority | Owner | ToDo and closure criterion |
|---|---|---|---|
| F-078 | P2 | [Governance](../governance/Governance.md) | Qualify all six existing cases on both engines with XML, audit and Extent from the same run. Reject another run’s XML and missing comparisons in a passing report |
| F-081 | P2 | [Governance](../governance/Governance.md) | Retain native refusal and repair evidence for the testing matrix and profile checks. [Review scope](Testing_Selection_Review.md) |
| F-082 | P2 | [Governance](../governance/Governance.md) | Retain the native refusal and repair for the shared RAG selector profile. [Review scope](Testing_Selection_Review.md#rag-selection-scope) |
| F-090 | P2 | [Shop contracts](../../atf-shop-contracts/README.md) | <a id="shop-order-id-type"></a>Order ID type. Text conversion admits a boolean ID. Add an otherwise valid order with `id: true` to the shared fixture. The contract check rejects the boolean and still accepts a valid text ID. [Rule](../../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java#L89) · [Fixture](../../atf-governance/contracts/shop/shop-acceptance.json) |
| F-091 | P2 | [Governance](../governance/Governance.md) | Retain newly qualified J8 receipts in the originating Actions run. Record the source run and keep the original reports under their receipt digest. [Receipt review](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Reporting](../../atf-reporting/README.md) | Match the original Extent reports to their saved execution evidence. Verify that Selenium report closure stays within 60 seconds. Route renderer defects to the library owner |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Add a path-specific diagnostic for malformed UTF-8. A mixed-corpus check must preserve valid citations and reject malformed sources selected explicitly |

<details>
<summary><strong>Closure evidence for test ownership and changes</strong></summary>

- **F-078.** Keep each original case XML, the audit with the HTML digest and the Extent report. Use the same evidence for the refusal and the repair.

</details>

<details>
<summary><strong>Shop contract parity approval</strong></summary>

```yaml
testChanges:
  - id: J8-SHOP-PARITY-EN
    status: ACTIVE
    base: 4dd9040160de75e27a8e568141ee6dc4faaaa2c8
    expires: 2027-01-08
    reason: Apply the approved Shop contract repair and run the existing native gate for its exact protected paths.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/contracts/shop/shop-acceptance.json
      - atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
```

</details>
