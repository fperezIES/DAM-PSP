package psp.logs;

import java.util.List;

/**
 * The consumer: takes batches from the queue and adds their lines to the stats,
 * until it receives the poison pill or it is interrupted.
 * <p>
 * After each batch it can wait some milliseconds, to simulate a slower task
 * (for example, saving the results in a database).
 */
public class LineWorker implements Runnable {

    private final BatchQueue queue;
    private final Stats stats;
    private final long delayMillis;
    private long linesProcessed;

    public LineWorker(BatchQueue queue, Stats stats, long delayMillis) {
        this.queue = queue;
        this.stats = stats;
        this.delayMillis = delayMillis;
    }

    @Override
    public void run() {
        // TODO 3.2: repeat until the thread is interrupted:
        //   - Take a batch from the queue.
        //   - If it is the poison pill (BatchQueue.END), print "no more lines: N lines processed"
        //     and finish.
        //   - Process each line of the batch with the stats and add the lines to linesProcessed.
        //   - If delayMillis > 0, sleep delayMillis milliseconds.
        // When the thread is interrupted (while it works, waits or sleeps), print
        // "interrupted after N lines" and finish.
    }

    /** Read it only after join(): only this worker changes it. */
    public long getLinesProcessed() {
        return linesProcessed;
    }
}
