# God's Number for 2x2x2-terningen
Dette er til SOP 3.g HTX Mat/Prog nedenfor er  hordan man kører det desuden er der en "fil liste tabel" som står i Bilag i pdf'en der er bare gengivet her, fordi føler det giver mening at havde her. Den er både til linux/windows fordi ja det er java sjovt nok, på en god dag kan der være noget lærerigt, det er faktisk ik det værste kode jeg nogensinde har skrevet, men sådan det er heller ik det bedste, ingen docs i koden(en masse sådan semi forklarende //'s kan findes de fleste steder dog) så held og lykke hvis der er nogle derude der overvejer at skrive i SOP med samme emne. Resten af readme er skrevet formalia prosa agtig som opgaven i sig selv er nyd det :)  

Programmet beskriver 2x2x2-terningen som en permutationsgruppe og finder det største antal træk, der skal til for at løse den (God's Number = 11 i halvdrejningsmetrikken). Det bruger en fuld BFS gennem alle 3.674.160 stillinger, Kociembas tofasemetode med undergruppen H = ⟨U, R2, F2⟩ og en præcis sideklassemetode.

Kræver Java 21 eller nyere og Maven.

## Filer

| Fil | Indhold |
|---|---|
| `Move.java` | De 9 træk og frembringerne for fase 2 |
| `CubeState.java` | En stilling som gruppeelement (σ, o) og gruppeoperationen |
| `Coordinates.java` | Permutations- og orienteringskoordinat, indeks 0–3.674.159 |
| `MoveTables.java` | Træktabeller for permutation og orientering |
| `BfsSolver.java` | Fuld BFS og optimal løsning |
| `CosetSolver.java` | Tofasemetoden med sideklasser |
| `CosetExact.java` | Den præcise sideklassemetode |
| `JmhBenchmarks.java` | Tidtagning med JMH |
| `Main.java` | Eksperimenterne E1–E6, skriver CSV-filer |

## 1. Tidtagning med JMH

Kør fra mappen med `pom.xml`:

```
mvn compile dependency:build-classpath -Dmdep.outputFile=cp.txt
```

macOS/Linux:

```
java -cp "target/classes:$(cat cp.txt)" org.openjdk.jmh.Main -rf csv -rff results/jmh.csv
```

Windows (PowerShell):

```
java -cp "target/classes;$(Get-Content cp.txt)" org.openjdk.jmh.Main -rf csv -rff results/jmh.csv
```

Det tager ca. 7 minutter.

## 2. Eksperimenterne E1–E6

```
java -Xmx3g -cp target/classes dk.zentoc.Main
```

Programmet skriver ikke noget i terminalen. Alle resultater gemmes som CSV-filer i `results/`. `Main` læser `results/jmh.csv` og skriver tiderne til `timing.csv`. Hvis den præcise sideklassemetode ikke giver samme fordeling af afstande som BFS, stopper programmet med en fejl.
