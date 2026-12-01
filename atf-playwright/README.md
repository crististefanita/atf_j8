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

- Săgețile urmăresc achiziția prin furnizor și SDK până la Chromium desktop pregătit.
- Furnizorul deține runtime-ul, browser-ul, contextul, pagina și eliberarea lor.
- Operațiile SDK nu decid dacă o așteptare business a trecut.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/playwright/PlaywrightProvider.java); [Verificare](src/test/java/com/atf/playwright/ProviderTest.java).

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

Evenimentele reale de cerere și finalizare completează jurnalul neutru. Corpul indisponibil rămâne declarat astfel; nu este refăcut printr-o cerere separată. [Contractul API](../atf-api/README.md) separă capturarea de validarea aplicației.

Distribuirea evenimentelor pasive folosește o citire CDP la nivelul browser-ului, independentă de contextul JavaScript distrus la navigare. Controlul de componentă respinge evaluarea paginii și verifică eliberarea unică a sesiunii.

Bufferul pasiv Network este limitat și păstrat în afara renderer-ului pentru a supraviețui navigării. Dovada rămâne răspunsul original al browser-ului; autentificarea nu este repetată pentru a reconstrui un corp pierdut. [Contractul CDP](https://chromedevtools.github.io/devtools-protocol/tot/Network/#method-enable) explică această conservare.
