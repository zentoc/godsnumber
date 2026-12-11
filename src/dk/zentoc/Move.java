package dk.zentoc;

// De 9 træk i halvdrejningsmetrikken (HTM).
// Vi drejer kun R, U og F. På en 2x2 er L det samme som R bare med hele terningen drejet,
// så L, D og B er bare ekstra arbejde for ingen gevinst. Dovenskab med matematisk begrundelse :)
public enum Move {
    R("R", 0, 1), R2("R2", 0, 2), R_PRIME("R'", 0, 3),
    U("U", 1, 1), U2("U2", 1, 2), U_PRIME("U'", 1, 3),
    F("F", 2, 1), F2("F2", 2, 2), F_PRIME("F'", 2, 3);

    public final String notation;
    public final int face;   // 0 = R, 1 = U, 2 = F
    public final int turns;  // antal kvartdrej med uret, 3 er det samme som prime (')

    Move(String notation, int face, int turns) {
        this.notation = notation;
        this.face = face;
        this.turns = turns;
    }

    public static final Move[] HTM = values();

    // frembringerne for H = <U, R2, F2>. kun dobbeltdrej på R og F, så hjørnerne
    // aldrig bliver drejet skævt. det er hele tricket i fase 2
    public static final Move[] PHASE2 = {U, U2, U_PRIME, R2, F2};

    // inverst træk = samme side, og drejene skal give 4 tilsammen (en hel omgang)
    public Move inverse() {
        for (Move m : values()) {
            if (m.face == face && (m.turns + turns) % 4 == 0) {
                return m;
            }
        }
        // kan ikke ske. hvis det sker, så ring til mig
        throw new IllegalStateException("Intet inverst træk til " + this);
    }

    @Override
    public String toString() {
        return notation;
    }
}
