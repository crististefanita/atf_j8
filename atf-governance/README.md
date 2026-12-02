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

## Biblioteca comună și politica locală

Wrapper-ele Jupiter păstrează descoperirea nativă. Publicația fixată execută mecanicile comune; [politica consumatorului](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) declară domeniul, responsabilitatea și bugetele.

| Responsabil | Contract |
|---|---|
| Biblioteca comună | Parsare Java/XML/Markdown, ancore, proiecția grafurilor, structură și admitere explicită |
| Adaptoarele locale | Numele pachetelor, graful modulelor, limitele legendelor, limbile și indicii stabili |
| Testele native | Identități existente, controale negative/reparări și calificarea JAR-ului încărcat |
| Aplicația și RAG | Scenarii, autoritate business și proveniența dovezilor păstrate |

Domeniul obligatoriu gol, fișierele lipsă și regulile omise sunt refuzate. [Ghidul bibliotecii](../docs/ATF_Governance_Library.md) descrie granița publicației; [adoptarea](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verifică perechea efectiv încărcată.

## Limita acceptanței

Dovezile browser păstrate rămân istorice. Modificarea POM-ului rădăcină și a catalogului publicațiilor invalidează acceptanța sursei curente: controlul cere explicit `RAG-STALE` pentru `pom.xml`, păstrând octeții originali. Calificarea bibliotecii și auditul EN/RO nu constituie o execuție browser nouă.

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>
