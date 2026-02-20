
// TestMap: initial test driver for InstrumentedHashMap
public class TestMap {

    public static void main(String[] args) {
        System.out.println("=== InstrumentedHashMap: basic tests ===");
        testEmptyMap();
        testPutGetOverwrite();
        testRemove();
        testCollisionStatsWithControlledKeys();
        testResize();
        System.out.println("\nAll tests completed.");
    }

    // ------------------------------------------------------------
    // 1) Empty map tests
    // ------------------------------------------------------------
    private static void testEmptyMap() {
        InstrumentedHashMap<Integer, Integer> m = new InstrumentedHashMap<>(16, 10.0); 
        check(m.size() == 0, "empty test: size == 0");
        check(m.isEmpty(), "empty test: isEmpty == true");
        check(m.get(123) == null, "empty test: get(nonexistent) == null");
        check(m.remove(123) == null, "empty test: remove(nonexistent) == null");
        check(m.totalCollisions() == 0, "empty test: collisions == 0");
        check(m.maxChainLength() == 0, "empty test: maxChainLength == 0");
    }

    // ------------------------------------------------------------
    // 2) put/get + overwrite behavior
    // ------------------------------------------------------------
    private static void testPutGetOverwrite() {
        InstrumentedHashMap<String, Integer> m = new InstrumentedHashMap<>(16, 10.0); 

        check(m.put("a", 1) == null, "overwrite test: put new key returns null");
        check(m.size() == 1, "overwrite test: size increments after new put");
        check(m.get("a") == 1, "overwrite test: get returns inserted value");

        Integer old = m.put("a", 99);
        check(old != null && old == 1, "overwrite test: put overwrite returns old value");
        check(m.size() == 1, "overwrite test: size unchanged after overwrite");
        check(m.get("a") == 99, "overwrite test: get returns new overwritten value");

        check(m.put("b", 2) == null, "overwrite test: put second key returns null");
        check(m.size() == 2, "overwrite test: size increments after second new put");
        check(m.get("b") == 2, "overwrite test: get second key works");
    }

    // ------------------------------------------------------------
    // 3) remove behavior
    // ------------------------------------------------------------
    private static void testRemove() {
        InstrumentedHashMap<Integer, String> m = new InstrumentedHashMap<>(16, 10.0); 

        m.put(1, "one");
        m.put(2, "two");
        m.put(3, "three");

        check(m.size() == 3, "remove test: initial size == 3");
        check(m.remove(2).equals("two"), "remove test: returns correct value");
        check(m.size() == 2, "remove test: decrements size");
        check(m.get(2) == null, "remove test: removed key no longer present");
        check(m.remove(2) == null, "remove test: nonexistent returns null");

        // remove remaining
        m.remove(1);
        m.remove(3);
        check(m.isEmpty(), "remove test: map empty at end");
        check(m.totalCollisions() == 0, "remove test: collisions back to 0");
        check(m.maxChainLength() == 0, "remove test: maxChainLength back to 0");
    }

    // ------------------------------------------------------------
    // 4) Controlled-collision stats test: use key with controlled hash code 
    // ------------------------------------------------------------
    private static void testCollisionStatsWithControlledKeys() {
        InstrumentedHashMap<ControlKey, Integer> m = new InstrumentedHashMap<>(16, 10.0); 

        // All these keys share the same hashCode (forces collisions into one bucket)
        ControlKey k1 = new ControlKey(1, 42);
        ControlKey k2 = new ControlKey(2, 42);
        ControlKey k3 = new ControlKey(3, 42);
        ControlKey k4 = new ControlKey(4, 42);

        m.put(k1, 10);
        check(m.totalCollisions() == 0, "collision test: collisions after 1 insert into bucket is 0");
        check(m.maxChainLength() == 1, "collision test: maxChain after 1 insert is 1");

        m.put(k2, 20);
        m.put(k3, 30);
        m.put(k4, 40);

        // In a single bucket with chain length 4:
        // nonEmptyBuckets should be 1, so collisions = n - nonEmptyBuckets = 4 - 1 = 3
        check(m.size() == 4, "collision test: size == 4");
        check(m.totalCollisions() == 3, "collision test: collisions == 3 (4 entries in 1 bucket)");
        check(m.maxChainLength() == 4, "collision test: maxChainLength == 4");

        // Remove from the chain and see stats update
        m.remove(k2);
        check(m.size() == 3, "collision test: size after remove == 3");
        check(m.totalCollisions() == 2, "collision test: collisions == 2 after remove");
        check(m.maxChainLength() == 3, "collision test: maxChainLength == 3 after remove");

        // Remove all -> stats should reset
        m.remove(k1);
        m.remove(k3);
        m.remove(k4);
        check(m.size() == 0, "collision test: size back to 0");
        check(m.totalCollisions() == 0, "collision test: collisions back to 0");
        check(m.maxChainLength() == 0, "collision test: maxChainLength back to 0");
    }

    // ------------------------------------------------------------
    // 5) Resize test 
    // ------------------------------------------------------------
    private static void testResize() {
        // small capacity + small maxLF -> resizes should happen
        InstrumentedHashMap<Integer, Integer> m = new InstrumentedHashMap<>(8, 0.75);

        int beforeCap = m.capacity();
        int beforeResizes = m.resizeCount();

        // insert enough to trigger at least one resize
        for (int i = 0; i < 10_000; i++) {
            m.put(i, i * 2);
        }

        check(m.capacity() >= beforeCap, "resize test: capacity did not shrink");
        check(m.resizeCount() >= beforeResizes, "resize test: resizeCount did not decrease");
        check(m.size() == 10_000, "resize test: size after inserts correct");

        // spot-check a few keys are still retrievable
        check(m.get(0) == 0, "resize test: get(0) correct");
        check(m.get(123) == 246, "resize test: get(123) correct");
        check(m.get(9999) == 19998, "resize test: get(9999) correct");

        // stats should not be negative
        check(m.totalCollisions() >= 0, "resize test: collisions nonnegative");
        check(m.maxChainLength() >= 0, "resize test: maxChainLength nonnegative");
    }

    // ------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException("FAILED: " + message);
        }
        System.out.println("PASS: " + message);
    }

    // key with controlled hash code
    private static class ControlKey {
        private final int id;
        private final int h;

        ControlKey(int id, int h) {
            this.id = id;
            this.h = h;
        }

        @Override
        public int hashCode() {
            return h;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ControlKey)) {
		return false;
	    }
            return this.id == ((ControlKey) o).id;
        }

        @Override
        public String toString() {
            return "ControlKey(" + id + ",h=" + h + ")";
        }
    }
}
