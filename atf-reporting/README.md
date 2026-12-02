# Reporting adapter

ATF mapează evenimentele neutre în API-ul Reporting publicat. Furnizează comparații complete, dovezi măsurate și eșecurile originale; biblioteca partajată deține Extent și toate resursele. Fiecare fișier păstrat se numește `extent-report.html`, astfel încât artefactul de audit este recognoscibil fără inspectarea unui index generic.

`ReportRun.REPORT_FILE_NAME` este sursa de adevăr a consumatorului pentru nume;
`config/atf.yaml` consemnează aceeași valoare ca un contract extern revizuibil. Orice
schimbare trebuie să actualizeze atât dovada adaptorului, cât și ghidul artefactului.

```mermaid
flowchart LR
    Events["Evenimente neutre"] --> Adapter["Adaptor ATF"]
    Adapter --> Library["Reporting publicat"]
    Library --> HTML["Extent autonom"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

- Săgețile transformă observațiile neutre într-un artefact Extent original.
- Adaptorul deține maparea evenimentelor; biblioteca selectată deține HTML-ul, resursele și interacțiunea.
- Controalele de componentă califică structura auditului. Lizibilitatea adaptivă cere o revizie separată a randării.

</details>

<details>
<summary>Referințe — sursă și limita verificării</summary>

[Implementare](src/main/java/com/atf/reporting/ReportRun.java); [Verificare](src/test/java/com/atf/reporting/ReportAdapterTest.java).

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

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Grupul Maven local este com.atf; coordonata renderer-ului partajat este atf.api:atf-reporting. Numele asemănătoare nu înseamnă cod copiat. Acțiunile înregistrează încheierea; validatorii decid acceptanța business. Testele de componentă inspectează HTML-ul original și resping etichetele lipsă, dovezile așteptat/observat alterate sau numele generic al raportului.
