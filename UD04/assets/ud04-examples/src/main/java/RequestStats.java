import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/** Counters of the service. Many request threads update them at the same time. */
public class RequestStats {

    private final long started = System.currentTimeMillis();
    private final AtomicLong requests = new AtomicLong();
    private final AtomicLong serverErrors = new AtomicLong();
    private final LongAdder totalMillis = new LongAdder();

    public void record(int status, float millis) {
        requests.incrementAndGet();
        if (status >= 500) {
            serverErrors.incrementAndGet();
        }
        totalMillis.add(Math.round(millis));
    }

    public Map<String, Object> snapshot() {
        long n = requests.get();
        return Map.of(
                "uptimeSeconds", (System.currentTimeMillis() - started) / 1000,
                "requests", n,
                "serverErrors", serverErrors.get(),
                "averageMillis", n == 0 ? 0 : (double) totalMillis.sum() / n);
    }
}
