# Raport acceptat de componentă

`extent-report.html` este un snapshot păstrat, produs de `ReportAdapterTest`.
Demonstrează doar contractul consumatorului: inițializarea `GIVEN`, acțiunile
`WHEN`, checkpoint-urile `THEN` cu așteptat/observat și verdictul Extent final.

Nu este un scenariu nou al aplicației și nu este acceptanță în browser. Testul
folosește un port de componentă înregistrat și JAR-ul publicat
`atf.api:atf-reporting:1.0.0-j27`. Testul sursă, dovada nativă și inspecția
independentă a artefactului rămân autoritatea; acest HTML este o copie lizibilă.

Referințele autoritare sunt [testul de componentă](../../../../atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java)
și [contractul de raportare](../../../../docs/Reporting.md).
[XML-ul nativ](native-results.xml) original este păstrat lângă HTML-ul selectat.

[Dovada de verificare](verification.json) leagă HTML-ul, XML-ul nativ, testul și
sursele runtime deținute de rezultatele componentei Jupiter. Guvernanța respinge
hash-urile învechite. Închiderea reușită apare ca pas explicit de eliberare.
Snapshot-ul a fost regenerat cu Reporting 1.0.0-j27 la 2026-12-01.

Inventarul din chitanță urmează politica responsabililor selectați din
[guvernanță](../../../../docs/Governance.md). Extinderea metadatelor a verificat
identitatea octeților cu baza sursă înregistrată; HTML/XML originale și data
execuției nu au fost înlocuite printr-o afirmație de acceptanță nouă.
