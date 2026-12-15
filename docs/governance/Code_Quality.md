# Calitatea codului Java

```mermaid
flowchart LR
    Source["Sursă revizuită"] -->|selectează| Audit["Analizoare native"]
    Profile["Profilul J0"] -->|configurează| Audit
    Audit -->|păstrează| Evidence["Rapoarte originale"]
    Evidence -->|localizează| Repair["Remediere punctuală"]
    Repair -->|verifică| Tests["Teste de contract existente"]
```

| Control | Ce citim |
| --- | --- |
| Checkstyle | Importuri, acolade, instrucțiuni pe linii și convenții de egalitate |
| PMD | Design, corectitudine, concurență, performanță și bune practici Java |
| CPD | Cod repetat, cu ambele poziții în sursă |
| SpotBugs | Constatări pe clasele compilate de producție și de test |

J0 furnizează [profilurile de reguli](https://github.com/crististefanita/atf_j0/blob/main_RO/atf-governance-kit/toolkit/README.md) și confruntă fiecare raport nativ cu inventarul sursei J8. Profilul Maven preia cele patru analizoare din [ATF AI](https://github.com/crististefanita/ATF_AI/blob/main_RO/docs/quality/Static_Analysis.md).

## Rulare și citire

Dintr-un checkout izolat și curat, cu JDK 21, Maven și PowerShell:

```powershell
pwsh -File scripts/Run-CodeQuality.ps1 -RunId quality-review
```

În `artifacts/runs/quality-review/summary.tsv` compari constatările pe modul și instrument. Pachetul cuprinde XML-urile originale, amprentele fișierelor Java analizate, jurnalul Maven și revizia sursei. `status.txt` marchează o captură completă. La eșec, citește `maven.log` și diagnosticul adaptorului.

Auditul respinge în CI abaterea de la profil, erorile analizoarelor, rapoartele lipsă și nepotrivirile cu sursa verificată. Constatările ghidează remedierea. Verifică schimbarea de comportament prin cel mai apropiat test de contract existent. Pentru căile protejate, folosește [registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md#test-change-review).
