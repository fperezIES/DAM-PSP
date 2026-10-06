package psp.kitchen;

import java.util.concurrent.ThreadLocalRandom;

/**
 * A customer (consumer): comes to the counter again and again to pick up an order.
 */
public class Customer implements Runnable {

    private final Counter counter;
    private final Stats stats;
    private int ordersPickedUp;   // only this thread changes it

    public Customer(Counter counter, Stats stats) {
        this.counter = counter;
        this.stats = stats;
    }

    @Override
    public void run() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // TODO 1.2: repeat until the thread is interrupted:
        //   - Walk to the counter: sleep a random time between 1000 and 3000 ms.
        //   - Print "arrives at the counter" and pick up an order.
        //   - Add 1 to ordersPickedUp and count the order as served (stats).
        //   - Print "eats <order> (cooked by <cook>)".
        // When the thread is interrupted, print "the restaurant is closed, leaving" and finish.
    }

    /** Read it only after the thread has finished (after join()). */
    public int getOrdersPickedUp() {
        return ordersPickedUp;
    }
}
