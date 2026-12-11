package dk.zentoc;

// Laver en stilling om til et tal og tilbage igen, så vi kan bruge arrays i stedet for HashMaps.
// indeks = permutation * 729 + orientering, altså 0 til 3.674.159
public final class Coordinates {
    public static final int N_PERM = 5040;  // 7! (matematiklæreren ville være stolt)
    public static final int N_ORI = 729;    // 3^6
    public static final int N_STATES = N_PERM * N_ORI; // 3.674.160, det er mange terninger

    // DBL (nr. 6) flytter sig aldrig, fordi vi kun drejer R, U og F.
    // DBL er lidt ligesom mig en mandag morgen. så vi holder den fast og nøjes med de 7 andre
    private static final int[] MOVABLE = {0, 1, 2, 3, 4, 5, 7};
    private static final int[] FACTORIAL = {1, 1, 2, 6, 24, 120, 720, 5040};

    private Coordinates() {}

    // DRB hedder 7, men vi vil gerne have tallene 0..6, så den får lov at låne DBL's plads
    private static int pieceIndex(int piece) {
        return piece == CubeState.DRB ? 6 : piece;
    }

    private static int pieceFromIndex(int idx) {
        return idx == 6 ? CubeState.DRB : idx;
    }

    // permutation -> tal mellem 0 og 5039 (Lehmer-kode)
    // for hvert hjørne tæller vi hvor mange mindre tal der står til højre for det
    public static int permCoord(CubeState s) {
        int[] a = new int[7];
        for (int k = 0; k < 7; k++) {
            a[k] = pieceIndex(s.cp[MOVABLE[k]]);
        }
        int rank = 0;
        for (int k = 0; k < 7; k++) {
            int smaller = 0;
            for (int j = k + 1; j < 7; j++) {
                if (a[j] < a[k]) {
                    smaller++;
                }
            }
            rank += smaller * FACTORIAL[6 - k];
        }
        return rank;
    }

    // og baglæns igen. tog mig tre forsøg at få den rigtig, nu rører ingen den
    public static CubeState fromPerm(int rank) {
        boolean[] used = new boolean[7];
        int[] cp = new int[8];
        cp[CubeState.DBL] = CubeState.DBL;
        for (int k = 0; k < 7; k++) {
            int smaller = rank / FACTORIAL[6 - k];
            rank %= FACTORIAL[6 - k];
            int idx = -1;
            for (int v = 0; v < 7; v++) {
                if (!used[v]) {
                    if (smaller == 0) {
                        idx = v;
                        break;
                    }
                    smaller--;
                }
            }
            used[idx] = true;
            cp[MOVABLE[k]] = pieceFromIndex(idx);
        }
        return new CubeState(cp, new int[8]);
    }

    // orientering -> tal i base 3. kun de første 6 hjørner tæller med:
    // DBL er altid 0, og DRB er givet af de andre fordi summen skal være 0 mod 3
    public static int oriCoord(CubeState s) {
        int c = 0;
        for (int i = 0; i < 6; i++) {
            c = c * 3 + s.co[i];
        }
        return c;
    }

    public static CubeState fromOri(int c) {
        int[] co = new int[8];
        int sum = 0;
        for (int i = 5; i >= 0; i--) {
            co[i] = c % 3;
            sum += co[i];
            c /= 3;
        }
        // DRB tager det der mangler. ligesom den sidste der kommer til fællesspisning og får resterne
        co[CubeState.DRB] = (3 - sum % 3) % 3;
        return new CubeState(new int[]{0, 1, 2, 3, 4, 5, 6, 7}, co);
    }

    public static int index(CubeState s) {
        return permCoord(s) * N_ORI + oriCoord(s);
    }

    public static CubeState fromIndex(int index) {
        CubeState p = fromPerm(index / N_ORI);
        CubeState o = fromOri(index % N_ORI);
        int[] co = new int[8];
        System.arraycopy(o.co, 0, co, 0, 8);
        return new CubeState(p.cp.clone(), co);
    }
}
