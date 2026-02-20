/*
THIS CODE WAS MY OWN WORK, IT WAS WRITTEN WITHOUT CONSULTING ANY
SOURCES OUTSIDE OF THOSE APPROVED BY THE INSTRUCTOR. Amadou Dieng
*/

// InstrumentedHashMap: a separate-chaining hash map that tracks basic
// collision statistics and automatically resizes when the load factor
// exceeds maxLoadFactor
public class InstrumentedHashMap<K, V> implements Map<K, V> {

    // ----------------------------
    // Hash table state
    // ----------------------------
    protected HashMapEntry<K, V>[] bucket;
    protected int n; // number of entries
    private final double maxLoadFactor;

    // ----------------------------
    // MAD constants
    // ----------------------------
    private final int mad_p;
    private final int mad_a;
    private final int mad_b;
    
    // ----------------------------
    // Instrumentation variables
    // ----------------------------
    private int[] bucketSizes; // chain length per bucket
    private int nonEmptyBuckets; // count of buckets with size > 0
    private int maxChainLength; // max(bucketSizes)
    private int resizeCount; // number of resizes
    
    // ----------------------------
    // Constructors
    // ----------------------------
    public InstrumentedHashMap() {
        this(32, 1.0, 109345121, 314159, 271828);
    }

    public InstrumentedHashMap(int capacity, double maxLoadFactor) {
	this(capacity, maxLoadFactor, 109345121, 314159, 271828);
    }

    @SuppressWarnings("unchecked")
    public InstrumentedHashMap(int capacity, double maxLoadFactor, int mad_p, int mad_a, int mad_b) {
	// check arguments
	if (capacity <= 0) {
	    throw new IllegalArgumentException("capacity must be > 0");
	}
	if (maxLoadFactor <= 0) {
	    throw new IllegalArgumentException("maxLoadFactor must be > 0");
	}
	if (mad_p <= capacity) {
	    throw new IllegalArgumentException("p must be > capacity");
	}
	if (mad_a <= 0 || mad_a >= mad_p) {
	    throw new IllegalArgumentException("a must satisfy 1 <= a <= p-1");
	}
	if (mad_b < 0 || mad_b >= mad_p) {
	    throw new IllegalArgumentException("b must satisfy 0 <= b <= p-1");
	}

	// create a new bucket array
	bucket = new HashMapEntry[capacity];
        n = 0;

	// assign instance variables
	this.maxLoadFactor = maxLoadFactor;
	this.mad_p = mad_p;
	this.mad_a = mad_a;
	this.mad_b = mad_b;
	
	// initialize stats
        bucketSizes = new int[capacity];
        nonEmptyBuckets = 0;
        maxChainLength = 0;
	resizeCount = 0;
    }

    // ----------------------------
    // Hashing function
    // ----------------------------
    public int hashValue(K key) {
	int x = key.hashCode() & 0x7fffffff; // use Object hash code, and force it to be positive
	long y = ((long) mad_a * x + mad_b) % mad_p;
	int hashValue = (int) (y % capacity());
	return hashValue;
    }
    
    // ----------------------------
    // Instrumentation helpers
    // ----------------------------
    public int capacity() {
	return bucket.length;
    }

    public double loadFactor() {
	return (double) n / bucket.length;
    }

    // total collisions defined as entries beyond the first in each non-empty bucket
    public int totalCollisions() {
        return n - nonEmptyBuckets;
    }

    public int maxChainLength() {
        return maxChainLength;
    }

    public int resizeCount() {
	return resizeCount;
    }

    // average chain length over non-empty buckets
    public double averageChainLength() {
        return (nonEmptyBuckets == 0) ? (0.0) : ((double) n / nonEmptyBuckets);
    }

    // ----------------------------
    // Hash table helpers
    // ----------------------------

