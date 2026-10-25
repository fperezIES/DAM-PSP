package psp.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Low-level helpers to read and write HTTP/1.x messages.
 * <p>
 * HTTP mixes text (the request line, the status line and the headers) and bytes (the body).
 * A {@code BufferedReader} would read ahead and keep part of the body in its buffer, so this
 * class reads the text lines byte by byte. Always wrap the socket stream in a
 * {@code BufferedInputStream} before you use it: reading byte by byte from the socket itself is slow.
 */
public final class HttpIO {

    /** End of line in HTTP. */
    public static final String CRLF = "\r\n";

    /** Longest line accepted, to protect the server from clients that never end a line. */
    public static final int MAX_LINE = 8192;

    private static final Map<Integer, String> REASONS = Map.ofEntries(
            Map.entry(200, "OK"),
            Map.entry(301, "Moved Permanently"),
            Map.entry(304, "Not Modified"),
            Map.entry(400, "Bad Request"),
            Map.entry(403, "Forbidden"),
            Map.entry(404, "Not Found"),
            Map.entry(405, "Method Not Allowed"),
            Map.entry(408, "Request Timeout"),
            Map.entry(500, "Internal Server Error"));

    private HttpIO() {
    }

    /**
     * Reads one line that ends with {@code \n} or {@code \r\n}, without the end of line.
     *
     * @return the line, or {@code null} if the stream ends before any byte of the line
     * @throws IOException if the line is longer than {@link #MAX_LINE} or the connection fails
     */
    public static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') {
                byte[] bytes = line.toByteArray();
                int length = bytes.length > 0 && bytes[bytes.length - 1] == '\r' ? bytes.length - 1 : bytes.length;
                return new String(bytes, 0, length, StandardCharsets.ISO_8859_1);
            }
            if (line.size() >= MAX_LINE) {
                throw new IOException("Line too long");
            }
            line.write(b);
        }
        return line.size() == 0 ? null : line.toString(StandardCharsets.ISO_8859_1);
    }

    /** The reason phrase of a status code: 200 -> "OK", 404 -> "Not Found"... */
    public static String reason(int status) {
        return REASONS.getOrDefault(status, "Unknown");
    }
}
