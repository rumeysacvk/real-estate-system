import java.util.ArrayList;


public class HouseTreap {

    /** A tree node holding one house plus subtree summaries. */
    private static class Node {
        House house;
        int priority;      // random heap priority that keeps the tree balanced
        Node left, right;
        int minSize;       // smallest size in this subtree
        int maxSize;       // largest size in this subtree
        long priceSum;     // sum of prices in this subtree

        Node(House house, int priority) {
            this.house = house;
            this.priority = priority;
            recalculate();
        }

        /** Recomputes the subtree summaries from the children. */
        void recalculate() {
            minSize = house.size;
            maxSize = house.size;
            priceSum = house.price;
            if (left != null) {
                minSize = Math.min(minSize, left.minSize);
                maxSize = Math.max(maxSize, left.maxSize);
                priceSum += left.priceSum;
            }
            if (right != null) {
                minSize = Math.min(minSize, right.minSize);
                maxSize = Math.max(maxSize, right.maxSize);
                priceSum += right.priceSum;
            }
        }
    }

    private Node root;
    private int seed = 123456789;

    /** Small xorshift random generator */
    private int nextRandom() {
        seed ^= seed << 13;
        seed ^= seed >>> 17;
        seed ^= seed << 5;
        return seed;
    }

    // ---------------- rotations ----------------

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        node.recalculate();
        newRoot.recalculate();
        return newRoot;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        node.recalculate();
        newRoot.recalculate();
        return newRoot;
    }

    // ---------------- insert ----------------

    public void insert(House house) {
        root = insert(root, house);
    }

    private Node insert(Node node, House house) {
        if (node == null) return new Node(house, nextRandom());
        if (house.comesBefore(node.house)) {
            node.left = insert(node.left, house);
            if (node.left.priority > node.priority) node = rotateRight(node);
        } else {
            node.right = insert(node.right, house);
            if (node.right.priority > node.priority) node = rotateLeft(node);
        }
        node.recalculate();
        return node;
    }

    // ---------------- delete ----------------

    public void delete(House house) {
        root = delete(root, house);
    }

    private Node delete(Node node, House house) {
        if (node == null) return null;
        if (node.house == house) {
            // Rotate the node down until it has at most one child, then drop it.
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            if (node.left.priority > node.right.priority) {
                node = rotateRight(node);
                node.right = delete(node.right, house);
            } else {
                node = rotateLeft(node);
                node.left = delete(node.left, house);
            }
        } else if (house.comesBefore(node.house)) {
            node.left = delete(node.left, house);
        } else {
            node.right = delete(node.right, house);
        }
        node.recalculate();
        return node;
    }

    // ---------------- search ----------------

    /**
     * withinBudget: true means price <= maxPrice, false means price > maxPrice.
     * bigEnough:    true means size >= minSize,  false means size < minSize.
     */
    public void collect(long maxPrice, int minSize, boolean withinBudget, boolean bigEnough,
                        ArrayList<House> result, int limit) {
        collect(root, maxPrice, minSize, withinBudget, bigEnough, result, limit);
    }

    private void collect(Node node, long maxPrice, int minSize, boolean withinBudget,
                         boolean bigEnough, ArrayList<House> result, int limit) {
        if (node == null || result.size() >= limit) return;
        // Skip subtrees that contain no house with a suitable size.
        if (bigEnough && node.maxSize < minSize) return;
        if (!bigEnough && node.minSize >= minSize) return;

        boolean priceOk = withinBudget ? node.house.price <= maxPrice : node.house.price > maxPrice;

        // Left side has cheaper houses. If we want price > maxPrice and this
        // node is already too cheap, the left side is too cheap as well.
        if (withinBudget || priceOk) {
            collect(node.left, maxPrice, minSize, withinBudget, bigEnough, result, limit);
        }
        if (result.size() >= limit) return;

        boolean sizeOk = bigEnough ? node.house.size >= minSize : node.house.size < minSize;
        if (priceOk && sizeOk) result.add(node.house);

        // Right side has more expensive houses. If we want price <= maxPrice and
        // this node is already too expensive, the right side is too expensive too.
        if (!withinBudget || priceOk) {
            collect(node.right, maxPrice, minSize, withinBudget, bigEnough, result, limit);
        }
    }

    // ---------------- total price ----------------

    /** Sum of prices of houses with price <= maxPrice and size >= minSize. */
    public long totalPrice(long maxPrice, int minSize) {
        return totalPrice(root, maxPrice, minSize, false);
    }

    /** allCheap is true when every house in this subtree is known to have price <= maxPrice. */
    private long totalPrice(Node node, long maxPrice, int minSize, boolean allCheap) {
        if (node == null || node.maxSize < minSize) return 0;
        if (allCheap && node.minSize >= minSize) return node.priceSum; // whole subtree matches

        if (node.house.price > maxPrice) {
            // This node and everything to its right is too expensive.
            return totalPrice(node.left, maxPrice, minSize, allCheap);
        }
        long sum = totalPrice(node.left, maxPrice, minSize, true);
        if (node.house.size >= minSize) sum += node.house.price;
        sum += totalPrice(node.right, maxPrice, minSize, allCheap);
        return sum;
    }
}
