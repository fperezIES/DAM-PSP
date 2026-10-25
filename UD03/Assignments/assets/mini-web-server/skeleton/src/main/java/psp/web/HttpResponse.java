package psp.web;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * An HTTP response: status code, headers and body.
 * <p>
 * Examples:
 * <pre>
 * HttpResponse.file(Path.of("www/index.html"))
 * HttpResponse.html(200, Html.page("Hello", "&lt;h1&gt;Hello&lt;/h1&gt;"))
 * HttpResponse.error(404, "No such file: /photo.png")
 * </pre>
 */
public final class HttpResponse {

    private final int status;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private final byte[] body;

    public HttpResponse(int status, String contentType, byte[] body) {
        this.status = status;
        this.body = body;
        headers.put("Content-Type", contentType);
    }

    /** A response with the content of a file and its type. */
    public static HttpResponse file(Path file) throws IOException {
        return new HttpResponse(200, MimeTypes.of(file), Files.readAllBytes(file));
    }

    /** A response with an HTML page. */
    public static HttpResponse html(int status, String html) {
        return new HttpResponse(status, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8));
    }

    /** An error response with a small HTML page that explains the error. */
    public static HttpResponse error(int status, String message) {
        return html(status, Html.errorPage(status, message));
    }

    /** Adds a header, such as {@code Allow: GET}. Returns this response, to chain calls. */
    public HttpResponse header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public int status() {
        return status;
    }

    public byte[] body() {
        return body;
    }

    /**
     * Writes the response: status line, headers, empty line and body.
     */
    public void writeTo(OutputStream out) throws IOException {
        // TODO 1.3: build the head of the response:
        //             - the status line: "HTTP/1.1 200 OK" (use HttpIO.reason(status)),
        //             - one line for each header of the map "headers",
        //             - Content-Length (the number of BYTES of the body), Server: MiniWebServer/1.0
        //               and Connection: close,
        //             - an empty line.
        //           Every line ends with HttpIO.CRLF. Write the head converted to bytes with
        //           StandardCharsets.ISO_8859_1, then the body, and flush.
    }
}
