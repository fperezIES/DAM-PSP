package psp.logs;

import java.util.Map;

/**
 * Statistics of the access log. All the threads that analyze the log add their results here.
 */
public interface Stats {

    /** Counts a valid request. */
    void add(LogEntry entry);

    /** Counts a line that is not valid. */
    void addMalformed();

    long getRequests();

    long getMalformed();

    long getBytes();

    /** The time of the slowest request, in milliseconds. */
    long getMaxMillis();

    /** Number of requests of each status code: 200=1500, 404=30... */
    Map<Integer, Long> getRequestsPerStatus();

    /** Number of requests of each hour of the day: position 0 is 00:00-00:59... */
    long[] getRequestsPerHour();

    /** Number of requests of each IP address. */
    Map<String, Long> getRequestsPerIp();

    /** Lines analyzed: valid requests and malformed lines. */
    default long getLines() {
        return getRequests() + getMalformed();
    }

    /** Parses a line and counts it. The parsing is done outside any lock. */
    default void process(String line) {
        LogEntry entry = LogParser.parse(line);
        if (entry == null) {
            addMalformed();
        } else {
            add(entry);
        }
    }

    /** Creates the statistics of a type: "unsafe", "sync" or "concurrent". */
    static Stats create(String type) {
        return switch (type) {
            case "unsafe" -> new UnsafeStats();
            case "sync" -> new SyncStats();
            case "concurrent" -> new ConcurrentStats();
            default -> throw new IllegalArgumentException(
                    "Unknown type of stats: " + type + ". Use unsafe, sync or concurrent");
        };
    }
}