    // insert(bucketID, e): insert entry e in bucket[bucketID]
    protected void insert(int bucketID, HashMapEntry<K, V> e) {
    // Insert at the front of the chain
    e.next = bucket[bucketID];
    bucket[bucketID] = e;
    n++;
    
    // Update instrumentation
    if (bucketSizes[bucketID] == 0) {
        nonEmptyBuckets++;
    }
    bucketSizes[bucketID]++;
    maxChainLength = Math.max(maxChainLength, bucketSizes[bucketID]);
    
    // Resize if needed
    resizeIfNeeded();
    }

    // delete(bucketID, e): delete entry e from bucket[bucketID]
    protected void delete(int bucketID, HashMapEntry<K, V> e) {
    HashMapEntry<K, V> current = bucket[bucketID];
    if (current == e) {
        bucket[bucketID] = e.next;
    } else {
        while (current != null && current.next != e) {
        current = current.next;
        }
        if (current != null) {
        current.next = e.next;
        }
    }
    n--;
    
    // Update instrumentation
    bucketSizes[bucketID]--;
    if (bucketSizes[bucketID] == 0) {
        nonEmptyBuckets--;
    }
    
    // Always recalculate maxChainLength after deletion
    maxChainLength = 0;
    for (int size : bucketSizes) {
        maxChainLength = Math.max(maxChainLength, size);
    }
    }

    // findEntry(key): find entry for given key
    protected HashMapEntry<K, V> findEntry(K key) {
    int bucketID = hashValue(key);
    HashMapEntry<K, V> current = bucket[bucketID];
    while (current != null) {
        if (current.getKey().equals(key)) {
        return current;
        }
        current = current.next;
    }
    return null;
    }

    // resizeIfNeeded(): resize table if loadFactor() > maxLoadFactor
    @SuppressWarnings("unchecked")
    protected void resizeIfNeeded() {
    if (loadFactor() > maxLoadFactor) {
        // Create new bucket array with double capacity
        HashMapEntry<K, V>[] oldBucket = bucket;
        
        bucket = new HashMapEntry[2 * capacity()];
        bucketSizes = new int[2 * capacity()];
        n = 0;
        nonEmptyBuckets = 0;
        maxChainLength = 0;
        resizeCount++;
        
        // Rehash all entries
        for (int i = 0; i < oldBucket.length; i++) {
        HashMapEntry<K, V> current = oldBucket[i];
        while (current != null) {
            int bucketID = hashValue(current.getKey());
            insert(bucketID, new HashMapEntry<>(current.getKey(), current.getValue()));
            current = current.next;
        }
        }
    }
    }

    // ----------------------------
    // Map methods
    // ----------------------------
    @Override
    public int size() {
	return n;
    }

    @Override
    public boolean isEmpty() {
	return n == 0;
    }

    @Override
    public V get(K key) {
        HashMapEntry<K, V> e = findEntry(key);
	if (e != null) {
	    return e.getValue();
	}
	return null;
    }

    @Override
    public V put(K key, V value) {
        HashMapEntry<K, V> e = findEntry(key);
        if (e != null) {
	    V oldValue = e.setValue(value);
	    return oldValue; 
        }

	// create and insert new entry
        int bucketID = hashValue(key);
        insert(bucketID, new HashMapEntry<>(key, value));
        return null;
    }

    @Override
    public V remove(K key) {
        HashMapEntry<K, V> e = findEntry(key);

	if (e != null) {
	    V oldValue = e.getValue();
	    int bucketID = hashValue(key);
	    delete(bucketID, e);
	    return oldValue;
	}

	return null;
    }

    // ----------------------------
    // Pretty print
    // ----------------------------
    public String toString() {
        String output = "{";
  
        for (int i = 0; i < bucket.length; i++) {
	    HashMapEntry<K,V> e = bucket[i];
	    output += "[";
	    while ((e != null) ) { 
		output = output + e + " ";
		e = e.next;
	    }
	    output += "] ";
	}
	output += "} (" + n + " entries)";
        return output;
    }

}
