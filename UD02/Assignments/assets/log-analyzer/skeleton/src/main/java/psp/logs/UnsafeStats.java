package psp.logs;

import java.util.HashMap;
import java.util.Map;

/**
 * Statistics WITHOUT synchronization. They are correct when only one thread uses them.
 */
public class UnsafeStats implements Stats {

    private long requests;
    private long malformed;
    private long bytes;
    private long maxMillis;
    private final Map<Integer, Long> requestsPerStatus = new HashMap<>();
    private final long[] requestsPerHour = new long[24];
    private final Map<String, Long> requestsPerIp = new HashMap<>();

    @Override
    public void add(LogEntry entry) {
        requests++;
        bytes += entry.bytes();
        if (entry.millis() > maxMillis) {
            maxMillis = entry.millis();
        }
        requestsPerStatus.merge(entry.status(), 1L, Long::sum);
        requestsPerHour[entry.time().getHour()]++;
        requestsPerIp.merge(entry.ip(), 1L, Long::sum);
    }

    @Override
    public void addMalformed() {
        malformed++;
    }

    @Override
    public long getRequests() {
        return requests;
    }

    @Override
    public long getMalformed() {
        return malformed;
    }

    @Override
    public long getBytes() {
        return bytes;
    }

    @Override
    public long getMaxMillis() {
        return maxMillis;
    }

    @Override
    public Map<Integer, Long> getRequestsPerStatus() {
        return requestsPerStatus;
    }

    @Override
    public long[] getRequestsPerHour() {
        return requestsPerHour;
    }

    @Override
    public Map<String, Long> getRequestsPerIp() {
        return requestsPerIp;
    }
}
