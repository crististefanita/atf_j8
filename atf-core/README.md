# Core

Configurare, comparații imuabile și porturi neutre de dovezi. Runtime-ul nu cere browser, runner JUnit sau renderer.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Settings["Setări"] -->|intră în| Capture["Capturare unică"]
    Capture -->|produce| Values["Valori tipizate"]
    Values -->|configurează| Consumers["Module consumatoare"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- Săgețile arată cum setările devin valori validate și imuabile pentru consumatori.
- Configurația invalidă eșuează înaintea achiziției browser-ului.
- Modulul nu furnizează browser, runner sau renderer.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/core/RunConfiguration.java); [Verificare](src/test/java/com/atf/core/ConfigurationTest.java).

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/core/RunConfiguration.java) | Capturează setări validate și imuabile înaintea achiziției resurselor |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-core -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>
