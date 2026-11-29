# Responsabilitatea artefactelor

Rezultatul generat aparține rulării izolate. Păstrează împreună XML-ul Surefire
nativ, starea procesului, identitatea sursei și raportul final când califici o rulare.

| Zonă | Responsabilitate |
|---|---|
| runs | Rezultat de lucru unic, ignorat de Git |
| reports/current | Rapoarte de browser selectate și verificate, publicate local |
| Dosar extern de revizuire | Eșecuri originale, acceptanță reparată și dovezi legate de sursă |

Publică raportul selectat după închiderea sesiunii, inspecția statică și verificarea
randării în browser. Numește HTML-ul păstrat `extent-report.html` și ține dovada
execuției alături de el. Copierea păstrează dovada, fără a executa din nou testele.
Renderer-ul încorporează resursele necesare; contextul capturilor și comparațiile
rămân în HTML-ul livrat.
