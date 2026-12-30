import java.util.ArrayList;

/** A simple hash table from String keys to values, using separate chaining. */
public class HashTable<V> {

    /** One key-value pair stored inside a bucket. */
    private static class Entry<V> {
        String key;
        V value;
        Entry(String key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private ArrayList<ArrayList<Entry<V>>> buckets;
    private int size;

    public HashTable() {
        buckets = createBuckets(1024);
        size = 0;
    }

    private ArrayList<ArrayList<Entry<V>>> createBuckets(int capacity) {
        ArrayList<ArrayList<Entry<V>>> list = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            list.add(new ArrayList<>());
        }
        return list;
    }

    /** Maps a key to a bucket index. */
    private int indexOf(String key, int capacity) {
        return (key.hashCode() & 0x7fffffff) % capacity;
    }

    /** Returns the value stored for the key or null if it is absent. */
    public V get(String key) {
        ArrayList<Entry<V>> bucket = buckets.get(indexOf(key, buckets.size()));
        for (Entry<V> entry : bucket) {
            if (entry.key.equals(key)) return entry.value;
        }
        return null;
    }

    /** Stores the value for the key, replacing any older value. */
    public void put(String key, V value) {
        ArrayList<Entry<V>> bucket = buckets.get(indexOf(key, buckets.size()));
        for (Entry<V> entry : bucket) {
            if (entry.key.equals(key)) {
                entry.value = value;
                return;
            }
        }
        bucket.add(new Entry<>(key, value));
        size++;
        if (size > buckets.size()) resize();
    }

    /** Doubles the number of buckets so that chains stay short. */
    private void resize() {
        ArrayList<ArrayList<Entry<V>>> newBuckets = createBuckets(buckets.size() * 2);
        for (ArrayList<Entry<V>> bucket : buckets) {
            for (Entry<V> entry : bucket) {
                newBuckets.get(indexOf(entry.key, newBuckets.size())).add(entry);
            }
        }
        buckets = newBuckets;
    }
}
