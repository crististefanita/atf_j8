# Verificarea componentelor și guvernanței

XML-ul nativ din en și ro aparține verificării implicite a reactorului. Aceste
controale verifică modulele framework-ului și documentația; nu reprezintă execuții
suplimentare ale aplicației.

| Dovadă | Responsabil | Limita verificării |
|---|---|---|
| [Rezumatul reactorului](results.json) | Componentele și guvernanța consumatorului | Comenzi, numere native și coduri de ieșire pentru fiecare ediție |
| [Calificarea bibliotecii](../library-qualification.json) | Producătorul Reporting publicat | Controale native și algoritmice finite distincte; fără verdict de aplicație |
| [Calificarea aplicației](../README.md) | Șase scenarii existente pe fiecare motor real | HTML original, audit sursă și invocare nativă exactă |

HTML-ul din directoarele reporting reprezintă dovezi de componentă controlate.
Probele intenționat respinse verifică refuzul și responsabilitatea erorii; nu
reprezintă execuții eșuate sau simulate ale aplicației. Capturile randării leagă
rapoartele originale selectate, iar notele orientative nu înlocuiesc verdictele native.
