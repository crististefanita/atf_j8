# Dovezi de refactorizare

| Rulare | Raport Extent original |
|---|---|
| Înainte | [Cumpărare Shop ca vizitator](before/extent-report.html#test-view) |
| După | [Cumpărare Shop ca vizitator](after/extent-report.html#test-view) |

Ambele rulări cumpără două bucăți Pliers pe Playwright. Fiecare dosar păstrează originalele Extent, auditul, Surefire XML și recipisa.

RAG compară ordinea etapelor, așteptările aserțiunilor și statusurile HTTP observate.

[Rulează și compară dovezile](../docs/RAG.md#report-evidence) · [Verificarea bibliotecii](../lib/README.md)

<a id="shop-original-run"></a>

[Rularea originală F-078](https://github.com/crististefanita/atf_j8/blob/8b0018e6fd7a3e272d93e34e28bc2a1950176c5f/manifest.json) păstrează rezultatele native și rapoartele pentru ambele motoare.

<a id="shop-shared-pliers"></a>

## Pliers pe ambele motoare

Aceeași instanță ToolShop, același produs și câte un cont proaspăt pe motor. Manifestul leagă cele 12 verdicte de fișierele originale și de sursa rulării. [Manifestul rulărilor](https://github.com/crististefanita/atf_j8/blob/3e0185cddb6b8b64bbdcb5eb520197dc73a558d2/manifest.json)

<a id="shop-pliers-driver-trace"></a>

## Pliers și închiderea browserului

[Manifestul rulărilor](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/manifest.json) · [Urmele driverului Playwright](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/playwright-close.json)

<a id="browser-release-component"></a>

## Eliberarea browserului la nivel de componentă

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    accTitle: Dovezile eliberării browserului
    accDescr: Manifestul leagă fazele măsurate și verdictul opririi forțate de rularea care le-a produs.
    Release["Eliberare browser"] -->|măsoară| Phases["Timpi pe faze"]
    Release -->|probează| Forced["Oprire forțată"]
    Phases -->|apar în| Manifest["Manifest"]
    Forced -->|apare în| Manifest
```

<details>
<summary><strong>Legendă — ce dovedește fiecare rezultat</strong></summary>

- **Timpi pe faze.** Browserele locale măsoară fiecare fază a eliberării. JUnit păstrează măsurătorile.
- **Oprire forțată.** Testul blochează închiderea normală în driverul Playwright, apoi verifică ieșirea procesului și ștergerea profilului.
- **Manifest.** Leagă verdictele native și măsurătorile de sursa rulării.

</details>

<details>
<summary><strong>Referințe — rezultate originale și test</strong></summary>

- [Manifestul probelor](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/manifest.json) · [Timpii pe faze](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/observations.json)
- [Testul de oprire](../atf-playwright/src/test/java/com/atf/playwright/PlaywrightShutdownBrowserComponentIT.java) · [Rezultatul nativ al opririi forțate](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/TEST-com.atf.playwright.PlaywrightShutdownBrowserComponentIT.xml)

</details>

<a id="shop-checkpoint-parity"></a>

## Paritatea checkpointurilor Shop

În cohorta arhivată la revizia `97883c929`, ambele motoare au trecut toate cele șase cazuri Shop conform aceluiași contract pentru checkpointuri și API. [Recipise native](shop-checkpoint-parity/manifest.json)
