package psp.web;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeMap;

/**
 * An HTTP request: the request line and the headers. The requests of this server have no body.
 * <p>
 * Example: for {@code GET /img/logo.svg?v=2 HTTP/1.1}, the method is {@code GET}, the target is
 * {@code /img/logo.svg?v=2} and the version is {@code HTTP/1.1}.
 *
 * @param method  the method, such as {@code GET}
 * @param target  the requested path, as the client sent it (it can contain a query and %-escapes)
 * @param version the version of the protocol, such as {@code HTTP/1.1}
 * @param headers the headers; the names are case-insensitive ({@code host} finds {@code Host})
 */
public record HttpRequest(String method, String target, String version, Map<String, String> headers) {

    private static final int MAX_HEADERS = 100;

    /** The request line, as it arrived: {@code GET /index.html HTTP/1.1}. */
    public String requestLine() {
        return method + " " + target + " " + version;
    }

    /** The value of a header, or {@code null} if the request does not have it. */
    public String header(String name) {
        return headers.get(name);
    }

    /**
     * Reads a request from the stream: the request line, and the headers until the empty line.
     *
     * @return the request, or {@code null} if the client closed the connection without sending anything
     * @throws HttpException with status 400 if the request is malformed
     */
    public static HttpRequest read(InputStream in) throws IOException, HttpException {
        // TODO 1.1: read the request line with HttpIO.readLine(in).
        //           If it is null, return null.
        //           It must have three parts separated by spaces, and the third one must start
        //           with "HTTP/". If not, throw new HttpException(400, "Malformed request line").

        // TODO 1.2: read the headers until an empty line. Each header is "Name: value".
        //           Store them in a TreeMap with String.CASE_INSENSITIVE_ORDER, without the
        //           spaces around the name and the value. A line without ':' is a 400 error.
        //           Accept at most MAX_HEADERS headers (400 error if there are more).
        //           Return a new HttpRequest.
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        return null;
    }
}
