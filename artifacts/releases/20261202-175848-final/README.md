# Release final — 20261202-175848-final

Aceleași șase scenarii existente ale aplicației au trecut pe ambele motoare reale de browser. Fiecare raport Extent original păstrează punctele de control, comparațiile așteptat/observat, acțiunile și capturile complete ale viewport-ului.

| Scenariu | Playwright | Selenium |
|---|---|---|
| Identitatea catalogului | [Extent](playwright/CatalogUiIT/extent-report.html) | [Extent](selenium/CatalogUiIT/extent-report.html) |
| Cumpărare cu un client existent | [Extent](playwright/ShopAuthenticatedUiIT/extent-report.html) | [Extent](selenium/ShopAuthenticatedUiIT/extent-report.html) |
| Cumpărare cu un client nou | [Extent](playwright/ShopNewAccountUiIT/extent-report.html) | [Extent](selenium/ShopNewAccountUiIT/extent-report.html) |
| Cumpărare ca vizitator cu dovezi UI/API | [Extent](playwright/ShopPurchaseUiIT/extent-report.html) | [Extent](selenium/ShopPurchaseUiIT/extent-report.html) |
| Flux UI consolidat | [Extent](playwright/ShopSingleFlowUiIT/extent-report.html) | [Extent](selenium/ShopSingleFlowUiIT/extent-report.html) |
| Cumpărare exclusiv UI | [Extent](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [Extent](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |

| Calificare | Acoperire |
|---|---|
| Componente și guvernanță | 161 de teste trecute pe ediție; fără eșecuri, erori sau teste omise |
| Aplicație | Șase metode nominale pe motor, din baza de execuție comisă |
| Randare | Fiecare raport revizuit în TAB MCP la 1100 px; toate comparațiile/acțiunile reconciliate |
| Documentație | Căi, fapte, comenzi și navigare EN/RO în pereche |

Execuția a folosit un buget explicit de observație UI de 60 de secunde. Valoarea implicită a proiectului rămâne documentată în configurație; disponibilitatea demo-ului public și bugetele de pornire rămân limite.

Este publicat doar acest lot final. XML-ul original, auditul JSON, sursele fixate, măsurătorile randării și recipisele de guvernanță rămân în directorul extern de dovezi. [Proprietatea catalogului](../../README.md) definește granița.
