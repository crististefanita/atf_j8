# Guvernanță

Acest modul deține politica proiectului, adaptoarele subțiri și testele de guvernanță adnotate. Biblioteca comună fixată deține mecanismele reutilizabile. Comportamentul unei componente rămâne lângă componenta verificată.

```mermaid
flowchart LR
    Source["Cod și documentație"] --> Rules["Reguli de guvernanță cu proprietar"]
    Context["Citări RAG"] --> Rules
    Proof["Dovezi externe de execuție"] --> Rules
    Shared["Mecanisme comune fixate"] --> Rules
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
| src/main/java/com/atf/governance | Profiluri locale, diagnosticări stabile și adaptoare subțiri |
| src/main/java/com/atf/governance/review | Admiterea dovezilor, surse fixate, paritate, retenție, randare și CLI-ul de revizie |
| src/main/java/com/atf/governance/evidence | Catalogul de artefacte și proprietatea intrărilor originale |
| src/test/java/com/atf/governance | Teste de guvernanță adnotate, date sintetice și probe negative/de remediere |
| [contracts/shop](contracts/shop/README.md) | Selecția Shop și politicile sale; fără dependență de execuție |

Autoverificarea raportului rămâne în atf-reporting deoarece ReportRun o apelează la finalizarea raportului. Testele pentru validarea sumelor, conturilor și comenzilor Shop rămân în atf-shop deoarece verifică componente ale aplicației.

## Biblioteca comună și politica locală

Wrapper-ele Jupiter păstrează descoperirea nativă. Publicația fixată execută mecanicile comune; [politica consumatorului](src/main/java/com/atf/governance/ConsumerGovernancePolicy.java) declară domeniul, responsabilitatea și bugetele.

| Responsabil | Contract |
|---|---|
| Biblioteca comună | Analiză Java în lot, declarații Maven și verificări Markdown profilate |
| Mecanisme comune pentru dovezi | Inventare canonice, surse Git cu limite și selecție de cohorte fără scriere |
| Adaptoarele locale | Numele pachetelor, graful modulelor, limitele legendelor, limbile și indicii stabili |
| Testele native | Identități existente, controale negative/reparări și calificarea JAR-ului încărcat |
| Execuția aplicației | Pagini de domeniu, etape și valori independente de business |

Domeniul obligatoriu gol, fișierele lipsă și regulile omise sunt refuzate. [Ghidul bibliotecii](../docs/ATF_Governance_Library.md) descrie granița publicației; [adoptarea](src/test/java/com/atf/governance/SharedGovernanceAdoptionTest.java) verifică perechea efectiv încărcată.

Un singur JavaSourceContext admis furnizează toate verificările din controlul nativ al inventarului. Fațadele de compatibilitate deleagă motorului comun; un scanner copiat sub alt namespace este refuzat. Graful modulelor, responsabilii surselor, bugetele runner-ului, limbile și etichetele diagramelor rămân date locale explicite.

Dovezile curente și istorice folosesc politici Git separate. Schimbarea unui document, POM sau responsabil nu transformă o dovadă veche în acceptanță curentă. Identitățile native originale, controalele negative și intrările reparate rămân în acest modul.

[Profilul responsabililor sursei](src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java) declară rădăcinile Java și SPI obligatorii. Captura curentă refuză responsabili lipsă sau goi înaintea unei dovezi noi. Operația verify-captured păstrează domeniul istoric și nu aplică populația curentă a responsabililor.

## Limita acceptanței

Acceptarea sursei actuale cere execuția nouă a selecției existente, dovezi native legate de surse și revizie reală a randării. Lotul final este admis separat de verificările bibliotecii și documentației. Rapoartele istorice rămân externe și nu înlocuiesc calificarea actuală.

## Verificare

<details>
<summary>Rulează proprietarul și dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am verify
```

Folosește [Testare](../docs/testing/README.md) pentru selecția existentă a aplicației și [Bune practici](../docs/BestPractices.md) pentru redactare.

</details>
