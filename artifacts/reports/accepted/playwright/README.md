# Raport playwright acceptat

Scenariul existent de catalog a trecut prin JUnit Jupiter la 2026-12-01.
A rulat într-un browser desktop real headless, cu patru comparații business.

| Dovadă | Semnificație |
|---|---|
| [Raport Extent](extent-report.html) | Inițializare, acțiuni, checkpoint-uri așteptat/observat, PNG-uri și verdict final |
| [Rezultat nativ](native-results.xml) | O metodă existentă trecută, fără eroare sau omitere |
| [Dovada verificării](verification.json) | Runner, motor, hash-urile sursei/raportului, durata observată și limita |

[Metoda sursă](../../../../atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java)
este comună furnizorilor. Raportul aparține motorului playwright; durata inițializării
și execuției este păstrată fără a pretinde un benchmark de performanță.
