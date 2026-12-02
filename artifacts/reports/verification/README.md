# Verificarea framework-ului

| Domeniu | Dovadă | Limită |
|---|---|---|
| Framework curent | [Rezumat nativ](framework/results.json) | Controale noi de componentă și guvernanță pentru ambele ediții |
| Pachet RAG curat | [Calificarea modulului](rag-packaging/results.json) | Aceleași șaisprezece controale de componentă după curățare; politica retrasă a aplicației lipsește din rezultatul reutilizabil |
| Admitere finală | en și ro native-results.xml și verification.log | Controale după asamblarea pachetului de revizie |
| Aplicație păstrată | [Release original](../../releases/20261202-actions-fit/README.md) | Execuțiile existente pe ambele motoare; intrări executabile neschimbate și HTML original |

Revizia curentă evaluează o implementare nouă a politicii. Refolosește dovezile
calificate ale aplicației numai după potrivirea tuturor hash-urilor executabile.
Nu declară o execuție nouă a aplicației. Rapoartele de componentă controlate din
framework sunt distincte de rapoartele aplicației.
