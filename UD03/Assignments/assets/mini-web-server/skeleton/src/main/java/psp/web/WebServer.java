package psp.web;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

/**
 * A small web server that serves the files of a folder.
 * <p>
 * Arguments: the port (8080), the folder (www) and the mode: single (one thread), pool (a pool
 * of 4 threads) or virtual (one virtual thread per connection).
 * <pre>mvn compile exec:java -Dexec.arguments=8080,www,virtual</pre>
 */
public class WebServer {

    /** Time that a client has to send its request. */
    static final int READ_TIMEOUT_MS = 5000;

    private final StaticFiles files;
    private final ServerStats stats = new ServerStats();
    private final Set<Socket> openSockets = ConcurrentHashMap.newKeySet();
    private volatile ServerSocket serverSocket;
    private volatile boolean running = true;

    public WebServer(Path root) throws IOException {
        this.files = new StaticFiles(root);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        Path root = Path.of(args.length > 1 ? args[1] : "www");
        String mode = args.length > 2 ? args[2] : "virtual";

        WebServer server = new WebServer(root);

        // TODO 3.4: register a shutdown hook that calls stop() and then waits (at most 5 seconds)
        //           until the main thread finishes.

        server.start(port, mode);
    }

    /**
     * Accepts connections until stop() is called, and attends each one with the executor of the mode.
     */
    public void start(int port, String mode) throws IOException {
        // TODO 1.5: create the ServerSocket and accept connections in a loop. In level 1,
        //           call handle() directly for each client (one client at a time).
        //           Print "Serving <folder> on http://localhost:<port>/ (mode: <mode>)" with
        //           AccessLog.info() when the server starts.
        // TODO 3.1: attend each connection with the ExecutorService of createExecutor(mode).
        // TODO 3.4: save the ServerSocket in serverSocket and each client socket in openSockets,
        //           and repeat while running is true. When stop() closes the ServerSocket,
        //           accept() throws SocketException: if running is false, it is not an error.
        //           At the end, print "Server stopped after N requests".
    }

    /**
     * Stops the server: no more connections, and the open ones are closed.
     */
    public void stop() {
        // TODO 3.4: set running to false, close the ServerSocket and every socket of openSockets.
    }

    static ExecutorService createExecutor(String mode) {
        // TODO 3.1: "single" -> one thread; "pool" -> a fixed pool of 4 threads;
        //           "virtual" -> one virtual thread per task. Any other mode is an
        //           IllegalArgumentException.
        throw new UnsupportedOperationException("TODO 3.1");
    }

    /**
     * Attends one connection: reads one request, sends one response and closes the connection.
     */
    void handle(Socket client) {
        long start = System.nanoTime();
        String address = client.getInetAddress().getHostAddress();
        try (client) {
            // TODO 3.2: set a read timeout of READ_TIMEOUT_MS. If the client does not send its
            //           request in time (SocketTimeoutException), close the connection without
            //           an answer and without an error in the log.

            // TODO 1.5: wrap the streams of the socket in a BufferedInputStream and a
            //           BufferedOutputStream. Read the request, get the response with respond()
            //           and write it. If read() returns null, return without answering.
            //           If there is an HttpException, answer with HttpResponse.error().
            //           Print one line in the access log with AccessLog.request(): use the time
            //           since "start" in milliseconds.

            // TODO 4.1: count the response in stats.

        } catch (IOException e) {
            AccessLog.error(address, e.getMessage());
        } finally {
            // TODO 3.4 and 4.1: remove the socket from openSockets and count the closed connection.
            // TODO 4.1: count the opened connection at the beginning of this method.
        }
    }

    /**
     * Decides the response for a request.
     */
    HttpResponse respond(HttpRequest request) throws HttpException {
        // TODO 1.5: only GET is allowed: other methods get a 405 error with the header "Allow: GET".

        // TODO 4.2: the target /status answers with the page of stats.toHtml().

        // TODO 1.5: find the file with files.resolve() and answer with HttpResponse.file().
        //           If the file cannot be read (IOException), it is a 500 error.

        return HttpResponse.error(500, "Not implemented yet");
    }
}
