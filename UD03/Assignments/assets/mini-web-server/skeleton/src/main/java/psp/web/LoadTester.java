package psp.web;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Simulates many users that load the gallery page (the HTML and its 12 images) at the same time.
 * Like a browser, each user requests the images in parallel.
 * <p>
 * Before the users, it can open some silent connections that never send a request, like the
 * connections that browsers open in advance or a client with a very bad network.
 * <p>
 * Arguments: the number of users (20), the number of silent connections (0) and the port (8080).
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.web.LoadTester -Dexec.arguments=20,2</pre>
 */
public class LoadTester {

    public static void main(String[] args) throws IOException {
        int users = args.length > 0 ? Integer.parseInt(args[0]) : 20;
        int silent = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        int port = args.length > 2 ? Integer.parseInt(args[2]) : 8080;
        List<String> images = IntStream.rangeClosed(1, 12)
                .mapToObj(i -> String.format(Locale.ROOT, "/img/photo-%02d.png", i)).toList();
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();

        List<Socket> silentSockets = new ArrayList<>();
        for (int i = 0; i < silent; i++) {
            silentSockets.add(new Socket("localhost", port));
        }
        System.out.printf("%d users load /gallery.html and its %d images (%d silent connections)...%n",
                users, images.size(), silent);
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int u = 0; u < users; u++) {
                pool.submit(() -> {
                    get(port, "/gallery.html", ok, errors);
                    try (ExecutorService parallel = Executors.newVirtualThreadPerTaskExecutor()) {
                        images.forEach(path -> parallel.submit(() -> get(port, path, ok, errors)));
                    }
                });
            }
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        for (Socket socket : silentSockets) {
            socket.close();
        }
        int total = ok.get() + errors.get();
        System.out.printf(Locale.ROOT, "%,d requests in %,d ms: %,d OK, %,d errors (%.0f requests/s)%n",
                total, millis, ok.get(), errors.get(), total * 1000.0 / Math.max(millis, 1));
    }

    private static void get(int port, String path, AtomicInteger ok, AtomicInteger errors) {
        try (Socket socket = new Socket("localhost", port)) {
            socket.setSoTimeout(60_000);
            OutputStream out = socket.getOutputStream();
            String request = "GET " + path + " HTTP/1.1\r\nHost: localhost\r\nUser-Agent: LoadTester\r\n\r\n";
            out.write(request.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
            InputStream in = socket.getInputStream();
            String response = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
            (response.startsWith("HTTP/1.1 200") ? ok : errors).incrementAndGet();
        } catch (IOException e) {
            errors.incrementAndGet();
        }
    }
}
