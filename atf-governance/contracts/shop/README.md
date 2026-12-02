# Contractul de revizie Shop

Guvernanța deține identitățile celor șase scenarii existente, modurile lor de dovadă UI/API și corespondența fixată cu referința. Codul de execuție al aplicației rămâne în atf-shop.

| Intrare | Scop |
|---|---|
| [evidence-contract.json](evidence-contract.json) | Selecția nominală, modurile independente de dovadă și paritatea exactă implicită |
| [reference-alignment.json](reference-alignment.json) | Identitatea referinței istorice și intenția de business transferată |
| [Selector](../../../config/review-policy.json) | Selectează politica independent de orice manifest de versiune |

[Parserul](../../src/main/java/com/atf/governance/review/ReviewContract.java) respinge contractele din afara atf-governance/contracts, identitățile duplicate și normalizarea nedeclarată. [Controalele negative](../../src/test/java/com/atf/governance/review/ReviewContractTest.java) verifică fiecare refuz și remedierea lui.

Configurația și sursele executabile își păstrează proprietarul original de execuție. Mutarea politicii nu recalifică o rulare istorică; o nouă revizie trebuie să fixeze separat politica actuală comisă.
