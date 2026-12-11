package dk.zentoc;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

// Her kører alle eksperimenterne, og resultaterne ryger ud som CSV i results/.
// Programmet siger ikke et ord i terminalen. Hvis det ikke crasher, gik det godt
public final class Main {
    public static void main(String[] args) throws IOException {
        Path out = Path.of(args.length > 0 ? args[0] : "results");
        Files.createDirectories(out);
        // ellers skriver Java 3,14 i stedet for 3.14 på en dansk computer, og så er CSV'en ødelagt
        Locale.setDefault(Locale.ROOT);

        // ordenen af nogle udvalgte elementer. RUR'U' er "sexy move" for dem der cuber
        String[][] words = {{"R"}, {"R2"}, {"R", "U"}, {"R", "U'"}, {"R", "U", "F"}, {"R", "U2"}, {"R", "U", "R'", "U'"}};
        try (PrintWriter w = csv(out, "orders.csv")) {
            w.println("element,orden");
            for (String[] word : words) {
                CubeState g = CubeState.solved();
                for (String t : word) {
                    g = g.apply(parse(t));
                }
                String name = String.join("", word);
                w.println(name + "," + g.order());
            }
        }

        // den store BFS
        MoveTables tables = new MoveTables(Move.HTM);
        BfsSolver.Result bfs = BfsSolver.run(tables);
        writeDepths(out.resolve("depth_htm.csv"), bfs.countPerDepth(), 9, 6);

        int lowerBound = countingLowerBound(9, 6);

        // tofasemetoden: hvor mange sideklasser og H-elementer ligger på hver dybde
        CosetSolver coset = new CosetSolver();
        long nCosets = Arrays.stream(coset.cosetsPerDepth).sum();
        try (PrintWriter w = csv(out, "coset_phase1.csv")) {
            w.println("dybde,sideklasser");
            for (int d = 0; d < coset.cosetsPerDepth.length; d++) {
                w.println(d + "," + coset.cosetsPerDepth[d]);
            }
        }
        try (PrintWriter w = csv(out, "coset_phase2.csv")) {
            w.println("dybde,elementer");
            for (int d = 0; d < coset.phase2PerDepth.length; d++) {
                w.println(d + "," + coset.phase2PerDepth[d]);
            }
        }

        // løs ALLE 3,6 mio. stillinger med tofasemetoden og sammenlign med den optimale længde fra BFS.
        // excess = hvor mange træk tofase bruger for meget
        int maxTwoPhase = 0;
        long[] twoPhaseHist = new long[coset.d1 + coset.d2 + 1];
        long[] excessHist = new long[coset.d1 + coset.d2 + 1];
        for (int idx = 0; idx < Coordinates.N_STATES; idx++) {
            int len = coset.solve(idx).size();
            int opt = bfs.dist()[idx];
            twoPhaseHist[len]++;
            excessHist[len - opt]++;
            maxTwoPhase = Math.max(maxTwoPhase, len);
        }
        try (PrintWriter w = csv(out, "twophase.csv")) {
            w.println("traek,optimal_antal,tofase_antal");
            for (int d = 0; d < twoPhaseHist.length; d++) {
                long optCount = d < bfs.countPerDepth().length ? bfs.countPerDepth()[d] : 0;
                w.println(d + "," + optCount + "," + twoPhaseHist[d]);
            }
        }
        try (PrintWriter w = csv(out, "excess.csv")) {
            w.println("ekstra_traek,stillinger");
            for (int d = 0; d < excessHist.length; d++) {
                if (excessHist[d] > 0) {
                    w.println(d + "," + excessHist[d]);
                }
            }
        }

        // den præcise sideklassemetode skal give PRÆCIS samme fordeling som BFS. ellers stopper vi.
        // to helt forskellige metoder der giver samme tal = jeg sover godt om natten
        CosetExact exact = new CosetExact(coset);
        int exactGodsNumber = exact.run();
        long[] bfsLayers = bfs.countPerDepth();
        boolean sameAsBfs = Arrays.equals(Arrays.copyOf(exact.countPerDepth, bfsLayers.length), bfsLayers);
        if (!sameAsBfs) {
            throw new IllegalStateException("Den præcise sideklassemetode giver ikke samme fordeling som BFS");
        }
        int[] cosetsByMax = new int[exactGodsNumber + 1];
        for (int d : exact.maxDist) {
            cosetsByMax[d]++;
        }
        try (PrintWriter w = csv(out, "coset_exact.csv")) {
            w.println("stoerste_afstand,sideklasser");
            for (int d = 0; d < cosetsByMax.length; d++) {
                if (cosetsByMax[d] > 0) {
                    w.println(d + "," + cosetsByMax[d]);
                }
            }
        }

        // hvis JMH har kørt, laver vi dens CSV om til noget pænere med danske navne
        Path jmh = out.resolve("jmh.csv");
        if (Files.exists(jmh)) {
            String[][] names = {
                {"traektabeller", "Træktabeller"}, {"bfs", "BFS gennem alle stillinger"},
                {"tofaseTabeller", "Byg tofase-tabeller"}, {"tofaseLoes10000", "Tofase: løs 10.000"},
                {"bfsTabelLoes10000", "BFS-tabel: løs 10.000"},
                {"sideklasserPraecis", "Præcis sideklassemetode"}};
            List<String> lines = Files.readAllLines(jmh);
            try (PrintWriter w = csv(out, "timing.csv")) {
                w.println("maaling,gns_ms,fejl_ms,maalinger");
                for (String[] n : names) {
                    for (String line : lines) {
                        // regex fra helvede: split på komma, men kun når kommaet ikke står inde i "...".
                        // jeg forstod den i ca. fem minutter, og så var det slut
                        String[] f = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                        for (int i = 0; i < f.length; i++) {
                            // JMH skriver danske decimalkommaer fordi min Mac er dansk. tak for det
                            f[i] = f[i].replace("\"", "").replace(',', '.');
                        }
                        if (f.length >= 7 && f[0].endsWith("." + n[0])) {
                            double score = Double.parseDouble(f[4]);
                            double err = Double.parseDouble(f[5]);
                            w.printf(Locale.ROOT, "%s,%.3f,%.3f,%s%n", n[1], score, err, f[3]);
                        }
                    }
                }
            }
        }

        // opsummering: teori vs. målt. semikolon her, i modsætning til alle de andre filer. konsekvens er overvurderet
        try (PrintWriter w = csv(out, "summary.csv")) {
            w.println("stoerrelse;teori;maalt");
            w.println("|G| (sum af alle BFS-lag);7! * 3^6 = 3674160;" + bfs.visited());
            w.println("God's Number;mellem " + lowerBound + " og d1 + d2;" + bfs.maxDepth());
            w.println("|H|;7! = 5040;" + coset.phase2GroupOrder);
            w.println("Antal sideklasser [G:H];3674160 / 5040 = 729;" + nCosets);
            w.println("Lagrange [G:H] * |H|;3674160;" + nCosets * coset.phase2GroupOrder);
            w.println("Øvre grænse d1 + d2;>= God's Number;" + (coset.d1 + coset.d2));
            w.println("Længste tofaseløsning;<= d1 + d2;" + maxTwoPhase);
            w.println("God's Number med præcis sideklassemetode;= BFS;" + exactGodsNumber);
            w.println("Kanter undersøgt i BFS;9 * V = " + 9L * Coordinates.N_STATES + ";" + bfs.edgesExamined());
        }
    }

