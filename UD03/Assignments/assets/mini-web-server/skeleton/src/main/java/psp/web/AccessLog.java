package psp.web;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Prints one line for each request, like the access log of a real web server.
 * <p>
 * Example:
 * {@code 10:15:02.317 [virtual-31] 127.0.0.1 "GET /index.html HTTP/1.1" 200 1,520 B 3 ms}
 */
public final class AccessLog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private AccessLog() {
    }

    /**
     * Prints one request. The request line can be {@code null} if the request was malformed.
     */
    public static void request(String client, String requestLine, int status, long bytes, long millis) {
        String request = requestLine == null ? "-" : '"' + requestLine + '"';
        print(String.format(Locale.ROOT, "%s %s %d %,d B %d ms", client, request, status, bytes, millis));
    }

    /** Prints an error that is not a response, such as a connection that failed. */
    public static void error(String client, String message) {
        print(client + " ERROR " + message);
    }

    /** Prints any message of the server. */
    public static void info(String message) {
        print(message);
    }

    private static void print(String message) {
        // printf() is synchronized: lines from different threads are never mixed
        System.out.printf("%s [%-10s] %s%n", LocalTime.now().format(TIME), threadName(), clean(message));
    }

    /**
     * Replaces the control characters (such as \r and \n) with '?'. The messages contain text
     * of the client: without this, a client could write fake lines in the log (log injection).
     */
    private static String clean(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        text.codePoints().forEach(c -> sb.appendCodePoint(Character.isISOControl(c) ? '?' : c));
        return sb.toString();
    }

    private static String threadName() {
        Thread t = Thread.currentThread();
        if (!t.getName().isEmpty()) {
            return t.getName();
        }
        return t.isVirtual() ? "virtual-" + t.threadId() : "thread-" + t.threadId();
    }
}
