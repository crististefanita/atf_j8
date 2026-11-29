# Application tests

Paginile și așteptările aplicației rămân aici. Main conține helpere; test conține verificările adnotate. CatalogUiIT nu are ramuri după motor sau importuri SDK.

```mermaid
flowchart LR
    Intent["Intenția catalogului"] --> Pages["Pagini ale aplicației"]
    Pages --> UI["Acțiuni UI comune"]
    UI --> Verdict["Comparații auditabile"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/test/java/com/atf/tests/ui/CatalogUiIT.java) | Păstrează un scenariu business independent de motorul selectat |
| src/test | Verificări private ale componentelor și controale negative |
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
