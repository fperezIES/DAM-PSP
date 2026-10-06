package psp.kitchen;

import java.util.concurrent.ThreadLocalRandom;

/**
 * A cook (producer): prepares orders and leaves them on the counter until the kitchen closes.
 */
public class Cook implements Runnable {

    private static final String[] MENU = {"Burger", "Fries", "Salad", "Pizza", "Shake"};

    private final Counter counter;
    private final Stats stats;

    public Cook(Counter counter, Stats stats) {
        this.counter = counter;
        this.stats = stats;
    }

    @Override
    public void run() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // TODO 1.1: repeat until the thread is interrupted:
        //   - Prepare the dish: sleep a random time between 500 and 2000 ms.
        //   - Create an Order with a new number (stats), a random dish of MENU and the name
        //     of the current thread. Print "prepared <order>".
        //   - Leave it on the counter and count it as placed (stats).
        // When the thread is interrupted, print "the kitchen is closed, going home" and finish.
    }
}
