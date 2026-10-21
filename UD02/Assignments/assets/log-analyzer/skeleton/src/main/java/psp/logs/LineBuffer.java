package psp.logs;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * A thread-safe queue of batches. It is a monitor: all the methods are {@code synchronized},
 * and the threads wait with {@code wait()} until there is space or there are batches.
 * <p>
 * It also counts how many times each side had to wait: this shows which side is the bottleneck.
 */
public class LineBuffer implements BatchQueue {

    private final Deque<List<String>> batches = new ArrayDeque<>();
    private final int capacity;
    private long fullWaits;
    private long emptyWaits;

    public LineBuffer(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public synchronized void put(List<String> batch) throws InterruptedException {
        // TODO 3.1: while the buffer is full, add 1 to fullWaits and wait.
        //           Then add the batch at the end and wake up the threads that are waiting.
    }

    @Override
    public synchronized List<String> take() throws InterruptedException {
        // TODO 3.1: while the buffer is empty, add 1 to emptyWaits and wait.
        //           Then remove the first batch, wake up the threads that are waiting
        //           and return the batch.
        return null;
    }

    @Override
    public int size() {
        // TODO 3.1
        return 0;
    }

    @Override
    public int capacity() {
        return capacity;
    }

    /** Times that the reader found the buffer full and had to wait. */
    public long getFullWaits() {
        // TODO 3.1
        return 0;
    }

    /** Times that a worker found the buffer empty and had to wait. */
    public long getEmptyWaits() {
        // TODO 3.1
        return 0;
    }
}
