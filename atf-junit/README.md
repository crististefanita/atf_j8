# Adaptorul ciclului de viață JUnit

Extensia Jupiter moștenită pornește un browser nou pentru fiecare invocare,
publică comparații auditabile și închide un raport al selecției motorului după toate invocările.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Class["Selecție JUnit pe motor"] -->|pornește| Setup["Inițializare invocare"]
    Setup -->|rulează| Test["Comparații business"]
    Test -->|declanșează| Cleanup["Eliberare browser"]
    Cleanup -->|precedă| Report["Inspecție Extent HTML"]
```

<details>
<summary><strong>Legendă — ciclu de viață și dovezi</strong></summary>

- Săgețile arată inițializarea invocării, comparațiile business, închiderea resurselor și raportul selecției.
- Jupiter deține rezultatul nativ; Reporting verifică artefactul original față de inventarul sursă.
- Eliberarea reușită nu poate șterge un corp eșuat sau o comparație lipsă.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/junit/UiTestExtension.java); [Verificare](src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [BaseUiTest](src/main/java/com/atf/junit/BaseUiTest.java) | Acces neutru pentru testele aplicației |
| [UiTestExtension](src/main/java/com/atf/junit/UiTestExtension.java) | Validare secvențială, durata browser-ului și cauza originală |
| [JUnitAdapterTest](src/test/java/com/atf/junit/JUnitAdapterTest.java) | Verificări prin launcher-ul Jupiter real, folosind porturi de componentă |

Folosește `@Test` și `@DisplayName` Jupiter în același scenariu neutru. Execuția este secvențială. Abandonul consumatorului după inițializare devine SKIP; inițializarea browser-ului abandonată rămâne FAIL cu propria cauză.

O eroare de curățare respinge și invocarea abandonată. Un test dezactivat nu alocă resurse.

<details>
<summary><strong>Rulează verificările modulului</strong></summary>

```powershell
mvn -B -ntp -pl atf-junit -am verify
```

Vezi [testarea](../docs/testing/README.md) pentru profilul aplicației și dovezile native.

</details>

## Responsabilitatea selecției și costurile măsurate

O selecție nativă folosește un singur JVM secvențial și o singură sesiune de raportare.

Depozitul rădăcină Jupiter închide sesiunea după încheierea tuturor claselor; fiecare invocare continuă să deschidă și să elibereze propriul browser.

Configurația rămâne imuabilă pe durata selecției.

`lifecycle.json` consemnează durate monotone pentru achiziție, pregătire, eliberare și publicarea raportului. Lista `releasePhases` păstrează numele, durata și rezultatul fiecărui pas încercat.

O eliberare amânată are lista goală în fișa originală. Fișele istorice păstrează durata totală și schema originală. [Dovezi de componentă](../artifacts/README.md#browser-release-component)

O operație eșuată își păstrează cauza nativă; o măsurătoare nu o transformă în succes.

Teardown-ul consemnează verdictul testului, eliberează browserul și închide raportul. Erorile de eliberare și raportare rămân atașate cauzei inițiale când aceasta există.
