public class HashMapEntry<K, V>  implements Entry<K, V> {
    private K key; 
    private V value; 

    protected HashMapEntry<K,V> next;

    // Constructor
    public HashMapEntry(K k, V v) {
	key = k;
	value = v;
	next = null;
    }

    public K getKey() {
	return key;
    }

    public V getValue() {
	return value;
    }

    public V setValue(V val) {
	V oldValue = value;
	value = val;
	return oldValue; 
    }

    public String toString() {
	return( "(" + key + "," + value + ")" );
    }
}
