package psp.kitchen;

/**
 * Data shared by all the threads of the restaurant: the next order number and the totals.
 * <p>
 * WARNING: this class is NOT thread-safe. Run {@link StatsRaceTest} to see the problem.
 */
public class Stats {

    // TODO 2.1: make this class thread-safe and run StatsRaceTest again

    private int lastId;
    private int placed;
    private int served;

    /** Returns a new order number: 1, 2, 3... */
    public int nextOrderId() {
        lastId++;
        return lastId;
    }

    public void orderPlaced() {
        placed++;
    }

    public void orderServed() {
        served++;
    }

    public int getPlaced() {
        return placed;
    }

    public int getServed() {
        return served;
    }
}
