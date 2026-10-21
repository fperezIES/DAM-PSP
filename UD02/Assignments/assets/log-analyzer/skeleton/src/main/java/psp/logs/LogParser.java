package psp.logs;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts a line of the access log into a {@link LogEntry}.
 * <p>
 * Example of line:
 * {@code 203.0.113.45 - - [20/Oct/2026:14:03:21 +0200] "GET /products/42 HTTP/1.1" 200 5123 87}
 * <p>
 * This class is thread-safe: it has no attributes that change, and {@link Pattern} and
 * {@link DateTimeFormatter} can be shared by several threads.
 */
public final class LogParser {

    private static final Pattern LINE = Pattern.compile(
            "^(\\S+) \\S+ \\S+ \\[([^\\]]+)\\] \"(\\S+) (\\S+) [^\"]*\" (\\d{3}) (\\d+) (\\d+)$");

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    private LogParser() {
    }

    /** Returns the entry of the line, or {@code null} if the line is not valid. */
    public static LogEntry parse(String line) {
        Matcher m = LINE.matcher(line);
        if (!m.matches()) {
            return null;
        }
        try {
            return new LogEntry(m.group(1), OffsetDateTime.parse(m.group(2), TIME), m.group(3),
                    m.group(4), Integer.parseInt(m.group(5)), Long.parseLong(m.group(6)),
                    Long.parseLong(m.group(7)));
        } catch (DateTimeParseException | NumberFormatException e) {
            return null;
        }
    }
}
