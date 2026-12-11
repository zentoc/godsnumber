package dk.zentoc;

// Den præcise sideklassemetode. Det her er den svære fil, sæt kaffe over.
// For hver af de 729 sideklasser finder vi ud af hvor mange træk der skal til
// for at løse ALLE 5040 stillinger i den. den største af dem er God's Number.
// Main tjekker bagefter at fordelingen er præcis den samme som BFS, så vi ved det virker
public final class CosetExact {
    private final MoveTables all;
    private final MoveTables inH;
    private final int[] dist1;
    private final int[] face;
    private final boolean[] outsideH;

    public final int[] maxDist = new int[Coordinates.N_ORI];
    public final long[] countPerDepth = new long[20];  // 20 er rigeligt, God's Number er 11
    public long nodes;

    private boolean[] reached;  // hvilke permutationer i sideklassen vi har nået
    private int count;

    public CosetExact(CosetSolver cs) {
        all = cs.phase1Tables;
        inH = cs.phase2Tables;
        dist1 = cs.dist1;
        face = new int[all.moves.length];
        outsideH = new boolean[all.moves.length];
        for (int m = 0; m < all.moves.length; m++) {
            face[m] = all.moves[m].face;
            // R, R', F og F' er de eneste træk der ikke ligger i H
            outsideH[m] = face[m] != 1 && all.moves[m].turns != 2;
        }
    }

    public int run() {
        int godsNumber = 0;
        for (int o = 0; o < Coordinates.N_ORI; o++) {
            reached = new boolean[Coordinates.N_PERM];
            count = 0;
            int d = 0;
            if (o == 0) {
                mark(0);  // den løste terning, 0 træk
            }
            countPerDepth[0] += count;
            // bliv ved med en dybde mere indtil hele sideklassen er fundet
            while (count < Coordinates.N_PERM) {
                d++;
                int before = count;
                expandInH();
                search(0, o, d, -1);
                countPerDepth[d] += count - before;
            }
            maxDist[o] = d;
            godsNumber = Math.max(godsNumber, d);
        }
        return godsNumber;
    }

    // alt vi nåede med d-1 træk kan vi også nå med d træk ved at slutte med et H-træk.
    // det er det smarte: de følger behøver vi slet ikke søge efter.
    // old er en kopi, ellers tager vi flere H-træk i samme lag og tæller forkert. hvordan jeg ved det? lad os bare sige jeg ved det
    private void expandInH() {
        boolean[] old = reached.clone();
        for (int p = 0; p < Coordinates.N_PERM; p++) {
            if (old[p]) {
                for (int m = 0; m < inH.moves.length; m++) {
                    mark(inH.permMove[p][m]);
                }
            }
        }
    }

    private void mark(int p) {
        if (!reached[p]) {
            reached[p] = true;
            count++;
        }
    }

    // dybdesøgning efter følger på præcis `left` træk der lander i H.
    // tre måder at skære grene væk på, ellers sidder vi her til jul:
    //  1) aldrig to træk på samme side i træk (R R er bare R2, det tæller vi allerede)
    //  2) sidste træk skal være uden for H, resten klarer expandInH
    //  3) hvis orienteringen ikke kan nå at blive 0 på de træk der er tilbage, så stop
    private void search(int p, int o, int left, int lastFace) {
        nodes++;
        if (left == 0) {
            mark(p);
            return;
        }
        int[] oNext = all.oriMove[o];
        int[] pNext = all.permMove[p];
        for (int m = 0; m < oNext.length; m++) {
            if (face[m] == lastFace) {
                continue;
            }
            if (left == 1 && !outsideH[m]) {
                continue;
            }
            int o2 = oNext[m];
            if (dist1[o2] > left - 1) {
                continue;
            }
            search(pNext[m], o2, left - 1, face[m]);
        }
    }
}
