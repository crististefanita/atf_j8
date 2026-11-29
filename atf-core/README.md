# Core

Configurare, comparații imuabile și porturi neutre de dovezi. Runtime-ul nu cere browser, runner TestNG sau renderer.

```mermaid
flowchart LR
    Settings["Setări"] --> Capture["Capturare unică"]
    Capture --> Values["Valori tipizate"]
    Values --> Consumers["Module consumatoare"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/core/RunConfiguration.java) | Capturează setări validate și imuabile înaintea achiziției resurselor |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-core -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Păstrează runtime-ul în main și verificarea privată în test. Configurarea este capturată înaintea achiziției resurselor.
