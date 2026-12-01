# UI

Contractul motorului și acțiunile auditate întorc observații. Comparațiile business dețin valorile așteptate/observate și păstrează respingerea originală.

```mermaid
flowchart LR
    Test["Test consumator"] --> Actions["UiActions"]
    Actions --> Engine["UiEngine"]
    Actions --> Evidence["Evenimente neutre de audit"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- O ramură deleagă operațiile către UiEngine; cealaltă publică evenimente neutre de audit.
- Așteptările consumatorului rămân separate de acțiunile încheiate.
- Controalele de componentă dovedesc responsabilitatea evenimentelor și erorilor, nu comportamentul aplicației publicate.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/ui/UiActions.java); [Verificare](src/test/java/com/atf/ui/UiContractTest.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/ui/UiActions.java) | Observă starea prin contractul comun al motorului și publică dovezi neutre |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Păstrează runtime-ul în main și verificarea privată în test. Configurarea este capturată înaintea achiziției resurselor.

Observarea DOM și capturarea pasivă a traficului sunt porturi neutre. Așteptările repetă doar citirea stării într-un buget limitat; nu repetă mutațiile. [API](../atf-api/README.md) deține jurnalul și redactarea.
