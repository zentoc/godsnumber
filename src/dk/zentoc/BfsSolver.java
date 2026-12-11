package dk.zentoc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Den rå metode: BFS gennem ALLE 3.674.160 stillinger fra den løste terning.
// det lyder voldsomt men tager ca. et sekund. computere er vilde
public final class BfsSolver {

    public record Result(int[] dist, long[] countPerDepth, int maxDepth, long visited, long edgesExamined) {}

    private BfsSolver() {}

    public static Result run(MoveTables tables) {
        int n = Coordinates.N_STATES;
        int moves = tables.moves.length;

        // dist[i] = mindste antal træk for at løse stilling i. -1 = ikke fundet endnu
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        // ja, ArrayDeque<Integer> autoboxer alt. nej, jeg gider ikke skrive min egen int-kø
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        long edges = 0;
        long visited = 1;
        int last = 0;

        dist[0] = 0;   // indeks 0 = løst terning
        queue.add(0);

        while (!queue.isEmpty()) {
            int s = queue.poll();
            last = s;
            int p = s / Coordinates.N_ORI;
            int o = s % Coordinates.N_ORI;
            for (int m = 0; m < moves; m++) {
                int next = tables.permMove[p][m] * Coordinates.N_ORI + tables.oriMove[o][m];
                edges++;
                if (dist[next] == -1) {
                    dist[next] = dist[s] + 1;
                    queue.add(next);
                    visited++;
                }
            }
        }

        // BFS tager lagene i rækkefølge, så den sidste vi poppede ligger i det dybeste lag.
        // det er God's Number. spoiler: det er 11
        int maxDepth = dist[last];
        long[] count = new long[maxDepth + 1];
        for (int i = 0; i < n; i++) {
            if (dist[i] >= 0) {
                count[dist[i]]++;
            }
        }
        return new Result(dist, count, maxDepth, visited, edges);
    }

    // optimal løsning: gå hele tiden til en nabo der er ét træk tættere på løst.
    // grådig, men fordi dist-tabellen er præcis, er den også optimal. gratis optimalitet, tak BFS
    public static List<Move> optimalSolution(int index, Result bfs, MoveTables tables) {
        List<Move> solution = new ArrayList<>();
        int s = index;
        while (bfs.dist()[s] > 0) {
            boolean found = false;
            for (int m = 0; m < tables.moves.length; m++) {
                int next = tables.next(s, m);
                if (bfs.dist()[next] == bfs.dist()[s] - 1) {
                    solution.add(tables.moves[m]);
                    s = next;
                    found = true;
                    break;
                }
            }
            if (!found) {
                // hvis vi kommer herind har jeg brudt matematikken, og så hører I om det i nyhederne
                throw new IllegalStateException("Ingen nabo med mindre afstand fra " + s);
            }
        }
        return solution;
    }
}
