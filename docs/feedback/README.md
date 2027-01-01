# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil stabilesc când se elimină rândul.

Contractele stabile aparțin [guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-081 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru matrice și verificările de profil. [Domeniul reviziei](Testing_Selection_Review.md) |
| F-082 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru profilul comun al selectorilor RAG. [Domeniul reviziei](Testing_Selection_Review.md#rag-selection-scope) |
| F-083 | P2 | [Guvernanță](../governance/Governance.md) | Mută [strategia curentă](../testing/README.md) în `docs/testing/ATF_TestingStrategy.md` în EN și RO. Păstrează traseele și ancorele README. Controlul JUnit trebuie să accepte ambele ediții și să respingă un ghid lipsă, o ancoră veche sau un nivel fără verificare și dovadă |
| F-091 | P2 | [Guvernanță](../governance/Governance.md) | Verifică recepția în rularea Actions care a produs-o. Redeschide rapoartele originale și refuză arhiva unei alte rulări. [Revizia recipisei](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent cu dovezile originale. Compară `reportCloseMillis` pentru selecția Selenium cu [plafonul de publicare](../testing/Performance.md#qualification-limits). Trimite defectele de randare producătorului |

<a id="shop-order-id-type"></a>
<a id="shop-parity-review"></a>

[Paritatea Shop și dovezile de închidere](Atlas_J8_Parity_Review.md#shop-closure-evidence)

## Domenii active

- [Revizia rutelor din README-urile reale](Readme_Evidence_Routes.md)

- [F-093 Remedierea guvernanței](Governance_Repair.md)
- [F-094 Ciclul de viață Chrome pe Windows](Windows_Chrome_Lifecycle.md)
