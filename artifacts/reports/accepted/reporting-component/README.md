# Raport acceptat de componentă

`extent-report.html` este un snapshot păstrat, produs de `ReportAdapterTest`.
Demonstrează doar contractul consumatorului: inițializarea `GIVEN`, acțiunile
`WHEN`, checkpoint-urile `THEN` cu așteptat/observat și verdictul Extent final.

Nu este un scenariu nou al aplicației și nu este acceptanță în browser. Testul
folosește un port de componentă înregistrat și JAR-ul publicat
`atf.api:atf-reporting:1.0.0-j27`. Testul sursă, dovada nativă și inspecția
independentă a artefactului rămân autoritatea; acest HTML este o copie lizibilă.

Referințele autoritare sunt [testul de componentă](../../../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java)
și [contractul de raportare](../../../../docs/Reporting.md). O dovadă nativă
Surefire este produsă sub `target` în timpul verificării; nu este încorporată în
acest snapshot.

[Dovada de verificare](verification.json) leagă octeții HTML-ului și ai testului
sursă de rezultatele componentei Jupiter. Guvernanța respinge hash-urile învechite.
Snapshot-ul a fost regenerat cu Reporting 1.0.0-j27 la 2026-12-01.
