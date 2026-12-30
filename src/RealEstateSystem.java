import java.util.ArrayList;

/** Executes the commands and produces their output lines. */
public class RealEstateSystem {
    private final HashTable<House> housesById = new HashTable<>();
    private final HashTable<SearchSession> sessions = new HashTable<>();
    private final HouseTreap tree = new HouseTreap();
    private long clock = 0;       // increases with every Add / Update
    private int activeCount = 0;

    /** Runs one input line and appends its output to out. */
    public void execute(String line, StringBuilder out) {
        String[] parts = line.trim().split("\\s+");
        switch (parts[0]) {
            case "Add":        add(parts[1], Long.parseLong(parts[2]), Integer.parseInt(parts[3]), out); break;
            case "Remove":     remove(parts[1], out); break;
            case "Update":     update(parts[1], Long.parseLong(parts[2]), out); break;
            case "Search":     search(parts[1], Long.parseLong(parts[2]), Integer.parseInt(parts[3]),
                    Integer.parseInt(parts[4]), out); break;
            case "Buy":        buy(parts[1], Integer.parseInt(parts[2]), out); break;
            case "Close":      close(parts[1], out); break;
            case "Count":      out.append("Count : ").append(activeCount).append('\n'); break;
            case "TotalPrice": out.append("TotalPrice is ")
                    .append(tree.totalPrice(Long.parseLong(parts[1]), Integer.parseInt(parts[2])))
                    .append('\n'); break;
            default:           out.append("ERROR\n");
        }
    }

    private void add(String id, long price, int size, StringBuilder out) {
        if (housesById.get(id) != null) { // active or retired ID
            out.append("ERROR\n");
            return;
        }
        House house = new House(id, price, size, clock++);
        housesById.put(id, house);
        tree.insert(house);
        activeCount++;
        out.append("House ").append(id).append(" Added Successfully\n");
    }

    private void remove(String id, StringBuilder out) {
        House house = housesById.get(id);
        if (house == null || !house.active) {
            out.append("ERROR\n");
            return;
        }
        deactivate(house);
        out.append("House ").append(id).append(" Removed Successfully\n");
    }

    /** Takes a house off the market; its ID stays in the table so it can never be reused. */
    private void deactivate(House house) {
        tree.delete(house);
        house.active = false;
        activeCount--;
    }

    private void update(String id, long newPrice, StringBuilder out) {
        House house = housesById.get(id);
        if (house == null || !house.active || house.price == newPrice) {
            out.append("ERROR\n");
            return;
        }
        // Remove with the old key, change the key, insert again.
        tree.delete(house);
        house.price = newPrice;
        house.time = clock++;   // an update counts as a fresh listing
        house.version++;
        tree.insert(house);
        out.append("House ").append(id).append(" Updated Successfully\n");
    }

    private void search(String searchId, long maxPrice, int minSize, int count, StringBuilder out) {
        SearchSession old = sessions.get(searchId);
        if ((old != null && old.open) || activeCount == 0) {
            out.append("ERROR\n");
            return;
        }
        ArrayList<House> result = new ArrayList<>();
        tree.collect(maxPrice, minSize, true, true, result, count);   // P1
        int p1End = result.size();
        tree.collect(maxPrice, minSize, true, false, result, count);  // P2
        int p2End = result.size();
        tree.collect(maxPrice, minSize, false, true, result, count);  // P3
        int p3End = result.size();
        tree.collect(maxPrice, minSize, false, false, result, count); // P4

        SearchSession session = new SearchSession();
        for (int i = 0; i < result.size(); i++) {
            House house = result.get(i);
            session.houses.add(house);
            session.versions.add(house.version);
            int pool = i < p1End ? 1 : i < p2End ? 2 : i < p3End ? 3 : 4;
            out.append(house.id).append(' ').append(house.price).append(' ')
                    .append(house.size).append(" P").append(pool).append('\n');
        }
        sessions.put(searchId, session);
    }

    private void buy(String searchId, int index, StringBuilder out) {
        SearchSession session = sessions.get(searchId);
        if (session == null || !session.open || index < 0 || index >= session.houses.size()) {
            out.append("ERROR\n");
            return;
        }
        House house = session.houses.get(index);
        if (!house.active || house.version != session.versions.get(index)) {
            out.append("ERROR\n");
            return;
        }
        deactivate(house);
        out.append("House ").append(house.id).append(" Sold\n");
    }

    private void close(String searchId, StringBuilder out) {
        SearchSession session = sessions.get(searchId);
        if (session == null || !session.open) {
            out.append("ERROR\n");
            return;
        }
        session.open = false;
        out.append("Search ").append(searchId).append(" Closed\n");
    }
}
