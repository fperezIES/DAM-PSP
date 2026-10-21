package psp.logs;

import java.time.OffsetDateTime;

/**
 * One request of the access log of a web server.
 *
 * @param ip     address of the client
 * @param time   date and time of the request
 * @param method HTTP method: GET, POST...
 * @param path   requested path: /products/42
 * @param status HTTP status code: 200, 404...
 * @param bytes  size of the response
 * @param millis time that the server needed to answer, in milliseconds
 */
public record LogEntry(String ip, OffsetDateTime time, String method, String path,
                       int status, long bytes, long millis) {
}
