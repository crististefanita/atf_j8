# Playwright

Furnizorul deține resursele Playwright, Chromium, context și pagină. Tipurile SDK rămân în spatele UiEngine.

```mermaid
flowchart LR
    UI["Contract UI"] --> Provider["PlaywrightProvider"]
    Provider --> SDK["SDK Playwright"]
    SDK --> Browser["Chromium desktop"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/playwright/PlaywrightProvider.java) | Deține runtime-ul Playwright, browser-ul, contextul, pagina și curățarea lor |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-playwright -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Păstrează runtime-ul în main și verificarea privată în test. Configurarea este capturată înaintea achiziției resurselor.
