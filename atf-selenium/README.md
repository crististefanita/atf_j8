# Selenium

Furnizorul deține ChromeDriver și sesiunea browser-ului. Selenium Manager rezolvă driver-ul când nu este furnizat un executabil explicit.

```mermaid
flowchart LR
    UI["Contract UI"] --> Provider["SeleniumProvider"]
    Provider --> Driver["ChromeDriver"]
    Driver --> Browser["Chrome desktop"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- Săgețile urmăresc achiziția WebDriver de la contractul neutru până la Chrome desktop.
- Furnizorul deține serviciul driver, așteptările explicite și eliberarea resurselor.
- Bugetul acțiunilor UI rămâne separat de bugetul SDK de citire folosit pentru crearea sesiunii și quit.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/selenium/SeleniumProvider.java); [Verificare](src/test/java/com/atf/selenium/ProviderTest.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/selenium/SeleniumProvider.java) | Deține pornirea WebDriver, așteptările explicite și eliberarea browser-ului |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-selenium -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Păstrează runtime-ul în main și verificarea privată în test. Configurarea este capturată înaintea achiziției resurselor.

Jurnalul performance și comenzile CDP generice citesc traficul sesiunii Chrome. Nu se folosesc clase CDP generate pentru o versiune fixă și nu se repetă cereri. Duratele provin din timestamp-urile CDP. [Contractul API](../atf-api/README.md) păstrează aceeași semantică precum Playwright.
