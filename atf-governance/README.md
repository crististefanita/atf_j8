# Guvernanță

Acest modul deține politica proiectului, adaptoarele subțiri și testele de guvernanță adnotate. Biblioteca comună fixată deține mecanismele reutilizabile. Comportamentul unei componente rămâne lângă componenta verificată.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Cod și documentație"] -->|alimentează| Rules["Reguli proprii"]
    Context["Citări RAG"] -->|fundamentează| Rules
    Proof["Dovezi externe"] -->|confirmă| Rules
    Shared["Mecanisme comune fixate"] -->|susține| Rules
    Rules -->|emit| Finding["Constatare atribuită"]
    Finding -->|ghidează| Decision["Remediere verificată"]
```

<details>
<summary><strong>Legendă — responsabilitate și limite</strong></summary>

- Toate deciziile de politică și controalele lor negative au același proprietar de guvernanță.
- Regăsirea furnizează date citate; modulele de execuție nu importă guvernanța.
- O verificare structurală trecută nu certifică înțelegerea semantică completă și nu înlocuiește revizia reală în browser.

</details>

<details>
<summary><strong>Referințe — reguli și proces</strong></summary>

- [Granițele modulelor](src/main/java/com/atf/governance/BoundaryRules.java)
- [Testele de responsabilitate](src/test/java/com/atf/governance/OwnershipRulesTest.java)
- [Procesul de revizie](../docs/RAG.md)

</details>

| Locație | Responsabilitate |
|---|---|
| src/main/java/com/atf/governance | Profiluri locale, diagnosticări stabile și adaptoare subțiri |
| src/main/java/com/atf/governance/review | Admiterea dovezilor, surse fixate, paritate, retenție, randare și CLI-ul de revizie |
| src/main/java/com/atf/governance/evidence | Catalogul de artefacte și proprietatea intrărilor originale |
| src/test/java/com/atf/governance | Teste de guvernanță adnotate, date sintetice și probe negative/de remediere |
| [contracts/shop](contracts/shop/evidence-contract.json) | Selecția Shop și politicile sale; fără dependență de execuție |

Autoverificarea raportului rămâne în atf-reporting deoarece ReportRun o apelează la finalizarea raportului.

Testele pentru validarea sumelor, conturilor și comenzilor Shop rămân în atf-shop deoarece verifică componente ale aplicației.

## Biblioteca comună și politica locală

[Ghidul bibliotecii](../docs/governance/ATF_Governance_Library.md) explică publicația fixată și testele care dovedesc integrarea. Modulul definește următoarele decizii specifice proiectului.

| Politică | Declarație locală |
|---|---|
| Cod | Dependențe între module, responsabili SDK și limite ale surselor în [politica de consum](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) |
| Documentație | Limbile edițiilor, legendele diagramelor și formatul feedbackului în [profiluri](src/main/java/com/atf/governance/GovernanceProfiles.java) |
| Testare | Legături vizibile către strategie și acoperirea auditului pe ambele motoare în [regulile de testare](src/main/java/com/atf/governance/documentation/TestingDocumentationRules.java) |
| Dovezi | Rădăcinile Java și SPI obligatorii în [profilul responsabililor surselor](src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java) |

Pentru fiecare politică, păstrează proba locală minimă care verifică regula publicată și indică o remediere concretă. Producătorul califică situațiile generice de parsare și validare.

[Inventarul de transfer](src/test/resources/governance/producer-owned-tests.tsv) arată unde rulează aceste cazuri.

Testul de adoptare verifică diagnosticul local pentru un antet de tabel gol. Testul granițelor de sursă verifică fișierul, linia și remedierea pentru lipsa unei linii goale.

Producătorul acoperă sintaxa tabelelor, legendele decorative și spațierea declarațiilor.

`MavenSourceOwnership` admite seturile obligatorii de surse Java și respinge fișierele din afara lor. Proiectul stabilește ordinea modulelor și directoarele excluse.

Controlul local analizează inventarul admis într-un singur lot.

Testul de aliniere Shop citește declarațiile executabile și verifică punctele de intrare contractate, titlurile de business și sursa comună celor două motoare.

Verificarea documentației, auditul edițiilor pereche și validarea dovezii folosesc același inventar Markdown.

Dovezile curente validează responsabilii obligatorii ai surselor, iar verificarea istorică folosește intrările consemnate la captură.

Revizia JUnit separată aplică biblioteca intrărilor protejate Shop, de testare
și compilare. Folosește registrul proiectului și dovezile Surefire originale.
[Registrul schimbărilor și verificarea selectată](../docs/governance/ATF_Test_Changes_Baseline.md)

## Limita acceptanței

Acceptarea sursei actuale cere execuția nouă a selecției existente, dovezi native legate de surse și revizie reală a randării. Lotul final este admis separat de verificările bibliotecii și documentației.

Rapoartele istorice rămân externe și nu înlocuiesc calificarea actuală.

## Verificare

<details>
<summary><strong>Rulează proprietarul și dependențele necesare din reactor</strong></summary>

```powershell
$workspace = Split-Path -Parent (Get-Location).Path
$runId = [DateTime]::UtcNow.ToString('yyyyMMdd-HHmmssfff') + '-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
$native = Join-Path $workspace ('artifacts/test-results/governance/' + $runId)
mvn -B -ntp -pl atf-governance -am "-Datf.governance.reportsDirectory=$native" verify
```

Folosește [Testare](../docs/testing/README.md) pentru selecția existentă a aplicației și [Bune practici](../docs/architecture/BestPractices.md) pentru redactare.

</details>
