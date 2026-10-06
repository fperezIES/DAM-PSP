package psp.kitchen;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A counter WITHOUT synchronization: use it only to see what goes wrong.
 * <ul>
 *     <li>It never waits: it accepts orders when it is full and returns {@code null} when it is empty.</li>
 *     <li>Several threads change the same {@code ArrayDeque} at the same time.</li>
 * </ul>
 */
public class UnsafeCounter implements Counter {

    private final Deque<Order> orders = new ArrayDeque<>();
    private final int capacity;

    public UnsafeCounter(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public void placeOrder(Order order) {
        orders.addLast(order);
        Log.print("placed " + order + " -> " + this);
    }

    @Override
    public Order pickUpOrder() {
        Order order = orders.pollFirst();   // null if it is empty
        Log.print("picked up " + order + " -> " + this);
        return order;
    }

    @Override
    public int size() {
        return orders.size();
    }

    @Override
    public String toString() {
        return "(" + orders.size() + "/" + capacity + ") " + orders;
    }
}
