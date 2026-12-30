# Atlas review of the Shop evidence contract

Reviewed on December 9, 2026 at `21ad72a`.

Atlas mapped all six scenarios and their evidence policies, checked the pass labels in both original Extent reports from `2395ba2` and scored selection coverage 100/100.

Public evidence scored 50/100 because the native verdicts and the comparison audit are retained in the execution dossier.

[Shop contract](../../atf-governance/contracts/shop/evidence-contract.json) · [Retained reports and run manifests](../../artifacts/README.md#shop-pliers-driver-trace)

| ID | Priority | Owner | Acceptance |
| --- | --- | --- | --- |
| ATLAS-J8-01 | P2 | Shop and Governance | Bind each engine's six native verdicts, sanitized comparison audit and Extent report to one cohort manifest with producer revision, run identity, fixture fingerprint and artifact hashes. A verifier rejects a missing method, a foreign native result and a modified audit. Use the existing dossier route for restricted originals and record the precise retrieval location or a sanitized public proof. |
| ATLAS-J8-02 | P2 | Shop contracts | Add a small, language-neutral acceptance fixture beside the evidence contract. Cover `1`, `1.0`, `1e0`, `"1"`, `true`, wrong product/cart, blank order ID, incorrect invoice and missing purchase action. Capture the Java verdict per named comparison and publish the versioned fixture for the native ports. |
| ATLAS-J8-03 | P3 | Documentation governance | The reviewed Java revision has three pre-existing generic-identity diagnostics in the testing strategy, selection review and protected test-change register. Reconcile the titles with the active rule and confirm that the original ProjectGovernanceTest selection passes. Keep the existing document links stable. |

Keep the original cohort IDs. Exercise counterexamples in local tests. Use the two native engine selections for publication.

[Application alignment](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) · [Business comparisons](../../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java)

## Repair verification

The shared checkout fixture records the cart, invoice, order identity and catalog controls. The Java test rejects a null JSON order ID as missing. Its API, order and cart selection passed.

[Acceptance fixture](../../atf-governance/contracts/shop/shop-acceptance.json) · [Native reference test](../../atf-shop-contracts/src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java)

<a id="shop-order-id-type"></a>

## Shop closure evidence

- **F-078.** The six cases passed on each engine. Verification bound each native XML to its own report and rejected XML from a different run on the same source. [Original evidence](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)
- **F-090.** The contract accepts a nonblank JSON string order ID and rejects numeric and Boolean values. [Shared fixture](../../atf-governance/contracts/shop/shop-acceptance.json)
- **F-092.** The component probe separates the visible ECO badge from the product identity. [JUnit probe](../../atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java)
