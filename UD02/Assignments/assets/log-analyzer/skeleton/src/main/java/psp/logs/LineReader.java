package psp.logs;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The producer: reads the file line by line and sends the lines to the workers in batches.
 * At the end, it sends one poison pill to each worker.
 */
public class LineReader implements Runnable {

    public static final int BATCH_SIZE = 1_000;

    private final Path file;
    private final BatchQueue queue;
    private final int workers;
    private volatile long linesRead;

    public LineReader(Path file, BatchQueue queue, int workers) {
        this.file = file;
        this.queue = queue;
        this.workers = workers;
    }

    @Override
    public void run() {
        try {
            try {
                readFile();
            } catch (IOException e) {
                Log.print("ERROR reading " + file + ": " + e.getMessage());
            }
            // Even after an error, the workers must receive the poison pill, or they wait forever
            for (int i = 0; i < workers; i++) {
                queue.put(BatchQueue.END);
            }
            Log.print(Report.format("finished: %,d lines read", linesRead));
        } catch (InterruptedException e) {
            Log.print(Report.format("interrupted after reading %,d lines", linesRead));
        }
    }

    private void readFile() throws IOException, InterruptedException {
        try (BufferedReader in = Files.newBufferedReader(file)) {
            List<String> batch = new ArrayList<>(BATCH_SIZE);
            String line;
            while ((line = in.readLine()) != null) {
                batch.add(line);
                if (batch.size() == BATCH_SIZE) {
                    queue.put(batch);
                    linesRead += batch.size();
                    batch = new ArrayList<>(BATCH_SIZE);
                }
            }
            if (!batch.isEmpty()) {
                queue.put(batch);
                linesRead += batch.size();
            }
        }
    }

    public long getLinesRead() {
        return linesRead;
    }
}
