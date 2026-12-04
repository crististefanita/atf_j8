# Observații API și pregătirea explicită a datelor

Acest modul reutilizabil deține JSON-ul limitat, redactarea, delimitarea începutului cererilor și un client HTTPS pentru pregătirea explicită a datelor. Nu deține rutele sau aserțiunile aplicației.

| Contract | Garanție | Limită |
|---|---|---|
| TrafficJournal | Origine exactă; schimburi imuabile redactate; retenție limitată | Doar observații pasive; nu trimite cereri |
| JsonEvidence | Respinge chei duplicate, conținut suplimentar și imbricare excesivă | Redactarea urmează câmpuri declarate, nu detectează orice secret |
| ApiClient | Un POST HTTPS explicit; fără redirecționări sau reîncercări automate | Pregătirea nu devine dovadă a unei cereri din browser |

Ambii furnizori completează același schimb neutru. Un răspuns întârziat al unei cereri începute înaintea delimitării rămâne în afara operației. Ferestrele pierdute sunt respinse, fără omiterea tăcută a dovezilor.

Doar jurnalul emitent poate finaliza tokenul unei cereri. Finalizarea are loc o singură dată, inclusiv după eliminarea schimbului sau a diagnosticului din istoricul limitat.

[Controalele de componentă](src/test/java/com/atf/api/ApiEvidenceTest.java) resping JSON invalid, destinații nesigure, ferestre expirate și câmpuri private expuse. [Responsabilitatea aplicației](../atf-shop/README.md) separă rutele business.
