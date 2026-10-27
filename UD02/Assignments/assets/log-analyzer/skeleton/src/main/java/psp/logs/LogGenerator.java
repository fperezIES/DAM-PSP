package psp.logs;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/**
 * Generates the file {@code access.log} with the access log of an online shop during one week.
 * <p>
 * Arguments: the seed (your NIA, the student identification number) and the number of lines (default 2,000,000).
 * The same seed always generates the same file.
 * <pre>mvn compile exec:java -Dexec.arguments=10976831</pre>
 */
public class LogGenerator {

    public static final Path LOG_FILE = Path.of("access.log");

    private static final int DEFAULT_LINES = 2_000_000;
    private static final int IPS = 5_000;
    private static final int PRODUCTS = 500;
    private static final OffsetDateTime START =
            OffsetDateTime.of(2026, 10, 12, 0, 0, 0, 0, ZoneOffset.ofHours(2));
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    /** Relative traffic of each hour of the day: quiet at night, busy in the evening. */
    private static final double[] TRAFFIC = {
            3, 2, 1, 1, 1, 1, 2, 4, 6, 8, 9, 10, 11, 10, 9, 9, 10, 11, 12, 14, 15, 13, 9, 5};

    private static final String[] STATIC_FILES = {
            "/css/shop.css", "/js/app.js", "/js/cart.js", "/img/logo.png", "/img/banner.jpg",
            "/favicon.ico"};
    private static final String[] PAGES = {"/", "/products", "/cart", "/checkout", "/login", "/search"};
    private static final String[] ATTACKS = {"/wp-login.php", "/admin", "/.env", "/phpmyadmin/"};

    private final Random random;
    private final String[] ips = new String[IPS];

    public LogGenerator(long seed) {
        random = new Random(seed);
        for (int i = 0; i < IPS; i++) {
            ips[i] = (10 + random.nextInt(200)) + "." + random.nextInt(256) + "."
                    + random.nextInt(256) + "." + (1 + random.nextInt(254));
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Usage: LogGenerator <seed> [lines]");
            System.out.println("Example: ./mvnw compile exec:java -Dexec.arguments=10976831");
            return;
        }
        long seed = Long.parseLong(args[0]);
        int lines = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_LINES;

        long start = System.nanoTime();
        new LogGenerator(seed).generate(LOG_FILE, lines);
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.printf(Locale.ROOT, "%s: %,d lines, %,d MB, generated in %,d ms (seed %d)%n",
                LOG_FILE, lines, Files.size(LOG_FILE) / 1_000_000, millis, seed);
    }

    public void generate(Path file, int lines) throws IOException {
        double totalTraffic = 0;
        for (double t : TRAFFIC) {
            totalTraffic += t;
        }
        // Average seconds between two requests, so that the log covers one week
        double meanGap = 7 * 86_400.0 / lines * totalTraffic / TRAFFIC.length;
        double seconds = 0;

        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            for (int i = 0; i < lines; i++) {
                OffsetDateTime time = START.plusSeconds((long) seconds);
                String line = randomLine(time);
                if (random.nextInt(1000) == 0) {
                    line = broken(line);
                }
                out.write(line);
                out.newLine();
                seconds += -Math.log(1 - random.nextDouble()) * meanGap / TRAFFIC[time.getHour()];
            }
        }
    }

    private String randomLine(OffsetDateTime time) {
        // A few clients make most of the requests
        String ip = ips[(int) (IPS * Math.pow(random.nextDouble(), 3))];
        String method = "GET";
        String path;
        int status = 200;
        long bytes;
        double millis = Math.exp(random.nextGaussian() * 0.7 + Math.log(30));

        int kind = random.nextInt(100);
        if (kind < 40) {
            path = STATIC_FILES[random.nextInt(STATIC_FILES.length)];
            bytes = path.startsWith("/img") ? 20_000 + random.nextInt(300_000) : 2_000 + random.nextInt(60_000);
            millis /= 4;
            if (random.nextInt(4) == 0) {
                status = 304;
                bytes = 0;
            }
        } else if (kind < 70) {
            path = "/products/" + (1 + (int) (PRODUCTS * Math.pow(random.nextDouble(), 2)));
            bytes = 8_000 + random.nextInt(40_000);
            if (random.nextInt(40) == 0) {
                status = 404;
                bytes = 1_200;
            }
        } else if (kind < 85) {
            path = PAGES[random.nextInt(PAGES.length)];
            bytes = 5_000 + random.nextInt(30_000);
            if (path.equals("/checkout") || path.equals("/login")) {
                method = random.nextInt(3) == 0 ? "GET" : "POST";
                millis *= 3;
                if (method.equals("POST") && random.nextInt(10) == 0) {
                    status = path.equals("/login") ? 401 : 302;
                }
            }
        } else if (kind < 98) {
            path = "/api/stock/" + (1 + random.nextInt(PRODUCTS));
            method = random.nextInt(5) == 0 ? "PUT" : "GET";
            bytes = 100 + random.nextInt(900);
        } else {
            path = ATTACKS[random.nextInt(ATTACKS.length)];
            status = random.nextInt(5) == 0 ? 403 : 404;
            bytes = 1_200;
            millis /= 3;
        }

        if (status == 200 && random.nextInt(400) == 0) {
            status = 500;
            millis *= 20;
        }
        if (random.nextInt(20_000) == 0) {
            millis = 5_000 + random.nextInt(25_000);   // a very slow request
        }

        return ip + " - - [" + TIME.format(time) + "] \"" + method + " " + path + " HTTP/1.1\" "
                + status + " " + bytes + " " + Math.max(1, Math.round(millis));
    }

    /** Cuts the line before the end of the request, like a log that was written halfway. */
    private String broken(String line) {
        return line.substring(0, 10 + random.nextInt(line.indexOf(" HTTP/") - 10));
    }
}
