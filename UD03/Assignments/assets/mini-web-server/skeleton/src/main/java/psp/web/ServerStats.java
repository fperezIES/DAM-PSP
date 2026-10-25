package psp.web;

import java.time.Instant;

/**
 * Statistics of the server, updated by all the threads at the same time and shown in /status.
 */
public class ServerStats {

    private final Instant started = Instant.now();

    // TODO 4.1: thread-safe counters:
    //             - requests: the number of responses sent,
    //             - bytes: the bytes of all the bodies sent,
    //             - active: the connections that are open now,
    //             - maxActive: the maximum number of connections open at the same time,
    //             - one counter for each status code (200, 404...).

    public void connectionOpened() {
        // TODO 4.1
    }

    public void connectionClosed() {
        // TODO 4.1
    }

    public void responseSent(int status, long bodyBytes) {
        // TODO 4.1
    }

    public long requests() {
        // TODO 4.1
        return 0;
    }

    /**
     * The HTML of the status page.
     */
    public String toHtml() {
        // TODO 4.2: a page with a table: uptime (in seconds), requests, bytes sent, active
        //           connections, maximum active connections, and the requests of each status
        //           code in order (200, 304, 404...). Use Html.page().
        return Html.page("Server status", "<h1>Server status</h1>\n<p>Not implemented yet. Started at "
                + started + "</p>");
    }
}
