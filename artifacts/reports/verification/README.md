# Verificarea framework-ului

| Domeniu | Dovadă | Limită |
|---|---|---|
| Framework reținut | [Rezumat nativ](framework/results.json) | Componente și guvernanță pentru baza sursei capturate |
| Guvernanță comună | [Calificare separată](governance-library/README.md) | Biblioteca încărcată, politica locală și identitățile native |
| Pachet RAG curat | [Calificarea modulului](rag-packaging/results.json) | Optsprezece controale RAG native; politica retrasă a aplicației lipsește din rezultatul reutilizabil |
| Admitere reținută | en și ro native-results.xml și verification.log | Controale după asamblarea pachetului de revizie |
| Aplicație publicată | [Calificarea curentă](../../releases/20261202-source-readability/README.md) | Șase metode Shop existente pe fiecare motor; HTML original, audit și identitate nativă |

Calificarea curentă a aplicației urmează reparării lizibilității declarațiilor Java.
Ghidul ei înregistrează bugetele de execuție și limitele reviziei. Capturile anterioare
își păstrează baza originală a sursei în [catalogul release-urilor](../../releases/README.md).

Controalele framework-ului nu certifică comportamentul publicat. Rapoartele lor
Extent originale de componentă rămân în framework, separat de rapoartele aplicației.
XML-urile native sunt păstrate o singură dată acolo; recepția pachetului curat trimite
la acele originale fără a le duplica.

[Auditul documentelor păstrat](retained-documentation-parity.json) conservă octeții legați de intrarea originală `documentation-parity.json` din admiterea anterioară. Toate celelalte fișiere legate rămân la căile lor originale.

## Admiterea sursei curente

[Recepția CLI](current-admission.json) leagă rezultatul [BLOCKED](../current-review.json) de manifestul și intrările actuale. [Admiterea anterioară](retained-admission.json) rămâne intactă; controalele componentei comune au propriul domeniu.

<details>
<summary>Comenzi — reproducerea reviziei fără execuție browser</summary>

```powershell
$ragNative = [xml](Get-Content atf-rag/target/surefire-reports/TEST-com.atf.rag.RagCliTest.xml -Raw)
$ragClasspath = ($ragNative.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
$currentRelease = (Get-Content artifacts/releases/index.json -Raw | ConvertFrom-Json).current
java -Xmx512m -cp $ragClasspath com.atf.rag.RagReview verify . "artifacts/releases/$currentRelease"
```

Rulează după calificarea nativă a responsabilului RAG. BLOCKED emite constatări structurate și cod de ieșire 1; nu schimbă manifestele sau octeții execuțiilor originale.

</details>
