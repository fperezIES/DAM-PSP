package psp.logs;

import java.util.List;

/**
 * A queue with limited space that the reader uses to send batches of lines to the workers.
 */
public interface BatchQueue {

    /** Poison pill: a special batch that tells a worker that there are no more lines. */
    List<String> END = List.of();

    /** Adds a batch at the end. If the queue is full, waits until there is space. */
    void put(List<String> batch) throws InterruptedException;

    /** Removes the first batch. If the queue is empty, waits until there is one. */
    List<String> take() throws InterruptedException;

    /** Number of batches in the queue now. */
    int size();

    int capacity();
}
