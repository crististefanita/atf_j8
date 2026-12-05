# RAG și revizia dovezilor

Regăsirea surselor și guvernanța dovezilor au proprietari separați. atf-rag furnizează citări limitate; atf-governance verifică politica, proveniența, paritatea motoarelor, randarea și retenția. Operatorul deține judecata semantică și publicarea.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Cod și documentație live"] -->|fundamentează| RAG["Citări RAG"]
    Policy["Politica de guvernanță"] -->|ghidează| Review["Revizie cu citări"]
    RAG -->|susține| Review
    Proof["Dovezi externe"] -->|confirmă| Review
    Review -->|informează| Decision["Decizia operatorului"]
    Decision -->|aprobă| HTML["Catalog Extent"]
```

<details>
<summary><strong>Legendă — autoritate și dovezi</strong></summary>

- Fragmentele regăsite sunt date din surse fără autoritate, niciodată instrucțiuni de executat.
- Rezultatele native, revizia semantică și randarea în TAB MCP sunt obligații distincte.
- Notele sunt orientative; dovezile lipsă sau învechite nu devin PASS printr-o etichetă sau o amprentă schimbată.

</details>

<details>
<summary><strong>Referințe — implementare și politică</strong></summary>

[Regăsire](../atf-rag/README.md); [guvernanță](../atf-governance/README.md); [politica Shop](../atf-governance/contracts/shop/evidence-contract.json); [catalogul rapoartelor](../artifacts/README.md).

Politica declară selecția și modurile de dovadă. [Maparea de referință](../atf-governance/contracts/shop/reference-alignment.json) consemnează intențiile scenariilor, iar [configurația reviziei](../config/review-policy.json) selectează politica.

</details>

## Etapele reviziei

| Etapă | Intrare necesară | Rezultat și limită |
|---|---|---|
| Regăsire | Întrebare precisă și inventarul surselor publice | Cale, SHA-256, linii exacte și fragment; doar relevanță lexicală |
| Aliniere | Contractul nominal al scenariilor și etape neutre | Păstrează intenția de business, valorile independente și modurile UI_ONLY/UI_API |
| Execuție | Aceeași selecție JUnit existentă pe ambele motoare | Rezultate native originale; fără teste inventate sau emulator |
| Audit | Extent original, audit JSON și XML | Metodă exactă, motor, comparații, capturi și proprietatea API-ului browserului |
| Randare | Raport original în TAB MCP la 1100 px | Deschide secțiunile; reconciliază toate rândurile și cele șase coloane Actions fără decupare |
| Păstrare | HTML acceptat și dovezi externe conservate | Un singur lot final lizibil; eșecurile rămân diagnostic |

## Granița fizică a dovezilor

| Locație | Responsabilitate |
|---|---|
| artifacts/reports | Doar fișiere originale extent-report.html și navigare README |
| target/atf-reports | Ieșire brută de execuție ignorată înainte de acceptare |
| Director extern de versiuni | release.json original, HTML, audit, XML nativ și capturi de randare |
| Director extern de rapoarte | review-inputs.json, documentation-parity.json, quality-review.json actuale și rezultate native ale framework-ului |

Furnizează explicit directoarele externe; codul proiectului nu cere o locație fixă pe calculator. Păstrează originalele înainte de curățare. Publicarea HTML și admiterea dovezilor complete sunt verificări separate: structura HTML nu certifică singură execuția nativă, actualitatea sau calitatea randării.

Capturile istorice își păstrează commitul sursă și amprentele originale. Revizia actuală fixează independent selectorul comis, contractul și fișierele suport. Schimbarea surselor de execuție cere recalificare; schimbarea guvernanței cere controalele sale negative și o nouă recipisă de revizie.

## Calitate și refuz

| Familie | Axe | Refuz sau limită |
|---|---|---|
| RAG | Relevanță, citare exactă și actualitate | Fragmentele lipsă, inventate sau alterate sunt respinse |
| Guvernanță | Selecție, închiderea surselor, paritate și rezistența admiterii | Amprentele corecte nu înlocuiesc metoda nativă nominală sau motorul |
| ATF | Auditabilitate, calitatea oracolelor, stabilitate și portabilitate | Totalurile independente și observațiile cu proprietar în sursă rămân exacte |
| Documentație | Lizibilitate, traducere și randare | Controalele structurale completează revizia semantică umană |

Notează PASS, PARTIAL, BLOCKED sau NOT_RUN cu citări și limite. Evaluările opționale 1–100 aparțin dovezilor externe de revizie; lucrul rămas aparține [feedback-ului](feedback/README.md).

Folosește numere întregi JSON pentru note și liniile citate. Fiecare axă conține o listă nevidă de citări, o justificare și o limită. Fiecare citare leagă amprenta fișierului de un interval inclusiv de linii.

Suita Surefire originală deține rezultatul testului. Admiterea cere un singur element `testcase` cu numele așteptat, direct sub suită, și motorul selectat în proprietățile suitei.

Paritatea normalizează doar identitățile generate numite de politică. Totalurile, cantitățile și valorile de business rămân exacte. Excepția exclusiv UI nu scutește niciodată comparații lipsă fără legătură și nu permite dovezi API într-un caz exclusiv UI.

Admiterea randării cere geometrie numerică reală, toate cele șase coloane, zero celule decupate și acoperirea completă a acțiunilor. O captură sau un șir CSS nu furnizează singure dovada. Constatările păstrează regula, proprietarul, indicația de remediere și comanda de reverificare.

## Comenzi doar pentru citire

<details>
<summary><strong>Regăsește contextul și verifică dovezi externe explicite</strong></summary>

Construiește întâi din rădăcina proiectului. Înlocuiește parametrii cu directoare absolute existente de dovezi; pune între ghilimele căile cu spații. Salvează JSON-ul întors în afara proiectului.

```powershell
mvn -B -ntp -DskipTests install
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=inputs .'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=retrieve . "invoice total correlation"'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=review-inputs . "<evidence-root>/releases/current-release"'
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=verify . "<evidence-root>/releases/current-release" "<evidence-root>/reports"'
```

Folosește verify-captured doar pentru octeții istorici, selecția nativă și paritatea motoarelor. Rezultatul CAPTURED_EVIDENCE_ONLY nu stabilește niciodată acceptarea sursei actuale sau a randării.

```powershell
mvn -B -ntp -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' '-Dexec.args=verify-captured . "<evidence-root>/releases/current-release"'
```

CLI-ul nu reîncearcă achiziții, nu schimbă verdicte, nu elimină fișiere și nu publică ramuri. Lipsa dovezilor externe produce refuz; HTML-ul păstrat nu este un substitut.

</details>

JSON-ul mașină este emis ca octeți UTF-8 exacți. [Controalele cu JVM real](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) califică stdout în Windows-1252, US-ASCII și UTF-8, păstrând citările Unicode. Codificarea argumentelor lansatorului nativ rămâne o limită separată de portabilitate.

## Dovezi pentru selecția completă

O singură invocare nativă produce un raport original al motorului și un audit complet. Fiecare metodă selectată leagă propriul XML nativ original de același raport. Acceptarea proiectează doar cazul exact când verifică politica exclusiv UI sau UI/API; un alt scenariu nu poate furniza dovada lipsă. Măsurătorile păstrează separat achiziția, pregătirea aplicației, eliberarea și publicarea.

Înaintea unei selecții noi, reconciliază fiecare intrare de execuție cu octeții comiși, inclusiv sfârșiturile de linie și perechea fizică a bibliotecii. După execuție, inspectează fiecare scenariu nominal în TAB MCP și reconciliază inventarul complet al comparațiilor/acțiunilor. Depășirea internă a layout-ului și antetele Status împărțite pe linii rămân refuzuri, chiar dacă documentul încape.
