# Guvernanță constructivă

Diagnosticarea identifică sursa responsabilă și o indicație de reparare. Un
fixture negativ trebuie să-și modifice efectiv subiectul; verificarea trecută
păstrează intrarea reparată și așteptarea independentă. Dovezile runtime completează inspecția sursei.

| Regulă | Limită protejată |
|---|---|
| PACKAGE-OWNER | Fiecare modul își păstrează familia de pachete |
| SDK-OWNER | SDK-urile browser-elor rămân în furnizori; renderer-ul în biblioteca binară |
| LIBRARY-SOURCE | Sursa Reporting este consumată, nu copiată |
| CODE-ENGLISH | Identificatori/comentarii în engleză, cu verificare limitată a caracterelor |
| Proveniența artefactului | Hash-urile JAR/POM fizice corespund publicării selectate |
| Scenariu neutru | Testele aplicației nu au ramuri după motor sau importuri SDK |
| DOC-COMMAND | Comenzile Maven sunt închise implicit; diagramele au legende |

Verificarea limbii detectează anumite caractere specifice românei în afara
literalelor de date; nu poate dovedi sensul englezesc al fiecărei propoziții.
Revizuirea umană deține claritatea, traducerile și adevărul explicațiilor.

Păstrează sursele și testele native Core/Reporting la responsabilii lor. Testele
locale de integrare TestNG observă ciclul acestui consumator și adoptarea exactă
a octeților; nu pretind o altă execuție a testelor producătorului.
