# Catalogul rapoartelor Extent

Aici sunt publicate doar HTML-urile Extent originale acceptate și ghidurile de lectură. [Versiunile](releases/README.md) grupează cele șase scenarii existente pe motoare și publică un singur lot final acceptat.

```mermaid
flowchart LR
    Native["Execuție nativă"] --> Review["Audit și revizie de randare"]
    Review --> HTML["Originale Extent acceptate"]
    Review --> Proof["Dovezi auxiliare în afara proiectului"]
    HTML --> Catalog["Lot datat · motor · scenariu"]
```

<details>
<summary>Legendă — lectură și dovezi</summary>

- HTML-ul publicat păstrează pașii, comparațiile și capturile încorporate originale.
- JSON-urile, XML-urile, capturile de viewport și recipisele EN/RO sau de guvernanță rămân într-un director extern explicit de dovezi.
- Citirea unui raport trecut nu dovedește o execuție nouă după modificarea surselor.

</details>

<details>
<summary>Referințe — retenție și verificare</summary>

[Regulile catalogului](../atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java); [strategia de verificare](../docs/testing/README.md); [procesul de revizie](../docs/RAG.md).

</details>

| Locație | Conținut | Ciclu de viață |
|---|---|---|
| releases/YYYYMMDD-HHMMSS/engine/extent-report.html | Raportul original al aplicației | Un singur lot final acceptat |
| target/atf-reports | Rapoarte brute locale și fișiere de audit | Ieșire de compilare ignorată; niciodată acceptare automată |
| Director extern de dovezi | Audit original, XML nativ, manifeste și recipise de revizie | Păstrare înainte de curățare; în afara catalogului |

Directorul este portabil: nu este necesară o cale a calculatorului pentru a citi HTML-ul păstrat. Căile dovezilor externe sunt furnizate explicit [CLI-ului de guvernanță](../docs/RAG.md).

Fiecare motor are un singur raport original pentru selecția sa existentă completă. Navigarea păstrează scenariile nominale și rezultatele independente. Directorul cu dată și oră nu are sufix tematic sau final; dovezile auxiliare și rapoartele vechi rămân externe.
