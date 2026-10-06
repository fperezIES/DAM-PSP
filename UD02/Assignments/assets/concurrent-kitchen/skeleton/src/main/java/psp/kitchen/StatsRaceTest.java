package psp.kitchen;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Checks if {@link Stats} works when several threads use it at the same time.
 * <p>
 * Four threads ask for 100,000 order numbers each and count 100,000 placed orders each.
 * If {@code Stats} is thread-safe, there are 400,000 different numbers and 400,000 placed orders.
 */
public class StatsRaceTest {

    private static final int THREADS = 4;
    private static final int CALLS = 100_000;

    public static void main(String[] args) throws InterruptedException {
        Stats stats = new Stats();
        Set<Integer> ids = ConcurrentHashMap.newKeySet();   // a thread-safe set

        Thread[] threads = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < CALLS; j++) {
                    ids.add(stats.nextOrderId());
                    stats.orderPlaced();
                }
            }, "Tester-" + (i + 1));
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        int expected = THREADS * CALLS;
        System.out.printf("Different order numbers: %,d (expected %,d)%n", ids.size(), expected);
        System.out.printf("Placed orders:           %,d (expected %,d)%n", stats.getPlaced(), expected);
        boolean ok = ids.size() == expected && stats.getPlaced() == expected;
        System.out.println(ok ? "OK: Stats is thread-safe" : "ERROR: Stats is NOT thread-safe");
    }
}
