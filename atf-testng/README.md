# TestNG adapter

Suita deține o sesiune de raportare; fiecare invocare deține un browser și scenariul său. Curățarea păstrează eșecul original și adaugă separat erorile eliberării.

```mermaid
flowchart LR
    Suite["Suită TestNG"] --> Setup["Pregătire invocare"]
    Setup --> Body["Aceeași metodă de test"]
    Body --> Cleanup["Eliberare browser"]
    Cleanup --> Report["Închidere scenariu / suită"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/testng/BaseUiTest.java) | Reconciliază rezultatele invocării native, raportării și curățării |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-testng -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Adaptorul UI cere momentan execuție TestNG secvențială. Suitele paralele nesusținute eșuează înainte de achiziția browser-ului; rezultatele omise, aserțiunile și curățarea rămân distincte.
