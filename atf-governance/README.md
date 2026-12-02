# Guvernanță

Acest modul deține toate ajutoarele de guvernanță la nivelul proiectului, politicile și testele de guvernanță adnotate. Verificarea comportamentului unei componente rămâne lângă componenta respectivă.

```mermaid
flowchart LR
    Source["Cod și documentație"] --> Rules["Reguli de guvernanță cu proprietar"]
    Context["Citări RAG"] --> Rules
    Proof["Dovezi externe de execuție"] --> Rules
    Rules --> Finding["Constatare · proprietar · remediere"]
    Finding --> Decision["Remediere verificată și revizie"]
```

<details>
<summary>Legendă — responsabilitate și limite</summary>

- Toate deciziile de politică și controalele lor negative au același proprietar de guvernanță.
- Regăsirea furnizează date citate; modulele de execuție nu importă guvernanța.
- O verificare structurală trecută nu certifică înțelegerea semantică completă și nu înlocuiește revizia reală în browser.

</details>

<details>
<summary>Referințe — reguli și proces</summary>

[Granițe](src/main/java/com/atf/governance/BoundaryRules.java); [probe de proprietate](src/test/java/com/atf/governance/OwnershipRulesTest.java); [proces de revizie](../docs/RAG.md).

</details>

| Locație | Responsabilitate |
|---|---|
| src/main/java/com/atf/governance | Reguli reutilizabile pentru surse, dependențe și documentație |
| src/main/java/com/atf/governance/review | Admiterea dovezilor, surse fixate, paritate, retenție, randare și CLI-ul de revizie |
| src/main/java/com/atf/governance/evidence | Catalogul de artefacte și proprietatea intrărilor originale |
| src/test/java/com/atf/governance | Teste de guvernanță adnotate, date sintetice și probe negative/de remediere |
| [contracts/shop](contracts/shop/README.md) | Selecția Shop și politicile sale; fără dependență de execuție |

Autoverificarea raportului rămâne în atf-reporting deoarece ReportRun o apelează la finalizarea raportului. Testele pentru validarea sumelor, conturilor și comenzilor Shop rămân în atf-shop deoarece verifică componente ale aplicației.

## Verificare

<details>
<summary>Rulează proprietarul și dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
```

Folosește [Testare](../docs/Testing.md) pentru selecția existentă a aplicației și [Bune practici](../docs/BestPractices.md) pentru redactare.

</details>
