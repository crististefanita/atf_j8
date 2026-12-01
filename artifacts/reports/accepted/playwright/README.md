# Raport playwright acceptat

Scenariul existent de catalog a trecut prin JUnit Jupiter la 2026-12-01.
A rulat într-un browser desktop real headless, cu patru comparații business.

Durata nativă observată este 59.975 s, incluzând costurile lifecycle-ului. Timpii
fazelor separă inițializarea, corpul și închiderea; măsoară domenii diferite față
de suita nativă și nu constituie un benchmark de performanță.

| Dovadă | Semnificație |
|---|---|
| [Raport Extent](extent-report.html) | Inițializare, acțiuni, checkpoint-uri așteptat/observat, PNG-uri și verdict final |
| [Rezultat nativ](native-results.xml) | O metodă existentă trecută, fără eroare sau omitere |
| [Dovada verificării](verification.json) | Runner, motor, hash-urile sursei/raportului, durata observată și limita |

[Metoda sursă](../../../../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java)
este comună furnizorilor. Raportul aparține motorului playwright; durata inițializării
și execuției este păstrată fără a pretinde un benchmark de performanță.

Chitanța leagă sursele runtime deținute, precum și testul și artefactele.
Revizia MCP la 1100 px a găsit scroll intern în tabelul Actions din renderer-ul
partajat. Acceptanța funcțională nu închide F-035 din
[feedback](../../../../docs/feedback/README.md).

Inventarul din chitanță urmează politica responsabililor selectați din
[guvernanță](../../../../docs/Governance.md). Extinderea metadatelor a verificat
identitatea octeților cu baza sursă înregistrată; HTML/XML originale și data
execuției nu au fost înlocuite printr-o afirmație de acceptanță nouă.
