# Catalog de rapoarte Extent

Catalogul publică rapoartele Extent originale acceptate, ghidurile de citire și dovada adoptării bibliotecii Reporting.

[Rapoartele acceptate](reports/README.md) păstrează un singur lot acceptat, cu un raport original pe motor pentru întreaga selecție existentă de șase metode.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Native["Execuție nativă"] -->|alimentează| Review["Revizie audit și randare"]
    Review -->|păstrează| HTML["HTML pe motor"]
    Review -->|arhivează| Proof["Dovezi externe"]
    HTML -->|indexează| Catalog["Raport acceptat · motor"]
```

<details>
<summary><strong>Legendă — citire și dovezi</strong></summary>

- HTML-ul publicat păstrează pașii, comparațiile și capturile încorporate originale.
- JSON-ul, XML-ul, capturile de viewport și recipisele EN/RO sau de guvernanță rămân într-un director extern explicit de dovezi.
- Citirea unui raport trecut nu stabilește o execuție nouă a modificărilor ulterioare de sursă.

</details>

| Locație | Conținut | Ciclu de viață |
|---|---|---|
| reports/engine/extent-report.html | Un raport original pentru selecția completă a motorului | Un singur lot final acceptat |
| `artifacts/runs/` | Rapoarte și audituri locale | Ieșiri generate, excluse din Git |
| `artifacts/runs/quality-*/` | [Dovezi pentru calitatea codului Java](../docs/governance/Code_Quality.md) | Un pachet original pe rulare |
| [`reporting-j34/`](reporting-j34/README.md) | Verificarea pachetului Reporting adoptat | Legată de proveniența bibliotecii |
| `artifacts/test-results/governance/<run-id>` în spațiul extern | XML Surefire original și rezultate text | Director distinct pentru fiecare rulare; păstrează selecția și revizia testată |
| Director extern de dovezi | Audit original, XML nativ, măsurători, manifeste și recipise de revizie | Păstrare înainte de curățare; în afara catalogului |

Catalogul public păstrează câte un HTML original pentru fiecare motor. Data și revizia rulării figurează în [catalogul rezultatelor](reports/README.md).

Directorul este portabil: citirea HTML-ului păstrat nu cere o cale locală. Căile dovezilor externe sunt furnizate explicit către [CLI-ul de guvernanță](../docs/RAG.md).

<details>
<summary><strong>Referințe — păstrare și verificare</strong></summary>

[Regulile catalogului](../atf-governance/src/main/java/com/atf/governance/evidence/ReportCatalogRules.java); [strategia de verificare](../docs/testing/README.md); [procesul de revizie](../docs/RAG.md).

</details>

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).
