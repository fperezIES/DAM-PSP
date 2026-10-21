package psp.logs;

import java.util.Map;

/**
 * Thread-safe statistics without locks: atomic variables and {@code ConcurrentHashMap}.
 */
public class ConcurrentStats implements Stats {

    // TODO 2.2: write the same statistics as UnsafeStats, thread-safe but without synchronized:
    //   - the counters with AtomicLong,
    //   - the maximum with updateAndGet(),
    //   - the maps with ConcurrentHashMap and merge(),
    //   - the requests per hour with an array of 24 AtomicLong.

    @Override
    public void add(LogEntry entry) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void addMalformed() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public long getRequests() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public long getMalformed() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public long getBytes() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public long getMaxMillis() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Map<Integer, Long> getRequestsPerStatus() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public long[] getRequestsPerHour() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Map<String, Long> getRequestsPerIp() {
        throw new UnsupportedOperationException("TODO");
    }
}
