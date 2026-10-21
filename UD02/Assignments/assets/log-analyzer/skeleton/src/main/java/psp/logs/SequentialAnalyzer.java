package psp.logs;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;

/**
 * Analyzes the log with only one thread. Its result is the correct one: it saves it in
 * {@code expected.txt} so that the concurrent versions can compare their result with it.
 */
public class SequentialAnalyzer {

    public static void main(String[] args) throws IOException {
        long start = System.nanoTime();
        List<String> lines = Files.readAllLines(LogGenerator.LOG_FILE);
        long read = System.nanoTime();

        Stats stats = new UnsafeStats();
        for (String line : lines) {
            stats.process(line);
        }
        long end = System.nanoTime();

        Report.print(stats);
        Report.save(stats);
        System.out.printf(Locale.ROOT, "Reading: %,d ms | processing: %,d ms | total: %,d ms%n",
                millis(start, read), millis(read, end), millis(start, end));
    }

    static long millis(long fromNanos, long toNanos) {
        return (toNanos - fromNanos) / 1_000_000;
    }
}
