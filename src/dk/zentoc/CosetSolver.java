package dk.zentoc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Kociembas tofasemetode, 2x2-udgaven.
// Fase 1: drej alle hjørner rigtigt (orientering = 0). så er vi inde i H = <U, R2, F2>.
// Fase 2: løs permutationen med kun U, U2, U', R2 og F2.
// G deles op i sideklasser af H. (jeg siger sideklasse og ikke coset, vi er i Danmark)
public final class CosetSolver {
    public final MoveTables phase1Tables;
    public final MoveTables phase2Tables;
    public final int[] dist1;   // afstand til orientering 0, for hver af de 729 orienteringer
    public final int[] dist2;   // afstand til løst inde i H, for hver af de 5040 permutationer
    public final int d1;
    public final int d2;
    public final int phase2GroupOrder;
    public final long[] cosetsPerDepth;
    public final long[] phase2PerDepth;

    public CosetSolver() {
        phase1Tables = new MoveTables(Move.HTM);
        phase2Tables = new MoveTables(Move.PHASE2);

        dist1 = bfsOnCoordinate(Coordinates.N_ORI, phase1Tables.oriMove);
        d1 = max(dist1);
        cosetsPerDepth = histogram(dist1, d1);

        dist2 = bfsOnCoordinate(Coordinates.N_PERM, phase2Tables.permMove);
        // tæl hvor mange permutationer U, R2, F2 kan nå. hvis det er 5040 er |H| = 7!
        // og så passer Lagrange: 729 * 5040 = 3.674.160. Lagrange var en stærk mand
        int reached = 0;
        for (int d : dist2) {
            if (d >= 0) {
                reached++;
            }
        }
        phase2GroupOrder = reached;
        d2 = max(dist2);
        phase2PerDepth = histogram(dist2, d2);
    }

    // samme BFS som i BfsSolver, bare på én koordinat ad gangen. copy paste er også en designbeslutning
    private static int[] bfsOnCoordinate(int size, int[][] table) {
        int[] dist = new int[size];
        Arrays.fill(dist, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        dist[0] = 0;
        queue.add(0);
        while (!queue.isEmpty()) {
            int c = queue.poll();
            for (int next : table[c]) {
                if (dist[next] == -1) {
                    dist[next] = dist[c] + 1;
                    queue.add(next);
                }
            }
        }
        return dist;
    }

    private static int max(int[] a) {
        int m = 0;
        for (int b : a) {
            m = Math.max(m, b);
        }
        return m;
    }

    private static long[] histogram(int[] dist, int maxDepth) {
        long[] h = new long[maxDepth + 1];
        for (int d : dist) {
            if (d >= 0) {
                h[d]++;
            }
        }
        return h;
    }

    // løser en stilling i to faser. hurtigt, men ikke optimalt: løsningen er højst d1 + d2 lang,
    // og det er tit flere træk end BFS skal bruge. (se excess.csv hvis du vil se hvor slemt det er)
    public List<Move> solve(int index) {
        List<Move> solution = new ArrayList<>();
        int p = index / Coordinates.N_ORI;
        int o = index % Coordinates.N_ORI;

        // fase 1: tag første træk der bringer os tættere på orientering 0
        while (dist1[o] > 0) {
            int chosen = -1;
            for (int m = 0; m < phase1Tables.moves.length; m++) {
                if (dist1[phase1Tables.oriMove[o][m]] == dist1[o] - 1) {
                    chosen = m;
                    break;
                }
            }
            solution.add(phase1Tables.moves[chosen]);
            p = phase1Tables.permMove[p][chosen];
            o = phase1Tables.oriMove[o][chosen];
        }

        // burde aldrig ske hvis |H| = 5040, men hellere en exception end et forkert resultat
        if (dist2[p] < 0) {
            throw new IllegalStateException("Stillingen er i H, men ikke i <U, R2, F2>: perm=" + p);
        }
        // fase 2: samme trick, nu kun med H-træk
        while (dist2[p] > 0) {
            int chosen = -1;
            for (int m = 0; m < phase2Tables.moves.length; m++) {
                if (dist2[phase2Tables.permMove[p][m]] == dist2[p] - 1) {
                    chosen = m;
                    break;
                }
            }
            solution.add(phase2Tables.moves[chosen]);
            p = phase2Tables.permMove[p][chosen];
        }
        return solution;
    }
}
