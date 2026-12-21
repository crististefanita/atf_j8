# Guvernanță

## Pe scurt

Alege ghidul care deține regula sau verificarea căutată.

Schimbările testelor pentru reactorul GAT, Practice Shop, Selenium și Playwright, alături de dovezile native, aparțin proiectului. Producătorul întreține [bibliotecile comune](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) și [registrul lor de teste](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

- [Biblioteca de guvernanță — distribuire și acceptanță](ATF_Governance_Library.md)
- [Calitatea codului Java](Code_Quality.md)
- [Guvernanță constructivă](Governance.md)

[Indexul părinte](../README.md).

## Schimbări de teste protejate

Consultă [registrul schimbărilor de teste](ATF_Test_Changes_Baseline.md) pentru revizia unei modificări protejate.
[Poarta nativă](../../atf-governance/src/test/java/com/atf/governance/ProtectedTestChangesIT.java) verifică aprobarea responsabilului față de căile modificate în Git.

## Verificări specifice proiectului

- [ApplicationAlignmentTest](../../atf-governance/src/test/java/com/atf/governance/application/ApplicationAlignmentTest.java) — aceleași scenarii Practice Shop pe Selenium și Playwright.
- [EvidenceAdmissionTest](../../atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java) — identitatea execuțiilor native și dovezile browserelor.
- [JavaGovernanceTest](../../atf-governance/src/test/java/com/atf/governance/JavaGovernanceTest.java) aplică pragul publicat de opt fișiere pe pachet pentru pachetele proprii de producție și de test din fiecare modul al reactorului.
