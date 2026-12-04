# Feedback activ

Doar lucrări rămase, ordonate P1, P2, P3. Responsabilul și criteriul verificabil
stabilesc când se elimină rândul. Contractele stabile aparțin
[guvernanței](../Governance.md).

Raportează defectele comune de admitere a surselor Java prin [contractul bibliotecii](../ATF_Governance_Library.md).

| ID | Prioritate | Responsabil | ToDo și criteriu de închidere |
|---|---|---|---|
| F-074 | P2 | [API](../../atf-api/README.md) | Respinge finalizările duplicate sau provenite din alt jurnal, inclusiv după evacuare. Verifică printr-un test de componentă că istoricul schimburilor și al diagnosticelor rămâne limitat și ordonat |
| F-075 | P2 | [API](../../atf-api/README.md) | Aplică termenul cererii și la citirea corpului răspunsului. Verifică expirarea la blocare, respectarea limitei de octeți și emiterea unei singure cereri |
| F-076 | P2 | [UI](../../atf-ui/README.md) | Aplică același termen verificărilor de stare și fiecărei citiri. O citire blocată și un succes întârziat trebuie să emită câte un eșec. Acțiunile UI se execută cel mult o dată |
| F-078 | P2 | [Guvernanță](../Governance.md) | Verifică în Extent comparațiile obligatorii pentru fiecare scenariu. Raportul trebuie respins dacă un caz își pierde comparațiile, chiar dacă titlurile și rezultatele trec |
| F-069 | P3 | [Adaptor de raportare](../../atf-reporting/README.md) | Corelează rapoartele Extent originale cu dovezile de execuție salvate. Verifică dacă raportul Selenium se închide în cel mult 60 de secunde. Trimite producătorului defectele de randare |
| F-077 | P3 | [RAG](../../atf-rag/README.md) | Indică fișierul cu UTF-8 invalid. Un test cu surse mixte trebuie să păstreze citările valide și să respingă sursele invalide selectate explicit |
