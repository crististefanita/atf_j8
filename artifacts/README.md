# Dovezi de refactorizare

| Rulare | Raport Extent original |
|---|---|
| Înainte | [Cumpărare Shop ca vizitator](before/extent-report.html#test-view) |
| După | [Cumpărare Shop ca vizitator](after/extent-report.html#test-view) |

Ambele rulări cumpără două bucăți Pliers pe Playwright. Fiecare dosar păstrează originalele Extent, auditul, Surefire XML și recipisa.

RAG compară ordinea etapelor, așteptările aserțiunilor și statusurile HTTP observate.

[Rulează și compară dovezile](../docs/RAG.md#report-evidence) · [Verificarea bibliotecii](../lib/README.md)

<a id="shop-shared-pliers"></a>

## Pliers pe ambele motoare

Aceeași instanță ToolShop, același produs și câte un cont proaspăt pe motor. Manifestul leagă cele 12 verdicte de fișierele originale și de sursa rulării. [Manifestul rulărilor](https://github.com/crististefanita/atf_j8/blob/3e0185cddb6b8b64bbdcb5eb520197dc73a558d2/manifest.json)

<a id="shop-pliers-driver-trace"></a>

## Pliers și închiderea browserului

[Manifestul rulărilor](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/manifest.json) · [Urmele driverului Playwright](https://github.com/crististefanita/atf_j8/blob/12adb22a9dd39a7f4d2fa9469b445508d0fd2ebe/playwright-close.json)

<a id="browser-release-component"></a>

## Eliberarea browserului la nivel de componentă

Probele cu browsere locale măsoară fiecare fază de eliberare. Proba de oprire forțată blochează închiderea normală în driverul Playwright livrat, apoi verifică ieșirea procesului și ștergerea profilului. Manifestul leagă verdictele native și fișele JUnit de sursa rulării.

[Manifestul probelor](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/manifest.json) · [Timpii pe faze](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/observations.json) · [Rezultatul nativ al opririi forțate](https://github.com/crististefanita/atf_j8/blob/90f22038902ff8b748e8780cc47f232ada7ae884/TEST-com.atf.playwright.PlaywrightShutdownBrowserComponentIT.xml)
