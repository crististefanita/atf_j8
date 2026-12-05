# Adaptor de raportare

Adaptorul trimite acțiunile, valorile așteptate și observate și eșecurile originale către API-ul Reporting publicat. Producătorul întreține motorul de randare Extent, stilurile și interacțiunile.

Consumatorul păstrează fiecare raport original ca `extent-report.html` și verifică dacă dovezile transmise apar în raport. [Publicația Reporting](../lib/README.md)

`ReportRun.REPORT_FILE_NAME` este sursa de adevăr a consumatorului pentru nume; `config/atf.yaml` consemnează aceeași valoare ca un contract extern revizuibil.

Orice schimbare trebuie să actualizeze atât dovada adaptorului, cât și ghidul artefactului.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Events["Evenimente neutre"] -->|alimentează| Adapter["Adaptor ATF"]
    Adapter -->|apelează| Library["Reporting publicat"]
    Library -->|generează| HTML["Extent autonom"]
```

<details>
<summary><strong>Legendă — responsabilitate și dovezi</strong></summary>

- Săgețile transformă observațiile neutre într-un artefact Extent original.
- Adaptorul deține maparea evenimentelor; biblioteca selectată deține HTML-ul, resursele și interacțiunea.
- Controalele de componentă califică structura auditului. Lizibilitatea adaptivă cere o revizie separată a randării.

</details>

<details>
<summary><strong>Referințe — sursă și limita verificării</strong></summary>

[Implementare](src/main/java/com/atf/reporting/ReportRun.java); [Verificare](src/test/java/com/atf/reporting/ReportAdapterTest.java).

</details>


## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/reporting/ReportRun.java) | Mapează comparațiile și acțiunile checkpoint-urilor în renderer-ul publicat |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Grupul Maven local este com.atf; coordonata renderer-ului partajat este atf.api:atf-reporting. Numele asemănătoare nu înseamnă cod copiat.

Acțiunile înregistrează încheierea; validatorii decid acceptanța business. Testele de componentă inspectează HTML-ul original și resping etichetele lipsă, dovezile așteptat/observat alterate sau numele generic al raportului.
