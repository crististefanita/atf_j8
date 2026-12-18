# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil stabilesc când se elimină rândul.

Contractele stabile aparțin [guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-078 | P2 | [Guvernanță](../governance/Governance.md) | Califică pe ambele motoare cele șase cazuri existente cu XML, audit și Extent legate de aceeași rulare. Respinge XML-ul unei alte rulări și comparațiile lipsă dintr-un raport trecut |
| F-081 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru matrice și verificările de profil. [Domeniul reviziei](Testing_Selection_Review.md) |
| F-082 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru profilul comun al selectorilor RAG. [Domeniul reviziei](Testing_Selection_Review.md#rag-selection-scope) |
| F-090 | P2 | [Contracte Shop](../../atf-shop-contracts/README.md) | <a id="shop-order-id-type"></a>Tipul ID-ului comenzii. Conversia la text admite un ID boolean. Completează fixture-ul comun cu o comandă altfel validă, dar cu `id: true`. Proba de contract respinge booleanul și acceptă în continuare ID-ul textual valid. [Regulă](../../atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java#L89) · [Fixture](../../atf-governance/contracts/shop/shop-acceptance.json) |
| F-091 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează noile recipise J8 în rularea Actions de origine. Înregistrează rularea și păstrează rapoartele originale sub amprenta recipisei. [Revizia recipisei](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-078.** Păstrează XML-ul original al fiecărui caz, auditul cu amprenta HTML și raportul Extent. Folosește aceeași probă pentru refuz și remediere.

</details>

<details>
<summary><strong>Aprobarea alinierii contractului Shop</strong></summary>

```yaml
testChanges:
  - id: J8-SHOP-PARITY-RO
    status: ACTIVE
    base: a9ae8e566f0da57965f9d6a360c2f04da1737f54
    expires: 2027-01-08
    reason: Aplică remedierea aprobată a contractului Shop și verifică prin poarta nativă căile protejate declarate.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-governance/contracts/shop/shop-acceptance.json
      - atf-shop-contracts/src/main/java/com/atf/shop/contracts/ShopApiRules.java
      - atf-shop/src/main/java/com/atf/shop/config/ShopSettings.java
```

</details>
