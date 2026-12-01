# Adaptorul ciclului de viață JUnit

Extensia Jupiter moștenită pornește un browser nou pentru fiecare invocare,
publică comparații auditabile și închide raportul clasei după eliberarea resurselor.

```mermaid
flowchart LR
    Class["Clasă de test JUnit"] --> Setup["Inițializare invocare"]
    Setup --> Test["Comparații business"]
    Test --> Cleanup["Eliberare browser"]
    Cleanup --> Report["Inspecție Extent HTML"]
```

<details>
<summary>Legendă — ciclu de viață și dovezi</summary>

- Săgețile arată inițializarea invocării, comparațiile business, închiderea resurselor și raportul clasei.
- Jupiter deține rezultatul nativ; Reporting verifică artefactul original față de inventarul sursă.
- Eliberarea reușită nu poate șterge un corp eșuat sau o comparație lipsă.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/junit/UiTestExtension.java); [Verificare](src/test/java/com/atf/junit/JUnitAdapterTest.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [BaseUiTest](src/main/java/com/atf/junit/BaseUiTest.java) | Acces neutru pentru testele aplicației |
| [UiTestExtension](src/main/java/com/atf/junit/UiTestExtension.java) | Validare secvențială, durata browser-ului și cauza originală |
| [JUnitAdapterTest](src/test/java/com/atf/junit/JUnitAdapterTest.java) | Verificări prin launcher-ul Jupiter real, folosind porturi de componentă |

Folosește `@Test` și `@DisplayName` Jupiter în același scenariu neutru.
Execuția este secvențială. Abandonul consumatorului după inițializare devine SKIP;
inițializarea browser-ului abandonată rămâne FAIL cu propria cauză. O eroare de
curățare respinge și invocarea abandonată. Un test dezactivat nu alocă resurse.

<details>
<summary>Rulează verificările modulului</summary>

```powershell
mvn -B -ntp -pl atf-junit -am verify
```

Vezi [testarea](../docs/Testing.md) pentru profilul aplicației și dovezile native.

</details>
