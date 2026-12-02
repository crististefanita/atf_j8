# Teste ale aplicației

Punctele de intrare JUnit și ajutoarele simple de catalog rămân aici. Etapele reutilizabile de cumpărare, selectorii și validarea API aparțin [Shop](../atf-shop/README.md). Toate cele șase metode sunt neutre față de motor.

```mermaid
flowchart LR
    Intent["Intenția catalogului"] --> Pages["Pagini ale aplicației"]
    Pages --> UI["Acțiuni UI comune"]
    UI --> Verdict["Comparații auditabile"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- Săgețile urmăresc intenția catalogului prin helper-ele paginilor și acțiunile neutre până la comparații explicite.
- Aceeași metodă citește catalogul publicat prin oricare furnizor configurat.
- Se observă textul acțiunii de cumpărare; stocul, activarea și cumpărarea sunt în afara scenariului.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/tests/ui/ProductPage.java); [Verificare](src/test/java/com/atf/tests/ui/CatalogUiIT.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/test/java/com/atf/tests/ui/CatalogUiIT.java) | Păstrează un scenariu business independent de motorul selectat |
| src/test | Șase metode ale aplicației, comune ambelor motoare |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -Pui -pl atf-tests -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Profilul ui selectează catalogul și cele cinci scenarii de cumpărare. Pregătește contul existent conform [contractului scenariilor](../docs/PracticeShop.md). [Revizia RAG](../docs/RAG.md) evaluează calitatea RAG și ATF independent de verdictele testelor.

[Contractul de dovezi](governance/README.md) deține selecția și regulile UI/API ale reviziei; acestea nu aparțin algoritmului RAG comun.
