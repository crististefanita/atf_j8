# Teste ale aplicației

Paginile și așteptările aplicației rămân aici. Main conține helpere; test conține verificările adnotate. CatalogUiIT nu are ramuri după motor sau importuri SDK.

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
| src/test | Scenariul existent al aplicației, comun ambelor motoare |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-tests -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Profilul ui selectează exemplul de catalog. Selectorii paginilor descriu implementarea Practice Software Testing configurată; altă aplicație își furnizează paginile proprii.
