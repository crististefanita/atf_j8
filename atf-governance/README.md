# Governance

Limitele sursei, hash-urile artefactelor fizice și documentația lizibilă sunt verificate prin controale negative independente și indicații de reparare.

```mermaid
flowchart LR
    Source["Intrări proprii"] --> Rules["Reguli de delimitare"]
    Rules --> Finding["Diagnostic + indicație"]
    Finding --> Proof["Reparare verificată"]
```

<details>
<summary>Legendă — responsabilitate și dovezi</summary>

Săgețile descriu apelurile sau dovezile acestui responsabil. Verificările native ale componentelor protejează contractul local; acceptanța în browser real este selectată separat.

</details>

## Responsabilitate

| Sursă | Rol |
|---|---|
| [Punct de intrare](src/test/java/com/atf/governance/ProjectGovernanceTest.java) | Respinge deriva surselor, dependențelor și documentelor cu indicații de reparare |
| src/test | Verificări private ale componentelor și controale negative |
| [Arhitectură](../docs/Architecture.md) | Compoziția modulelor și ciclul de viață |

## Verificare

<details>
<summary>Rulează responsabilul cu dependențele necesare din reactor</summary>

```powershell
mvn -B -ntp -pl atf-governance -am test
```

Vezi [Testare](../docs/Testing.md) pentru selecția browser-ului, inițializare și dovezi.

</details>

Păstrează runtime-ul în main și verificarea privată în test. Configurarea este capturată înaintea achiziției resurselor.
