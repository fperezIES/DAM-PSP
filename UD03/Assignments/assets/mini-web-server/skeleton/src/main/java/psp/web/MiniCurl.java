package psp.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.file.Path;

/**
 * A small HTTP client, like {@code curl}, made with a socket.
 * <p>
 * Usage: {@code MiniCurl [-i] [-o file] url}
 * <ul>
 *     <li>{@code -i}: print the status line and the headers before the body.</li>
 *     <li>{@code -o file}: save the body in a file instead of printing it.</li>
 * </ul>
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.web.MiniCurl -Dexec.arguments=-i,http://localhost:8080/</pre>
 * The exit code is 0 if the status is lower than 400, 1 if it is an HTTP error and 2 if there is
 * a network error.
 */
public class MiniCurl {

    public static void main(String[] args) {
        boolean includeHead = false;
        Path output = null;
        String url = null;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-i" -> includeHead = true;
                case "-o" -> output = Path.of(args[++i]);
                default -> url = args[i];
            }
        }
        if (url == null) {
            System.err.println("Usage: MiniCurl [-i] [-o file] url");
            System.exit(2);
        }
        try {
            System.exit(get(URI.create(url), includeHead, output));
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid URL: " + e.getMessage());
        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + e.getMessage());
        } catch (ConnectException e) {
            System.err.println("Connection refused: is the server running?");
        } catch (SocketTimeoutException e) {
            System.err.println("Timeout: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
        }
        System.exit(2);
    }

    /**
     * Sends a GET request and prints or saves the response.
     *
     * @return the exit code: 0 if the status is lower than 400, 1 if not
     */
    static int get(URI uri, boolean includeHead, Path output) throws IOException {
        // TODO 2.1: check that the scheme is "http" (if not, throw IllegalArgumentException).
        //           Get the host, the port (80 if the URL has none) and the path with its query
        //           (getRawPath() and getRawQuery(); an empty path is "/").

        // TODO 2.2: create a Socket, connect with a timeout of 5 seconds and set a read timeout
        //           of 10 seconds. Close it at the end (try-with-resources).

        // TODO 2.3: send the request: "GET <path> HTTP/1.0", and the headers Host (with the port
        //           if the URL has one: "localhost:8080"), User-Agent: MiniCurl/1.0 and
        //           Accept: */*, and an empty line. Every line ends with HttpIO.CRLF.
        //           HTTP/1.0 asks the server to send the body in one piece and close the connection.

        // TODO 2.4: wrap the input stream in a BufferedInputStream. Read the status line and the
        //           headers with HttpIO.readLine(), until the empty line. Get the status code from
        //           the status line and the value of Content-Length, if there is one.
        //           With -i, print the status line, the headers and an empty line.

        // TODO 2.5: copy the body to the file of -o, or to System.out, with copy().
        //           The body can be binary: copy bytes, do not convert them to text.

        // TODO 2.6: print a summary in System.err: "200 OK, 1,520 bytes in 12 ms".
        //           Return 1 if the status is 400 or more, and 0 if not.

        return 2;
    }

    /** Copies {@code length} bytes, or everything until the end of the stream if length is -1. */
    private static long copy(InputStream in, OutputStream out, long length) throws IOException {
        if (length < 0) {
            return in.transferTo(out);
        }
        byte[] buffer = new byte[8192];
        long copied = 0;
        while (copied < length) {
            int read = in.read(buffer, 0, (int) Math.min(buffer.length, length - copied));
            if (read == -1) {
                throw new IOException("Connection closed after " + copied + " of " + length + " bytes");
            }
            out.write(buffer, 0, read);
            copied += read;
        }
        return copied;
    }
}
