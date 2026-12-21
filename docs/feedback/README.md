# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil stabilesc când se elimină rândul.

Contractele stabile aparțin [guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-081 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru matrice și verificările de profil. [Domeniul reviziei](Testing_Selection_Review.md) |
| F-082 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru profilul comun al selectorilor RAG. [Domeniul reviziei](Testing_Selection_Review.md#rag-selection-scope) |
| F-091 | P2 | [Guvernanță](../governance/Governance.md) | Verifică recepția în rularea Actions care a produs-o. Redeschide rapoartele originale și refuză arhiva unei alte rulări. [Revizia recipisei](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent cu dovezile originale. Compară `reportCloseMillis` pentru selecția Selenium cu [plafonul de publicare](../testing/Performance.md#qualification-limits). Trimite defectele de randare producătorului |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-078.** Cele șase cazuri au trecut pe fiecare motor. Verificarea a legat XML-ul fiecărui caz de propriul raport și a respins XML-ul unei alte rulări pe aceeași sursă. [Dovezile originale](../../artifacts/README.md#shop-original-run)

</details>

<a id="shop-order-id-type"></a>

F-090 închis. Contractul acceptă un ID de comandă JSON textual nevid și respinge valori numerice sau booleene. [Fixture-ul comun](../../atf-governance/contracts/shop/shop-acceptance.json)

F-092 închis. Proba de componentă separă eticheta ECO vizibilă de identitatea produsului. [Proba JUnit](../../atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java)

## Domeniile schimbărilor

- [F-093 Remedierea guvernanței](Governance_Repair.md)
- [F-094 Ciclul de viață Chrome pe Windows](Windows_Chrome_Lifecycle.md)
