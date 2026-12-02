# Contractul de dovezi al aplicației

Acest modul deține cohorta, politica UI/API și regulile identităților generate. Algoritmul RAG rămâne comun; schimbarea contractului cere o revizie nouă, fără a rescrie dovada execuției.


```mermaid
flowchart LR
    Owner["Contractul aplicației"] -->|declară| Gate["Algoritm comun"]
    Pin["Commit și hash-uri"] -->|verifică| Gate
    Gate -->|decide| Review["Admiterea reviziei"]
```

<details>
<summary>Legendă — autoritate și limite</summary>

- Săgețile aduc politica aplicației și hashurile comise în algoritmul comun de admitere.
- Aplicația deține metodele selectate, modurile dovezilor și regulile identificatorilor.
- Admiterea verifică proveniența și selecția; nu execută scenarii și nu decide corectitudinea business.

</details>

<details>
<summary>Referințe — contract și algoritm</summary>

[Contract](evidence-contract.json); [Referință](reference-alignment.json); [Parser](../../atf-rag/src/main/java/com/atf/rag/ReviewContract.java); [Revizie](../../docs/RAG.md).

</details>

| Câmp | Regulă |
|---|---|
| scenarios | Șase identități native unice și politica UI_ONLY sau UI_API |
| parity.expectedValues | Doar etichetele și responsabilul declarați pot normaliza identificatori; celelalte oracole rămân exacte |
| parity.routeSegments | Segmente literale pentru identificatori ULID; cantitățile și parametrii rămân exacți |
| executionConfiguration | Configurație publică a aplicației, inclusă în intrările de execuție |
| supportingSources | JSON de referință al aceluiași responsabil, legat prin hash |

Formatele acceptate sunt ULID și PREFIXED_TOKEN cu prefix literal. Nu se execută expresii regulate din contract. Guvernanța aplicației păstrează cohorta calificată și respinge politici sau oracole substituite.
