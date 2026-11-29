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

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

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