    private static Move parse(String notation) {
        for (Move m : Move.values()) {
            if (m.notation.equals(notation)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Ukendt træk: " + notation);
    }

    // tælleargumentet: 9 muligheder for første træk, derefter kun 6 (samme side to gange i træk er spild).
    // vi finder det mindste k hvor 1 + 9 + 9*6 + ... kan nå op på 3.674.160.
    // færre træk end det kan umuligt nå alle stillinger, så det er en nedre grænse for God's Number
    private static int countingLowerBound(int first, int branch) {
        long reachable = 1;
        long layer = first;
        int k = 0;
        while (reachable < Coordinates.N_STATES) {
            k++;
            reachable += layer;
            layer *= branch;
        }
        return k;
    }

    private static void writeDepths(Path file, long[] counts, int first, int branch) throws IOException {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            w.println("dybde,stillinger,kumuleret,tael_graense");
            long cumulative = 0;
            long bound = 1;
            for (int d = 0; d < counts.length; d++) {
                cumulative += counts[d];
                if (d == 1) {
                    bound = first;
                } else if (d > 1) {
                    bound *= branch;
                }
                w.println(d + "," + counts[d] + "," + cumulative + "," + bound);
            }
        }
    }

    private static PrintWriter csv(Path dir, String name) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(dir.resolve(name), StandardCharsets.UTF_8));
    }
}
