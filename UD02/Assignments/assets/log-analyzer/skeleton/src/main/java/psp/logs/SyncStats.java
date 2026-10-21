package psp.logs;

import java.util.Map;

/**
 * Thread-safe statistics with {@code synchronized}: only one thread at a time can change
 * or read them.
 */
public class SyncStats implements Stats {

    // TODO 2.1: write the same statistics as UnsafeStats, but thread-safe with synchronized.
    //           The getters of the maps and the array return copies, so that nobody can
    //           change the data without the lock.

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
