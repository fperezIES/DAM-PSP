package psp.kitchen;

import java.util.ArrayList;
import java.util.List;

/**
 * Opens the restaurant: starts the cooks and the customers, waits, closes it and shows a summary.
 */
public class Restaurant {

    private static final int COOKS = 2;
    private static final int CUSTOMERS = 3;
    private static final int CAPACITY = 5;
    private static final int OPEN_SECONDS = 20;

    public static void main(String[] args) throws InterruptedException {
        // TODO 2.3: change it to a SyncCounter
        Counter counter = new UnsafeCounter(CAPACITY);
        Stats stats = new Stats();

        List<Thread> threads = new ArrayList<>();
        List<Customer> customers = new ArrayList<>();

        // TODO 1.3: create COOKS threads named "Cook-1", "Cook-2"... and CUSTOMERS threads
        //           named "Customer-1", "Customer-2"... All of them share the same counter and stats.
        //           Add each Customer object to "customers" and each thread to "threads".
        //           Print "opening the restaurant for N seconds" and start all the threads.

        // TODO 3.1: keep the restaurant open for OPEN_SECONDS seconds.
        //           Then print "closing time" and the state of each thread (printStates).
        //           Ask all the threads to stop, wait until all of them finish,
        //           print the states again and show the summary (printSummary).
    }

    private static void printStates(List<Thread> threads) {
        // TODO 3.1: print "<name> is <state>" for each thread, using Log.print()
    }

    private static void printSummary(Stats stats, Counter counter, List<Customer> customers) {
        int placed = stats.getPlaced();
        int served = stats.getServed();
        int left = counter.size();

        System.out.println();
        System.out.println("=== Restaurant closed ===");
        System.out.println("Orders placed on the counter: " + placed);
        System.out.println("Orders served:                " + served);
        System.out.println("Orders left on the counter:   " + left);
        System.out.println("Check: " + placed + " = " + served + " + " + left
                + (placed == served + left ? " -> OK" : " -> ERROR"));
        for (int i = 0; i < customers.size(); i++) {
            System.out.println("Customer-" + (i + 1) + " picked up "
                    + customers.get(i).getOrdersPickedUp() + " orders");
        }
    }
}
