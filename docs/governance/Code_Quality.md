# Calitatea codului Java

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    Source["Sursă revizuită"] -->|selectează| Audit["Analizoare native"]
    Profile["Reguli comune"] -->|configurează| Audit
    Audit -->|păstrează| Evidence["Rapoarte originale"]
    Evidence -->|localizează| Repair["Remediere punctuală"]
    Repair -->|verifică| Tests["Teste de contract"]
```

<details>
<summary><strong>Legendă — constatare și verificare</strong></summary>

- Analizoarele citesc sursa selectată pentru rulare.
- Fiecare raport original păstrează constatarea și locul ei.
- Cel mai apropiat test de contract existent verifică schimbarea de comportament.

</details>

<details>
<summary><strong>Referințe — reguli și rulare</strong></summary>

- [Profilul comun de analiză Java](https://github.com/crististefanita/atf_j0/blob/main/atf-governance-kit/toolkit/README.md#shared-configuration-for-java-analysis)
- [Analiza statică în ATF AI](https://github.com/crististefanita/ATF_AI/blob/main/docs/quality/Static_Analysis.md)
- [Lansatorul auditului nativ](../../scripts/Run-CodeQuality.ps1)

</details>

| Control | Ce citim |
|---|---|
| Checkstyle | Importuri, acolade, instrucțiuni pe linii și convenții de egalitate |
| PMD | Design, corectitudine, concurență, performanță și bune practici Java |
| CPD | Cod repetat, cu ambele poziții în sursă |
| SpotBugs | Constatări pe clasele compilate de producție și de test |

## Rulare și citire

<details>
<summary><strong>Rulează analizoarele Java</strong></summary>

Folosește un checkout curat cu JDK 21, Maven și PowerShell.

```powershell
pwsh -File scripts/Run-CodeQuality.ps1 -RunId quality-review
```

</details>

În `artifacts/runs/quality-review/summary.tsv` compari constatările pe modul și instrument. Pachetul păstrează XML-urile native, sursele analizate, jurnalul Maven și revizia sursei.

Citește `status.txt` pentru starea capturii și `maven.log` pentru diagnostic. CI respinge abaterile de la reguli, erorile analizoarelor, rapoartele lipsă și nepotrivirile cu sursa.

Verifică schimbarea de comportament cu cel mai apropiat test de contract existent. Pentru căile protejate, folosește [registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md#test-change-review).
