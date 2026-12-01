# Rapoarte selectate

Directorul local current conține numai copii calificate, selectate din rulări
izolate în browser. Păstrează Playwright și Selenium în subdirectoare separate,
cu dovada execuției native. Fiecare artefact Extent păstrat se numește
`extent-report.html`; raportul unui motor nu îl dovedește pe celălalt.

Citește [responsabilitatea artefactelor](../README.md) înaintea publicării.
Păstrează rapoartele existente până la verificarea înlocuitorului; nu suprascrie
un raport deschis ca pas intermediar de compilare.

[Raportul de componentă păstrat](accepted/reporting-component/extent-report.html)
este o dovadă lizibilă a contractului adaptorului, nu acceptanță a aplicației.
Testul sursă și dovada nativă rămân autoritatea.

Acceptanța JUnit curentă este păstrată separat pentru [Playwright](accepted/playwright/README.md)
și [Selenium](accepted/selenium/README.md). Fiecare pachet conține HTML-ul Extent
original, XML-ul nativ și o dovadă legată de sursă. Ambele au rulat aceeași
metodă existentă de catalog cu patru comparații; inițializarea lentă rămâne
vizibilă în timpii nativi și nu devine o afirmație de acceptanță a performanței.
