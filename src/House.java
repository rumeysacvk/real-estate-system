/** A single listing in the system. */
public class House {
    String id;
    long price;
    int size;
    long time;      // insertion stamp; refreshed on every Update
    int version;    // how many times this house has been updated
    boolean active; // false once removed or sold (the ID stays retired)

    public House(String id, long price, int size, long time) {
        this.id = id;
        this.price = price;
        this.size = size;
        this.time = time;
        this.version = 0;
        this.active = true;
    }

    /** Returns true if this house must come before the other one in search order. */
    public boolean comesBefore(House other) {
        if (price != other.price) return price < other.price;   // cheaper first
        if (size != other.size) return size > other.size;       // larger first
        return time < other.time;                               // earlier first
    }
}
