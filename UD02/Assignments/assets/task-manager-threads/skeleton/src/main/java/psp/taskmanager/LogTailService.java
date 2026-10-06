package psp.taskmanager;

import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.util.Duration;

import java.nio.file.Path;

/**
 * Follows a log file: every 500 ms, reads the text added since the last read.
 */
public class LogTailService extends ScheduledService<LogChunk> {

    private Path file;        // the file that is followed
    private long position;    // where the next read must start

    public LogTailService() {
        setPeriod(Duration.millis(500));

        // TODO 2.3: when a read succeeds, the next one must continue where it ended
        //           (LogChunk.nextPosition()). Be careful with the moment you update it.
    }

    /** Starts following a new file from the beginning. Call it from the JavaFX thread. */
    public void follow(Path newFile) {
        // TODO 2.2: store the file, go back to position 0 and restart the service
    }

    @Override
    protected Task<LogChunk> createTask() {
        // TODO 2.2: return a task that reads the new text of the file with LogChunk.read()
        return null;
    }
}
