# Revizia Atlas a contractului de dovezi Shop

Revizuit la 9 decembrie 2026 la `21ad72a`.

Atlas a mapat cele șase scenarii și politicile lor, a verificat verdictele din ambele rapoarte Extent originale de la `2395ba2` și a evaluat selecția la 100/100.

Dovada publică a primit 50/100 deoarece verdictele native și auditul comparațiilor sunt păstrate în dosarul execuției.

[Contractul Shop](../../atf-governance/contracts/shop/evidence-contract.json) · [Rapoarte păstrate și manifeste](../../artifacts/README.md#shop-pliers-driver-trace)

| ID | Prioritate | Responsabil | Acceptare |
| --- | --- | --- | --- |
| ATLAS-J8-01 | P2 | Shop și Governance | Leagă cele șase verdicte pe motor, auditul redactat și raportul Extent prin manifest, revizie, identitate, amprenta fixture-ului și hashuri. Verificatorul refuză o metodă lipsă, un rezultat străin și un audit modificat. Pentru originale restricționate, folosește ruta dosarului și indică locul exact sau o dovadă publică redactată. |
| ATLAS-J8-02 | P2 | Contractele Shop | Păstrează un fixture de acceptare neutru lângă contract. Acoperă `1`, `1.0`, `1e0`, `"1"`, `true`, produsul și coșul greșite, ID-ul de comandă gol, factura incorectă și acțiunea de cumpărare lipsă. Reține verdictul Java pe comparație și publică fixture-ul versionat pentru porturi. |
| ATLAS-J8-03 | P3 | Guvernanța documentației | Revizia Java examinată are trei diagnostice anterioare de identitate generică în strategie, revizia selecției și registrul protejat. Aliniază titlurile la regula activă și rulează selecția ProjectGovernanceTest. Păstrează linkurile existente. |

Păstrează identificatorii cohortelor originale. Exercită contraexemplele în teste locale. Pentru publicare, folosește selecțiile native ale celor două motoare.

[Alinierea aplicației](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) · [Comparații de business](../../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java)

## Verificarea remedierii

Fixture-ul checkout consemnează coșul, factura, identitatea comenzii și verificările de catalog. Testul Java tratează ID-ul JSON nul ca lipsă. Selecția de API, comandă și coș a trecut.

[Fixture de acceptare](../../atf-governance/contracts/shop/shop-acceptance.json) · [Test nativ de referință](../../atf-shop-contracts/src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java)

<a id="shop-order-id-type"></a>

<a id="shop-closure-evidence"></a>

## Dovezi de închidere Shop

- **F-078.** Cele șase cazuri au trecut pe fiecare motor. XML-ul nativ a fost legat de propriul raport, iar XML-ul unei alte rulări pe aceeași sursă a fost respins. [Dovezi originale](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)
- **F-090.** Contractul acceptă un ID JSON textual nevid și respinge valori numerice și booleene. [Fixture comun](../../atf-governance/contracts/shop/shop-acceptance.json)
- **F-092.** Proba de componentă separă marcajul ECO vizibil de identitatea produsului. [Probă JUnit](../../atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java)
