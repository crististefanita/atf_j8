# Verificarea framework-ului

| Domeniu | Dovadă | Limită |
|---|---|---|
| Framework curent | [Rezumat nativ](framework/results.json) | Componente și guvernanță noi pentru ambele ediții |
| Pachet RAG curat | [Calificarea modulului](rag-packaging/results.json) | Optsprezece controale RAG native; politica retrasă a aplicației lipsește din rezultatul reutilizabil |
| Admitere finală | en și ro native-results.xml și verification.log | Controale după asamblarea pachetului de revizie |
| Aplicație publicată | [Calificarea curentă](../../releases/20261202-source-readability/README.md) | Șase metode Shop existente pe fiecare motor; HTML original, audit și identitate nativă |

Calificarea curentă a aplicației urmează reparării lizibilității declarațiilor Java.
Ghidul ei înregistrează bugetele de execuție și limitele reviziei. Capturile anterioare
își păstrează baza originală a sursei în [catalogul release-urilor](../../releases/README.md).

Controalele framework-ului nu certifică comportamentul publicat. Rapoartele lor
Extent originale de componentă rămân în framework, separat de rapoartele aplicației.
XML-urile native sunt păstrate o singură dată acolo; recepția pachetului curat trimite
la acele originale fără a le duplica.
