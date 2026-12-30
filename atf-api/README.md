# Observații API și pregătirea explicită a datelor

Acest modul reutilizabil deține JSON-ul limitat, redactarea, delimitarea începutului cererilor și un client HTTPS pentru pregătirea explicită a datelor. Nu deține rutele sau aserțiunile aplicației.

| Contract | Garanție | Limită |
|---|---|---|
| TrafficJournal | Origine exactă; schimburi imuabile redactate; retenție limitată | Doar observații pasive; nu trimite cereri |
| JsonEvidence | Respinge chei duplicate, conținut suplimentar și imbricare excesivă | Redactarea urmează câmpuri declarate, nu detectează orice secret |
| ApiClient | Un POST HTTPS explicit cu termen până la citirea corpului | Corpul răspunsului este limitat la `262144` octeți |

Ambele adaptoare folosesc [profilul Chromium](src/main/java/com/atf/api/ChromiumNetwork.java) pentru evenimente și limitele bufferului. Jurnalul leagă observațiile de cererea originală.

Ambii furnizori completează același schimb neutru. Un răspuns întârziat al unei cereri începute înaintea delimitării rămâne în afara operației. Ferestrele pierdute sunt respinse, fără omiterea tăcută a dovezilor.

Doar jurnalul emitent poate finaliza tokenul unei cereri. Finalizarea are loc o singură dată, inclusiv după eliminarea schimbului sau a diagnosticului din istoricul limitat.

Când sunt 256 de cereri în așteptare, următoarea cerere eligibilă înregistrează `pending-capture-overflow` și este respinsă înainte de adăugare. Cererile în curs se pot finaliza și pot elibera locuri.

Bugetul HTTPS începe înainte de expediere și acoperă întregul corp al răspunsului. La expirare, clientul solicită anularea transportului, iar rezultatul POST-ului poate rămâne incert.

Clientul nu urmează redirecționările și nu repetă operația. POST-ul de pregătire rămâne separat de dovezile din browser.

[Verificările de componentă HTTPS](src/test/java/com/atf/api/ApiClientTest.java) folosesc o conexiune TLS locală pentru a verifica un corp blocat, limita de octeți și recepția unui singur POST.

[Controalele de componentă](src/test/java/com/atf/api/ApiEvidenceTest.java) resping JSON invalid, destinații nesigure, ferestre expirate și câmpuri private expuse. [Responsabilitatea aplicației](../atf-shop/README.md) separă rutele business.
