package dk.zentoc;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

// Tidtagning med JMH, fordi System.nanoTime() og en for-løkke ikke er videnskab.
// JVM'en skal varmes op først (JIT osv.), ellers måler man bare hvor langsom Java er de første sekunder
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(value = 2, jvmArgsAppend = "-Xmx3g")  // to forks: én gang er tilfældighed, to gange er videnskab
public class JmhBenchmarks {

    private MoveTables tables;
    private BfsSolver.Result bfsResult;
    private CosetSolver coset;
    private int[] sample;

    @Setup
    public void setup() {
        tables = new MoveTables(Move.HTM);
        bfsResult = BfsSolver.run(tables);
        coset = new CosetSolver();
        Random rnd = new Random(2026);  // seed = årstallet. kreativiteten var på max den dag
        sample = new int[10_000];
        for (int i = 0; i < sample.length; i++) {
            sample[i] = rnd.nextInt(Coordinates.N_STATES);
        }
    }

    // ingen æøå i metodenavnene. jeg stoler ikke på at alle værktøjer kan klare dem

    @Benchmark
    public MoveTables traektabeller() {
        return new MoveTables(Move.HTM);
    }

    @Benchmark
    public BfsSolver.Result bfs() {
        return BfsSolver.run(tables);
    }

    @Benchmark
    public CosetSolver tofaseTabeller() {
        return new CosetSolver();
    }

    // vi returnerer summen, så JIT'en ikke finder ud af at resultatet aldrig bliver brugt og bare springer det over
    @Benchmark
    public int tofaseLoes10000() {
        int total = 0;
        for (int idx : sample) {
            total += coset.solve(idx).size();
        }
        return total;
    }

    // den her tager ca. et halvt minut pr. gang, så den får færre runder. jeg vil gerne have et liv
    @Benchmark
    @Warmup(iterations = 1)
    @Measurement(iterations = 5)
    @Fork(value = 1, jvmArgsAppend = "-Xmx3g")
    public int sideklasserPraecis() {
        return new CosetExact(coset).run();
    }

    @Benchmark
    public int bfsTabelLoes10000() {
        int total = 0;
        for (int idx : sample) {
            total += BfsSolver.optimalSolution(idx, bfsResult, tables).size();
        }
        return total;
    }
}
