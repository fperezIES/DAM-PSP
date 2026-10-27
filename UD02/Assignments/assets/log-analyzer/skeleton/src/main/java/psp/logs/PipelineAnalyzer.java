package psp.logs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Analyzes the log with a pipeline: one reader thread sends batches of lines to several
 * worker threads through a {@link LineBuffer}. Every half second it shows the progress.
 * <p>
 * Arguments: the number of workers, the type of stats (sync or concurrent), the delay of the
 * workers after each batch in milliseconds (default 0) and the time limit in seconds (default 60).
 * <pre>mvn compile exec:java -Dexec.mainClass=psp.logs.PipelineAnalyzer -Dexec.arguments=4,concurrent</pre>
 */
public class PipelineAnalyzer {

    private static final int CAPACITY = 10;
    private static final long PROGRESS_MILLIS = 500;

    public static void main(String[] args) throws IOException, InterruptedException {
        int workers = args.length > 0 ? Integer.parseInt(args[0]) : Runtime.getRuntime().availableProcessors();
        String type = args.length > 1 ? args[1] : "concurrent";
        long delayMillis = args.length > 2 ? Long.parseLong(args[2]) : 0;
        int maxSeconds = args.length > 3 ? Integer.parseInt(args[3]) : 60;

        long start = System.nanoTime();
        LineBuffer buffer = new LineBuffer(CAPACITY);
        Stats stats = Stats.create(type);

        LineReader reader = new LineReader(LogGenerator.LOG_FILE, buffer, workers);
        List<Thread> threads = new ArrayList<>();
        List<LineWorker> lineWorkers = new ArrayList<>();
        boolean cancelled = false;

        // TODO 3.3: add to "threads" a thread named "Reader" that runs "reader", and one thread
        //           for each worker, named "Worker-1", "Worker-2"... Keep the LineWorker objects
        //           in "lineWorkers". Print "analyzing..." with the configuration and start all
        //           the threads.

        // TODO 3.4: while some thread is alive (firstAlive):
        //   - Wait until that thread finishes, but no more than PROGRESS_MILLIS (join with a time).
        //   - If PROGRESS_MILLIS have passed since the last progress line, call printProgress().
        //   - If the analysis has taken more than maxSeconds, print "time limit reached:
        //     cancelling the analysis", interrupt all the threads, set "cancelled" and leave the loop.

        // TODO 3.5: wait until all the threads finish.

        long end = System.nanoTime();

        System.out.println();
        for (int i = 0; i < lineWorkers.size(); i++) {
            System.out.printf(Locale.ROOT, "Worker-%d processed %,d lines%n",
                    i + 1, lineWorkers.get(i).getLinesProcessed());
        }
        System.out.printf(Locale.ROOT, "The reader waited %,d times (buffer full) "
                        + "and the workers waited %,d times (buffer empty)%n",
                buffer.getFullWaits(), buffer.getEmptyWaits());

        if (cancelled) {
            System.out.printf(Locale.ROOT, "%nCANCELLED after %,d ms: only %,d lines analyzed%n",
                    SequentialAnalyzer.millis(start, end), stats.getLines());
            return;
        }
        Report.print(stats);
        Report.check(stats);
        System.out.printf(Locale.ROOT, "Total: %,d ms%n", SequentialAnalyzer.millis(start, end));
    }

    private static Thread firstAlive(List<Thread> threads) {
        for (Thread thread : threads) {
            if (thread.isAlive()) {
                return thread;
            }
        }
        return null;
    }

    /**
     * Example: {@code read 340,000 | analyzed 310,000 | buffer 10/10 | Reader WAITING | workers: RUNNABLE=3 BLOCKED=1}
     */
    private static void printProgress(LineReader reader, LineBuffer buffer, Stats stats, List<Thread> threads) {
        Map<Thread.State, Integer> workerStates = new TreeMap<>();
        for (Thread thread : threads.subList(1, threads.size())) {
            workerStates.merge(thread.getState(), 1, Integer::sum);
        }
        StringBuilder states = new StringBuilder();
        workerStates.forEach((state, count) -> states.append(' ').append(state).append('=').append(count));

        Log.print(Report.format("read %,d | analyzed %,d | buffer %d/%d | Reader %s | workers:%s",
                reader.getLinesRead(), stats.getLines(), buffer.size(), buffer.capacity(),
                threads.get(0).getState(), states));
    }
}
