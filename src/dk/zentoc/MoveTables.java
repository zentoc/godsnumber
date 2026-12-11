package dk.zentoc;

// Træktabeller: slå op hvor man lander efter et træk i stedet for at regne det ud hver gang.
// permMove[p][m] = ny permutation, oriMove[o][m] = ny orientering.
// koster 5040*9 + 729*9 ints, hvilket er ingenting. RAM er billigt, min tålmodighed er ikke
public final class MoveTables {
    public final Move[] moves;
    public final int[][] permMove;
    public final int[][] oriMove;

    public MoveTables(Move[] moves) {
        this.moves = moves;
        this.permMove = new int[Coordinates.N_PERM][moves.length];
        this.oriMove = new int[Coordinates.N_ORI][moves.length];

        // permutation og orientering kan regnes hver for sig, fordi hvor et hjørne flytter hen
        // ikke afhænger af hvor skævt det sidder. så vi får to små tabeller i stedet for én kæmpe
        for (int p = 0; p < Coordinates.N_PERM; p++) {
            CubeState s = Coordinates.fromPerm(p);
            for (int m = 0; m < moves.length; m++) {
                permMove[p][m] = Coordinates.permCoord(s.apply(moves[m]));
            }
        }
        for (int o = 0; o < Coordinates.N_ORI; o++) {
            CubeState s = Coordinates.fromOri(o);
            for (int m = 0; m < moves.length; m++) {
                oriMove[o][m] = Coordinates.oriCoord(s.apply(moves[m]));
            }
        }
    }

    // nabo til en stilling efter træk nr. m
    public int next(int index, int m) {
        int p = index / Coordinates.N_ORI;
        int o = index % Coordinates.N_ORI;
        return permMove[p][m] * Coordinates.N_ORI + oriMove[o][m];
    }
}
