# Adaptor de raportare

Adaptorul Reporting transmite acțiunile, comparațiile și eșecurile originale motorului Extent publicat.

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


<a id="reporting-to-shop"></a>

## Responsabilitate

[Pachetul Reporting publicat](../lib/README.md) identifică biblioteca adoptată. [Verificarea consumatorului](../lib/reporting-verification.json) consemnează ce a încărcat selecția sa Maven.

Shop deține [fluxul cumpărării](../atf-shop/README.md#shop-execution-receipt). Catalogul de rezultate arată cum [verifici recepția execuției Shop cerute](../docs/testing/Results.md#match-original-shop-run), inclusiv JAR-ul observat în acea rulare.

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/main/java/com/atf/reporting/ReportRun.java) | Mapează comparațiile și acțiunile checkpoint-urilor în renderer-ul publicat |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/architecture/Architecture.md) | Compoziția modulelor și ciclul de viață |

- `ReportRun.REPORT_FILE_NAME` stabilește numele `extent-report.html`. `config/atf.yaml` expune aceeași valoare pentru revizie.
- Când se schimbă contractul raportului, actualizează dovada adaptorului și ghidul artefactului în aceeași revizie.

## Verificare


[Limitele de calificare](../docs/testing/Performance.md#qualification-limits) explică timpul de închidere Extent.
[Regula selecției](../atf-governance/src/main/java/com/atf/governance/review/selection/SelectionEvidenceRules.java) stabilește plafonul pentru întreaga selecție.

<details>
<summary><strong>Rulează responsabilul cu dependențele necesare din reactor</strong></summary>

```powershell
mvn -B -ntp -pl atf-reporting -am test
```

Vezi [Testare](../docs/testing/README.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Grupul Maven local este com.atf; coordonata renderer-ului partajat este atf.api:atf-reporting. Numele asemănătoare nu înseamnă cod copiat.

Acțiunile înregistrează încheierea; validatorii decid acceptanța business. Testele de componentă inspectează HTML-ul original și resping etichetele lipsă, dovezile așteptat/observat alterate sau numele generic al raportului.
