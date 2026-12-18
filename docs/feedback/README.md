# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil stabilesc când se elimină rândul.

Contractele stabile aparțin [guvernanței](../governance/Governance.md). Folosește [registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) pentru modificările protejate.

Trimite verificările reutilizabile prin [contractul bibliotecii](../governance/ATF_Governance_Library.md). [Inventarul de transfer](../../atf-governance/src/test/resources/governance/producer-owned-tests.tsv) consemnează înlocuirile calificate de producător.

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-081 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru matrice și verificările de profil. [Domeniul reviziei](Testing_Selection_Review.md) |
| F-082 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează refuzul și remedierea native pentru profilul comun al selectorilor RAG. [Domeniul reviziei](Testing_Selection_Review.md#rag-selection-scope) |
| F-091 | P2 | [Guvernanță](../governance/Governance.md) | Păstrează noile recipise J8 în rularea Actions de origine. Înregistrează rularea și păstrează rapoartele originale sub amprenta recipisei. [Revizia recipisei](../governance/ATF_Test_Changes_Baseline.md#ci-receipt-review) |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |

<details>
<summary><strong>Dovezi de închidere pentru responsabilitatea și schimbarea testelor</strong></summary>

- **F-078.** Cele șase cazuri au trecut pe fiecare motor. Verificarea a legat XML-ul fiecărui caz de propriul raport și a respins XML-ul unei alte rulări pe aceeași sursă. [Dovezile originale](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json)

</details>

<a id="shop-order-id-type"></a>

F-090 închis. Contractul acceptă un ID de comandă JSON textual nevid și respinge valori numerice sau booleene. [Fixture-ul comun](../../atf-governance/contracts/shop/shop-acceptance.json)

F-092 închis. Proba de componentă separă eticheta ECO vizibilă de identitatea produsului. [Proba JUnit](../../atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java)

## J8-SHOP-COMPONENTS-RO

```yaml
testChanges:
  - id: J8-SHOP-COMPONENTS-RO
    status: ACTIVE
    base: f1f66c451228b5ba5ac205b3f9bbc531a4d5365f
    expires: 2027-01-08
    reason: Aplică schimbarea Shop cerută și verifică exact căile protejate în selecția nativă.
    proof: 'mvn -B -ntp -pl atf-governance -Dtest=com.atf.governance.ProtectedTestChangesIT test'
    paths:
      - atf-shop/src/main/java/com/atf/shop/flow/CatalogStage.java
      - atf-shop/src/main/java/com/atf/shop/pages/ProductPage.java
      - atf-shop/src/test/java/com/atf/shop/flow/ProductNameTest.java
      - atf-shop/src/test/java/com/atf/shop/flow/ShopStageFixture.java
```
