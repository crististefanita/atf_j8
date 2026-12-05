# RAG și revizia dovezilor

## Pe scurt

Folosește retrieval-ul pentru fragmente exacte din surse și guvernanța pentru a verifica dovezile originale ale unei afirmații. Operatorul consultă ambele rezultate când decide ce publică.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Sources["Surse"] -->|extrage| Cite["Citări"] -->|informează| Review["Revizie"]
    Proof["Dovadă nativă"] -->|validează| Verdict["Verdict"] -->|informează| Review
    Review -->|sprijină| Human["Decizie umană"]
```

<details>
<summary><strong>Legendă — dovezi și autoritate</strong></summary>

- Citările păstrează calea, SHA-256, intervalul inclusiv și fragmentul original. Potrivirea lexicală ajută la găsirea materialului relevant.
- Runnerul nativ furnizează rezultatul. Verificatorul stabilește dacă dovada originală aparține rulării selectate.
- Operatorul verifică sensul și prezentarea înainte de publicare.

</details>

<details>
<summary><strong>Referințe — surse, revizie și publicare</strong></summary>

- [Extragerea citărilor](../atf-rag/README.md)
- [Guvernanța dovezilor](../atf-governance/README.md)
- [Catalogul de rapoarte](../artifacts/README.md)
- [Politica dovezilor Shop](../atf-governance/contracts/shop/evidence-contract.json)

</details>

## Etapele reviziei

| Etapă | Ce folosești | Rezultat |
|---|---|---|
| Extragere | O întrebare precisă și inventarul surselor publice | Citări UTF-8 exacte |
| Aliniere | Contractul cazului Shop și modul său de dovadă | Scenariu clar și așteptări independente |
| Admitere | Surefire XML, Extent, audit și duratele originale | Verdict pentru metoda, motorul și comparațiile proprii cazului |
| Inspecție | Raportul original în TAB MCP la 1100 px | Acoperirea completă a acțiunilor și geometrie măsurată |
| Păstrare | Dovezile revizuite și decizia operatorului | HTML acceptat în catalogul publicat |

<details>
<summary><strong>Ce se califică drept dovadă</strong></summary>

- Păstrează HTML-ul original acceptat în catalog. Ține rezultatele brute în `target/atf-reports` până la revizie.
- Păstrează `release.json`, HTML-ul, auditul, XML-ul și capturile originale în directorul extern al livrării. Salvează dovezile de intrare, paritate și calitate în directorul de revizie indicat.
- Leagă fiecare caz nativ original de metoda și motorul selectate. Păstrează totalurile și cantitățile când normalizezi identificatorii generați.
- Leagă dovada `UI_ONLY` sau `UI_API` de cazul ei. Fiecare caz furnizează comparațiile și traficul browserului care îi aparțin.
- Revizuiește cele șase coloane Actions, capturile și geometria măsurată. Folosește duratele pentru a investiga achiziția, pregătirea, eliberarea și publicarea.
- Folosește `verify-captured` pentru octeții istorici, identitățile native și paritate. Rezultatul este `CAPTURED_EVIDENCE_ONLY`. Revizia curentă fixează selectorul, politica și intrările din Git.
- Păstrează rezultatul în JSON UTF-8 exact. Rulează verificările CLI existente când modifici codarea ieșirii.

</details>

Pentru un scor de revizie, consemnează verdictul, motivarea și limitele alături de citări. Reverifică octeții fișierului și intervalul înainte de a folosi o citare dintr-o revizie anterioară.

[Feedback activ](feedback/README.md)

## Rulează verificările potrivite

Alege rândul care acoperă comportamentul modificat. Revizuiește schimbările la testele protejate pe baza Git exactă și cu dovezile native originale.

[Registrul schimbărilor de teste](governance/ATF_Test_Changes_Baseline.md) · [Măsurătorile ciclului de viață](testing/Performance.md)

| Ce verifici | Selector nativ | Sursa testului |
|---|---|---|
| Schimbări în căutare, domeniu sau intervalele citărilor | `SourceRetrievalTest` | [Sursă](../atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java) |
| Schimbări în admitere, identitatea nativă sau comparații | `EvidenceAdmissionTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) |
| Schimbări în ieșirea CLI ori în modul dovezilor capturate | `ReviewCliTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java) |
| Schimbări în ghid, legături sau diagrame | `ProjectGovernanceTest` | [Sursă](../atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java) |

<details>
<summary><strong>Selecții native de teste</strong></summary>

Instalează dependențele reactorului o singură dată într-un checkout nou. Verificarea documentației folosește aceeași pregătire ca revizia dovezilor.

```powershell
# Retrieval
mvn -B -ntp -pl atf-rag -am -DskipTests install
mvn -B -ntp -pl atf-rag '-Dtest=SourceRetrievalTest' test

