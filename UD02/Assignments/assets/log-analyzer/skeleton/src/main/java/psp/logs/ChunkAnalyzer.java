package psp.logs;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Analyzes the log with several threads. It reads all the lines, splits them in as many
 * parts (chunks) as threads, and each thread analyzes its part.
 * <p>
 * Arguments: the number of threads and the type of stats (unsafe, sync or concurrent).
 * <pre>mvn compile exec:java -Dexec.mainClass=psp.logs.ChunkAnalyzer -Dexec.arguments=4,unsafe</pre>
 */
public class ChunkAnalyzer {

    public static void main(String[] args) throws IOException, InterruptedException {
        int workers = args.length > 0 ? Integer.parseInt(args[0]) : Runtime.getRuntime().availableProcessors();
        String type = args.length > 1 ? args[1] : "unsafe";

        long start = System.nanoTime();
        List<String> lines = Files.readAllLines(LogGenerator.LOG_FILE);
        long read = System.nanoTime();

        Stats stats = Stats.create(type);
        System.out.printf(Locale.ROOT, "Analyzing %,d lines with %d threads and %s stats%n",
                lines.size(), workers, type);

        List<Thread> threads = new ArrayList<>();

        // TODO 1.3: split "lines" in "workers" parts of the same size (the last one can be smaller).
        //           Use lines.subList(from, to): it does not copy the lines.
        //           Create one thread for each part, named "Worker-1", "Worker-2"...
        //           Each thread calls stats.process(line) for each line of its part, and at the end
        //           prints "processed N lines" with Log.print().
        //           Start all the threads and wait until all of them finish.

        long end = System.nanoTime();

        Report.print(stats);
        Report.check(stats);
        System.out.printf(Locale.ROOT, "Reading: %,d ms | processing: %,d ms | total: %,d ms%n",
                SequentialAnalyzer.millis(start, read), SequentialAnalyzer.millis(read, end),
                SequentialAnalyzer.millis(start, end));
    }
}
