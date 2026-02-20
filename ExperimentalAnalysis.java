import java.util.Random;

// ExperimentalAnalysis: runs a standardized experiment for
// InstrumentedHashMap and prints results as a fixed-width table

public class ExperimentalAnalysis {

    // ----------------------------
    // Experiment parameters
    // ----------------------------
    // total number of inserts
    private static final int N = 50_000;

    // how often to record stats
    private static final int STEP = 5_000;

    // initial table capacity
    private static final int INITIAL_CAPACITY = 16;

    // independent variable: max load factor
    private static final double[] LOAD_FACTORS = {0.50, 0.75, 1.00, 1.50, 2.00};

    public static void main(String[] args) {

	if (args.length == 0) {
	    System.out.println("Use your student id as the random seed.");
	    System.exit(0);
	}
	int seed = Integer.parseInt(args[0]);
        int[] keys = makeShuffledKeys(N, seed);

        // table header
        System.out.printf(
            "%-6s %-10s %-12s %-12s %-16s %-16s %-16s %-10s%n",
            "maxLF",
            "inserts",
            "capacity",
            "load",
            "collisions",
            "maxChain",
            "avgChain",
            "resizes"
        );

        for (double maxLF : LOAD_FACTORS) {
            InstrumentedHashMap<Integer, Integer> map =
                new InstrumentedHashMap<>(INITIAL_CAPACITY, maxLF);

            int inserted = 0;

            for (int k : keys) {
                map.put(k, 1);
                inserted++;

                // record stats at checkpoints
                if (inserted % STEP == 0 || inserted == N) {
                    System.out.printf(
                        "%-6.2f %-10d %-12d %-12.4f %-16d %-16d %-16.4f %-10d%n",
                        maxLF,
                        inserted,
                        map.capacity(),
                        map.loadFactor(),
                        map.totalCollisions(),
                        map.maxChainLength(),
                        map.averageChainLength(),
                        map.resizeCount()
                    );
                }
            }
        }
    }

    // makeShuffledKeys(n, seed): returns keys 0..n-1 in deterministic suffled order
    private static int[] makeShuffledKeys(int n, int seed) {
        int[] keys = new int[n];
        for (int i = 0; i < n; i++) {
            keys[i] = i;
        }

        Random r = new Random(seed);
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int tmp = keys[i];
            keys[i] = keys[j];
            keys[j] = tmp;
        }
	
        return keys;
    }

}
