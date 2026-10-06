package psp.kitchen;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A thread-safe counter. It is a monitor: all the methods are {@code synchronized},
 * and the threads wait with {@code wait()} until the counter has space or orders.
 */
public class SyncCounter implements Counter {

    private final Deque<Order> orders = new ArrayDeque<>();
    private final int capacity;

    public SyncCounter(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public void placeOrder(Order order) throws InterruptedException {
        // TODO 2.2: while the counter is full, print "counter FULL, waiting..." and wait.
        //           Then add the order at the end, print "placed <order> -> <counter>"
        //           and wake up the threads that are waiting.
    }

    @Override
    public Order pickUpOrder() throws InterruptedException {
        // TODO 2.2: while the counter is empty, print "counter EMPTY, waiting..." and wait.
        //           Then remove the first order, print "picked up <order> -> <counter>",
        //           wake up the threads that are waiting and return the order.
        return null;
    }

    @Override
    public int size() {
        // TODO 2.2
        return 0;
    }

    @Override
    public String toString() {
        // Example: (3/5) [#1 Burger, #2 Fries, #4 Salad]
        return "(" + orders.size() + "/" + capacity + ") " + orders;
    }
}
