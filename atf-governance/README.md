# Guvernanță

Limitele sursei, hash-urile artefactelor fizice și documentația lizibilă sunt verificate prin controale negative independente și indicații de reparare.

```mermaid
flowchart LR
    Source["Intrări proprii"] --> Rules["Reguli de delimitare"]
    Rules --> Finding["Diagnostic + indicație"]
    Finding --> Proof["Reparare verificată"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- Săgețile urmăresc intrările deținute până la o constatare exactă și o reparație verificată independent.
- Controalele negative trebuie să numească regula, sursa și o indicație utilă de remediere.
- Verificările structurale nu certifică fiecare afirmație business, traducere sau diagramă randată.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/governance/BoundaryRules.java); [Verificare](src/test/java/com/atf/governance/ProjectGovernanceTest.java).

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/test/java/com/atf/governance/ProjectGovernanceTest.java) | Respinge deriva surselor, dependențelor și documentelor cu indicații de reparare |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |
| [Bune practici](../docs/BestPractices.md) | Standard de redactare pentru documentație și teste |
| [Structura Java](src/main/java/com/atf/governance/JavaStructureRules.java) și [probe de reparare](src/test/java/com/atf/governance/JavaSeparationRulesTest.java) | Bugete fizice AST și separarea declarațiilor; comentariile și literalii nu pot furniza dovezi false |
| [Controale de tehnologii](src/main/java/com/atf/governance/TechnologyRules.java) | Prezentare vizibilă, tabel colapsat și declarații selectate |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>
