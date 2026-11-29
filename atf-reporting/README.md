# Reporting adapter

ATF mapează evenimentele neutre în API-ul Reporting publicat. Furnizează comparații complete, dovezi măsurate și eșecurile originale; biblioteca partajată deține Extent și toate resursele.

```mermaid
flowchart LR
    Events["Evenimente neutre"] --> Adapter["Adaptor ATF"]
    Adapter --> Library["Reporting publicat"]
    Library --> HTML["Extent autonom"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/reporting/ReportRun.java) | Mapează comparațiile și acțiunile checkpoint-urilor în renderer-ul publicat |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Grupul Maven local este com.atf; coordonata renderer-ului partajat este atf.api:atf-reporting. Numele asemănătoare nu înseamnă cod copiat. Acțiunile înregistrează încheierea; validatorii decid acceptanța business.
