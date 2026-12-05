# UI

Contractul motorului și acțiunile auditate întorc observații. Comparațiile business dețin valorile așteptate/observate și păstrează respingerea originală.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Test["Test consumator"] -->|apelează| Actions["UiActions"]
    Actions -->|delegă către| Engine["UiEngine"]
    Actions -->|emite| Evidence["Evenimente de audit"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- O ramură deleagă operațiile către UiEngine; cealaltă publică evenimente neutre de audit.
- Așteptările consumatorului rămân separate de acțiunile încheiate.
- Controalele de componentă dovedesc responsabilitatea evenimentelor și erorilor, nu comportamentul aplicației publicate.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/ui/UiActions.java); [Verificare](src/test/java/com/atf/ui/UiContractTest.java).

</details>


## Termenul așteptării

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Wait["Readiness wait"] -->|shares| Deadline["One deadline"]
    Deadline -->|admits| Ready["Timely result"]
    Deadline -->|rejects| Failure["Failure evidence"]
    Failure -->|active read| Release["Deferred release"]
```

<details>
<summary><strong>Legendă — termen și eliberare</strong></summary>

- Același termen, calculat cu un ceas monoton, acoperă verificările, citirile și decizia de acceptare.
- Expirarea înregistrează un singur eșec. O observație întârziată nu poate valida așteptarea.
- Citirea activă păstrează sesiunea până la încheiere. Invocarea respinge operațiile noi în browser.

</details>

<details>
<summary><strong>Referințe — implementare și verificarea componentei</strong></summary>

[Implementarea așteptării](src/main/java/com/atf/ui/UiActions.java) · [Verificări de componentă](src/test/java/com/atf/ui/UiContractTest.java)

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/ui/UiActions.java) | Observă starea prin contractul comun al motorului și publică dovezi neutre |
| [Observare API din browser](src/main/java/com/atf/ui/api/BrowserApi.java) | Selectează schimburile capturate și păstrează cauza eșecului. [Probe de componentă](src/test/java/com/atf/ui/api/BrowserApiTest.java) |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-ui -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>


Observarea DOM și capturarea pasivă a traficului sunt porturi neutre. Așteptările repetă doar citirea stării într-un buget limitat; nu repetă mutațiile. [API](../atf-api/README.md) deține jurnalul și redactarea.
