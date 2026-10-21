package psp.logs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Builds the report of the statistics, saves the correct result and compares other results with it.
 */
public final class Report {

    /** The result of the sequential version, the one that is correct. */
    public static final Path EXPECTED_FILE = Path.of("expected.txt");

    private static final int TOP_IPS = 5;

    private Report() {
    }

    /** The report as text. Two analyses of the same file must give exactly the same text. */
    public static String summary(Stats stats) {
        StringBuilder sb = new StringBuilder();
        sb.append(format("Lines:            %,d%n", stats.getLines()));
        sb.append(format("Requests:         %,d%n", stats.getRequests()));
        sb.append(format("Malformed lines:  %,d%n", stats.getMalformed()));
        sb.append(format("Bytes sent:       %,d%n", stats.getBytes()));
        sb.append(format("Slowest request:  %,d ms%n", stats.getMaxMillis()));

        sb.append("Status codes:    ");
        new TreeMap<>(stats.getRequestsPerStatus())
                .forEach((status, count) -> sb.append(format(" %d=%,d", status, count)));
        sb.append(System.lineSeparator());

        sb.append(format("Requests per hour:%n"));
        long[] hours = stats.getRequestsPerHour();
        for (int h = 0; h < hours.length; h++) {
            sb.append(format("  %02dh %,9d", h, hours[h]));
            if (h % 6 == 5) {
                sb.append(System.lineSeparator());
            }
        }

        sb.append(format("Top %d IPs:%n", TOP_IPS));
        stats.getRequestsPerIp().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(TOP_IPS)
                .forEach(e -> sb.append(format("  %-16s %,d%n", e.getKey(), e.getValue())));
        return sb.toString();
    }

    public static void print(Stats stats) {
        System.out.println();
        System.out.print(summary(stats));
    }

    /** Saves the report as the correct result. Only the sequential version calls it. */
    public static void save(Stats stats) throws IOException {
        Files.writeString(EXPECTED_FILE, summary(stats));
        System.out.println();
        System.out.println("Correct result saved in " + EXPECTED_FILE);
    }

    /** Compares the report with the correct result and prints the lines that are different. */
    public static boolean check(Stats stats) throws IOException {
        System.out.println();
        if (!Files.exists(EXPECTED_FILE)) {
            System.out.println("Cannot check the result: run SequentialAnalyzer first to create "
                    + EXPECTED_FILE);
            return false;
        }
        List<String> expected = Files.readAllLines(EXPECTED_FILE);
        List<String> actual = summary(stats).lines().toList();

        List<String> differences = new ArrayList<>();
        for (int i = 0; i < Math.max(expected.size(), actual.size()); i++) {
            String e = i < expected.size() ? expected.get(i) : "";
            String a = i < actual.size() ? actual.get(i) : "";
            if (!e.equals(a)) {
                differences.add("  expected: " + e.strip());
                differences.add("  actual:   " + a.strip());
            }
        }
        if (differences.isEmpty()) {
            System.out.println("Check: same result as the sequential version -> OK");
            return true;
        }
        System.out.println("Check: the result is different from the sequential version -> ERROR");
        differences.forEach(System.out::println);
        return false;
    }

    /** Formats numbers always with the same separators (1,234,567), whatever the language of the computer. */
    public static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }
}
