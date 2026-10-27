package psp.web;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Opens connections to the server that never send a request, like the "speculative"
 * connections that browsers open in advance, or like a very slow client.
 * Run it, and while it runs, load a page in the browser.
 * <p>
 * Arguments: the number of connections (5), the seconds to keep them open (20) and the port (8080).
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.web.SilentClients -Dexec.arguments=5,20</pre>
 */
public class SilentClients {

    public static void main(String[] args) throws IOException, InterruptedException {
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 5;
        int seconds = args.length > 1 ? Integer.parseInt(args[1]) : 20;
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 8080;
        List<Socket> sockets = new ArrayList<>();
        try {
            for (int i = 0; i < count; i++) {
                sockets.add(new Socket("localhost", port));
            }
            System.out.printf("%d silent connections open for %d seconds. Load a page in the browser now.%n",
                    count, seconds);
            for (int s = seconds; s > 0; s--) {
                long alive = sockets.stream().filter(sk -> !isClosedByServer(sk)).count();
                System.out.printf("  %2d s left, %d connections still open%n", s, alive);
                Thread.sleep(1000);
            }
        } finally {
            for (Socket socket : sockets) {
                socket.close();
            }
        }
    }

    /** True if the server has closed the connection (a read returns -1 immediately). */
    private static boolean isClosedByServer(Socket socket) {
        try {
            socket.setSoTimeout(1);
            return socket.getInputStream().read() == -1;
        } catch (IOException e) {
            return false;   // timeout: the connection is still open
        }
    }
}
