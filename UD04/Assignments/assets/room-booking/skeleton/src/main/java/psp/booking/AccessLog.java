package psp.booking;

import io.javalin.http.Context;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Prints one line for each request: time, thread, method, path, status and duration. */
public class AccessLog {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private AccessLog() {
    }

    public static void print(Context ctx, float millis) {
        String query = ctx.queryString() == null ? "" : "?" + ctx.queryString();
        String thread = Thread.currentThread().getName();
        if (thread.isEmpty()) {
            thread = Thread.currentThread().isVirtual() ? "virtual" : "unnamed";
        }
        System.out.printf(Locale.ROOT, "%s [%-28s] %-6s %s %d %.1f ms%n",
                LocalTime.now().format(TIME), thread, ctx.method(), ctx.path() + query,
                ctx.status().getCode(), millis);
    }
}
