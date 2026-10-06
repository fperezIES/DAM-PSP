package psp.taskmanager;

import java.util.Comparator;
import java.util.List;

/**
 * A snapshot of a system process: the data shown in the "System processes" table.
 * <p>
 * Asking the operating system for this information can be slow, so the snapshot is taken in a
 * background thread. The table only shows these values and never calls {@code info()} again.
 */
public record SystemProcess(long pid, String parentPid, String user, String command) {

    /** Reads the information of one process. Slow: call it from a background thread. */
    public static SystemProcess of(ProcessHandle handle) {
        ProcessHandle.Info info = handle.info();
        return new SystemProcess(
                handle.pid(),
                handle.parent().map(p -> String.valueOf(p.pid())).orElse("-"),
                info.user().orElse("?"),
                info.command().orElse(""));
    }

    /**
     * Returns the processes of the system whose command contains the filter (ignoring case),
     * sorted by PID. Slow: call it from a background thread.
     */
    public static List<SystemProcess> snapshot(String filter) {
        String lowerFilter = filter.toLowerCase();
        return ProcessHandle.allProcesses()
                .map(SystemProcess::of)
                .filter(p -> p.command().toLowerCase().contains(lowerFilter))
                .sorted(Comparator.comparingLong(SystemProcess::pid))
                .toList();
    }
}
