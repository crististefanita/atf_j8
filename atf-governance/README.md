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

## Biblioteca comună și politica locală

Wrapper-ele Jupiter păstrează descoperirea nativă. Publicația fixată execută mecanicile comune; [politica consumatorului](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) declară domeniul, responsabilitatea și bugetele.

| Responsabil | Contract |
|---|---|
| Biblioteca comună | Parsare Java/XML/Markdown, ancore, proiecția grafurilor, structură și admitere explicită |
| Adaptoarele locale | Numele pachetelor, graful modulelor, limitele legendelor, limbile și indicii stabili |
| Testele native | Identități existente, controale negative/reparări și calificarea JAR-ului încărcat |
| Execuția aplicației | Pagini de domeniu, etape și valori independente de business |

Domeniul obligatoriu gol, fișierele lipsă și regulile omise sunt refuzate. [Ghidul bibliotecii](../docs/ATF_Governance_Library.md) descrie granița publicației; [adoptarea](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verifică perechea efectiv încărcată.

## Limita acceptanței

Dovezile de browser păstrate rămân istorice. Acceptarea sursei actuale rămâne BLOCKED până la recalificarea selecției existente a aplicației față de sursele de execuție schimbate. Calificarea bibliotecii, verificările catalogului și auditul EN/RO nu constituie o nouă execuție în browser.

## Verificare

<details>
<summary>Rulează proprietarul și dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
```

Folosește [Testare](../docs/Testing.md) pentru selecția existentă a aplicației și [Bune practici](../docs/BestPractices.md) pentru redactare.

</details>
