# Verificarea framework-ului

| Domeniu | Dovadă | Limită |
|---|---|---|
| Framework curent | [Rezumat nativ](framework/results.json) | Controale noi de componentă și guvernanță pentru ambele ediții |
| Pachet RAG curat | [Calificarea modulului](rag-packaging/results.json) | Controale RAG native după curățare; politica retrasă a aplicației lipsește din rezultatul reutilizabil |
| Admitere finală | en și ro native-results.xml și verification.log | Controale după asamblarea pachetului de revizie |
| Aplicație păstrată | [Release original](../../releases/20261202-actions-fit/README.md) | Execuțiile existente pe ambele motoare; intrări executabile neschimbate și HTML original |

Revizia curentă evaluează o implementare nouă a politicii. Refolosește dovezile
calificate ale aplicației numai după potrivirea tuturor hash-urilor executabile.
Nu declară o execuție nouă a aplicației. Rapoartele de componentă controlate din
framework sunt distincte de rapoartele aplicației.

XML-urile native sunt păstrate o singură dată în framework. Recepția pachetului curat trimite la acele originale, fără copii duplicate.
