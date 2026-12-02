# Shop review contract

Governance owns the existing six scenario identities, their UI/API evidence modes and the pinned reference mapping. Application runtime code stays in atf-shop.

| Input | Purpose |
|---|---|
| [evidence-contract.json](evidence-contract.json) | Named selection, independent evidence modes and exact-by-default parity |
| [reference-alignment.json](reference-alignment.json) | Historical reference identity and transferred business intent |
| [Selector](../../../config/review-policy.json) | Selects this policy independently of any release manifest |

The [parser](../../src/main/java/com/atf/governance/review/ReviewContract.java) rejects contracts outside atf-governance/contracts, duplicate identities and undeclared normalization. [Negative controls](../../src/test/java/com/atf/governance/review/ReviewContractTest.java) check each refusal and its repair.

Configuration and executable sources retain their original execution owner. Moving policy does not requalify a historical run; a new review must pin the current committed policy separately.
