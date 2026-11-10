package psp.booking;

import java.time.Instant;
import java.util.Map;

/**
 * Statistics of the service, for GET /status. Many request threads update them at the
 * same time, so every attribute must be atomic or concurrent.
 */
public class ServiceStats {

    /** What GET /status returns, as JSON. */
    public record Report(long uptimeSeconds, long requests, int activeRequests,
                         int maxActiveRequests, double averageMillis, Map<Integer, Long> statusCodes) {
    }

    private final Instant started = Instant.now();
    // TODO 3.3: the counters (AtomicLong, AtomicInteger, LongAdder, ConcurrentHashMap)

    /** A request starts. Called in a before handler. */
    public void begin() {
        // TODO 3.3: active requests and the maximum (accumulateAndGet)
    }

    /** A request has ended with that status, after that time. Called by the request logger. */
    public void end(int status, float millis) {
        // TODO 3.3
    }

    public long requests() {
        return 0;     // TODO 3.3
    }

    public Report report() {
        // TODO 3.3
        return new Report(0, 0, 0, 0, 0, Map.of());
    }
}