# Evidence admission and review CLI
mvn -B -ntp -pl atf-governance -am -DskipTests install
mvn -B -ntp -pl atf-governance '-Dtest=EvidenceAdmissionTest,ReviewCliTest' test

# Documentation
mvn -B -ntp -pl atf-governance '-Dtest=ProjectGovernanceTest#documentationKeepsOwnerRoutesLegendsAndCollapsedCommands' test
```

</details>

## Comenzi de citire

<details>
<summary><strong>Extrage context și verifică dovezi existente</strong></summary>

Pornește comenzile din rădăcina proiectului. Înlocuiește substituenții cu căi explicite către fișiere sau directoare existente. Salvează rezultatul reviziei în afara copiei de lucru.

```powershell
mvn -B -ntp -DskipTests install
$review = @('-B', '-ntp', '-f', 'atf-governance/pom.xml', 'org.codehaus.mojo:exec-maven-plugin:3.5.0:java', '-Dexec.mainClass=com.atf.governance.review.GovernanceReview')
mvn @review '-Dexec.args=inputs .'
mvn @review '-Dexec.args=retrieve . "invoice total correlation"'
mvn @review '-Dexec.args=review-inputs . "<evidence-directory>"'
mvn @review '-Dexec.args=verify . "<evidence-directory>" "<review-directory>"'
mvn @review '-Dexec.args=verify-captured . "<evidence-directory>"'
```

</details>

## Pilot LangGraph opțional

Un pilot poate rula în paralel cu fluxul actual și compara deciziile pe aceleași intrări păstrate. Folosește noduri deterministe pentru validarea intrărilor, citări și verificarea nativă. Trimite rezultatul spre revizie umană.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Inputs["Intrări fixate"] -->|extrage| Cite["Citări"] -->|alimentează| Verify["Control nativ"]
    Verify -->|acceptă| Human["Revizie umană"]
    Verify -->|respinge| Stop["Refuz"]
```

<details>
<summary><strong>Legendă — punct de reluare</strong></summary>

- Înregistrează referința la pachet, commitul, selecția și hash-urile politicii și dovezilor.
- Salvează ID-ul rulării și rezultatele etapelor într-un punct de reluare extern. Reverifică hash-urile intrărilor la reluare.
- Trimite dovezile lipsă, intrările modificate și refuzul nativ spre revizie. Verdictul favorabil furnizează dovezi operatorului.

</details>

<details>
<summary><strong>Referințe — modele pentru pilot</strong></summary>

- [Graful și rutarea LangGraph](https://docs.langchain.com/oss/python/langgraph/graph-api)
- [Punctele de reluare LangGraph](https://docs.langchain.com/oss/python/langgraph/persistence)

</details>

<details>
<summary><strong>Cazuri de acceptanță ale pilotului</strong></summary>

| Situație | Observație așteptată |
|---|---|
| Intrări originale | Traseul și verdictul coincid cu revizia nativă |
| Dovadă sau sursă modificată | Reluarea se oprește și indică intrarea modificată |
| Etapă întreruptă | Dovezile etapelor încheiate se reutilizează după validare. Reluarea produce un singur rezultat logic |

Păstrează dovada comparației alături de rezultatele externe înainte de a lua în calcul folosirea curentă a pilotului.

</details>
