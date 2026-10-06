package psp.kitchen;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Prints messages with the time and the name of the thread that prints them.
 * <p>
 * Example: {@code 10:15:02.317 [Cook-1    ] prepared #5 Burger}
 */
public final class Log {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private Log() {
    }

    public static void print(String message) {
        // printf() is synchronized: lines from different threads are never mixed
        System.out.printf("%s [%-10s] %s%n",
                LocalTime.now().format(TIME), Thread.currentThread().getName(), message);
    }
}
