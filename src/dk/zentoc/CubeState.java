package dk.zentoc;

import java.util.Arrays;
import java.util.List;

// En stilling på terningen = et gruppeelement (σ, o).
// cp[i] = hvilket hjørne der sidder på plads i
// co[i] = hvor meget det hjørne er drejet (0, 1 eller 2)
// 8 hjørner, ingen kanter, ingen centre. 2x2 er 3x3 for folk med en deadline
public final class CubeState {
    public static final int URF = 0, UFL = 1, ULB = 2, UBR = 3, DFR = 4, DLF = 5, DBL = 6, DRB = 7;
    public static final String[] CORNER_NAMES = {"URF", "UFL", "ULB", "UBR", "DFR", "DLF", "DBL", "DRB"};

    final int[] cp;
    final int[] co;

    // de tre grundtræk. samme tabeller som Kociemba bruger, så det er ikke mig der har fundet på dem.
    // jeg har dog tjekket dem på en rigtig terning, og min terning er enig
    private static final CubeState BASE_R = new CubeState(
            new int[]{DFR, UFL, ULB, URF, DRB, DLF, DBL, UBR},
            new int[]{2, 0, 0, 1, 1, 0, 0, 2});
    private static final CubeState BASE_U = new CubeState(
            new int[]{UBR, URF, UFL, ULB, DFR, DLF, DBL, DRB},
            new int[]{0, 0, 0, 0, 0, 0, 0, 0}); // U drejer ingen hjørner skævt, U er en god dreng
    private static final CubeState BASE_F = new CubeState(
            new int[]{UFL, DLF, ULB, UBR, URF, DFR, DBL, DRB},
            new int[]{1, 2, 0, 0, 2, 1, 0, 0});

    private static final CubeState[] MOVE_STATES = new CubeState[Move.values().length];

    // R2 = R*R og R' = R*R*R. så slipper jeg for at skrive 9 tabeller i hånden
    static {
        CubeState[] bases = {BASE_R, BASE_U, BASE_F};
        for (Move m : Move.values()) {
            CubeState s = solved();
            for (int t = 0; t < m.turns; t++) {
                s = s.multiply(bases[m.face]);
            }
            MOVE_STATES[m.ordinal()] = s;
        }
    }

    CubeState(int[] cp, int[] co) {
        this.cp = cp;
        this.co = co;
    }

    public static CubeState solved() {
        return new CubeState(new int[]{0, 1, 2, 3, 4, 5, 6, 7}, new int[8]);
    }

    public static CubeState of(Move m) {
        return MOVE_STATES[m.ordinal()];
    }

    // gruppeoperationen: først this, så b.
    // pas på rækkefølgen! jeg havde byttet om på cp[b.cp[i]] og b.cp[cp[i]] i en hel weekend.
    // gruppen er ikke kommutativ, hvem skulle have troet det (alle. alle skulle have troet det)
    public CubeState multiply(CubeState b) {
        int[] ncp = new int[8];
        int[] nco = new int[8];
        for (int i = 0; i < 8; i++) {
            ncp[i] = cp[b.cp[i]];
            nco[i] = (co[b.cp[i]] + b.co[i]) % 3;
        }
        return new CubeState(ncp, nco);
    }

    public CubeState apply(Move m) {
        return multiply(MOVE_STATES[m.ordinal()]);
    }

    public CubeState apply(List<Move> moves) {
        CubeState s = this;
        for (Move m : moves) {
            s = s.apply(m);
        }
        return s;
    }

    // inverst element: vend permutationen om og træk drejningen fra igen
    public CubeState inverse() {
        int[] icp = new int[8];
        int[] ico = new int[8];
        for (int i = 0; i < 8; i++) {
            icp[cp[i]] = i;
        }
        for (int i = 0; i < 8; i++) {
            ico[i] = (3 - co[icp[i]]) % 3;
        }
        return new CubeState(icp, ico);
    }

    public boolean isSolved() {
        return equals(solved());
    }

    // summen af drejninger er altid 0 mod 3 på en lovlig terning.
    // er den ikke det, har nogen pillet et hjørne ud og sat det skævt i igen. (det var ikke mig)
    public int orientationSumMod3() {
        int sum = 0;
        for (int c : co) {
            sum += c;
        }
        return sum % 3;
    }

    // ordenen af et element: hvor mange gange skal man lave det før terningen er løst igen.
    // brute force, men den største orden vi tester er 15 (RU), så den overlever
    public int order() {
        CubeState s = this;
        int n = 1;
        while (!s.isSolved()) {
            s = s.multiply(this);
            n++;
        }
        return n;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CubeState other)) {
            return false;
        }
        return Arrays.equals(cp, other.cp) && Arrays.equals(co, other.co);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(cp) + Arrays.hashCode(co);
    }

    // kun til debugging. ser grimt ud men gør jobbet
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(CORNER_NAMES[i]).append(':').append(CORNER_NAMES[cp[i]]).append('/').append(co[i]).append(' ');
        }
        return sb.toString().trim();
    }
}
