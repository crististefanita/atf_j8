# Calificarea Practice Shop

Cele șase metode JUnit au fost executate pe fiecare motor real. Fiecare legătură deschide HTML-ul original; audit.json și native-results.xml din același director păstrează comparațiile și identitatea execuției.

| Scenariu | Playwright | Selenium |
|---|---|---|
| Identitatea catalogului | [HTML](playwright/CatalogUiIT/extent-report.html) | [HTML](selenium/CatalogUiIT/extent-report.html) |
| Vizitator · UI + API | [HTML](playwright/ShopPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopPurchaseUiIT/extent-report.html) |
| Vizitator · doar UI | [HTML](playwright/ShopUiOnlyPurchaseUiIT/extent-report.html) | [HTML](selenium/ShopUiOnlyPurchaseUiIT/extent-report.html) |
| Vizitator · un checkpoint UI | [HTML](playwright/ShopSingleFlowUiIT/extent-report.html) | [HTML](selenium/ShopSingleFlowUiIT/extent-report.html) |
| Client nou · UI + API | [HTML](playwright/ShopNewAccountUiIT/extent-report.html) | [HTML](selenium/ShopNewAccountUiIT/extent-report.html) |
| Client existent · UI + API | [HTML](playwright/ShopAuthenticatedUiIT/extent-report.html) | [HTML](selenium/ShopAuthenticatedUiIT/extent-report.html) |

În Tests, deschide scenariul și nodurile THEN. Compară Expected, Actual și Result; deschide secvența de acțiuni, captura și schimburile API din același checkpoint.

Revizia la 1100 px este parțială: tabelul Actions al bibliotecii publicate are încă scroll intern. Verdictul funcțional și calitatea randării sunt concluzii distincte. Demo-ul public poate reseta datele; aceste rezultate descriu execuția păstrată.

[Manifest](release.json), [revizie de randare](render-review.json), [perechea documentației](documentation-parity.json) și [evaluare citată](quality-review.json) delimitează dovezile.

Bugetul UI al execuției Playwright este 60 s, ca suprascriere explicită; Selenium folosește valoarea implicită de 20 s. [Execuția Playwright](playwright/execution.json) și [execuția Selenium](selenium/execution.json) păstrează commit-urile efective; proprietățile XML native păstrează configurația aplicată.

[Verificarea componentelor și guvernanței](verification/README.md) este separată de acceptanța aplicației.
