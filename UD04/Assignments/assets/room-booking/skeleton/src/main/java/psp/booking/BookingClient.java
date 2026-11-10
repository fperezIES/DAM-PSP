package psp.booking;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Command line client of the booking service, made with {@link HttpClient}.
 * <pre>
 * rooms                                   list the rooms
 * bookings [date]                         list the bookings (of one day)
 * book roomId date slot name [purpose]    book a slot
 * cancel id                               cancel a booking
 * </pre>
 * The address of the service is in the environment variable BOOKING_URL
 * (default: http://localhost:8080). Exit codes: 0 OK, 1 error of the service, 2 network error.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.BookingClient -Dexec.arguments=rooms</pre>
 */
public class BookingClient {

    /** The service answered with an error (4xx or 5xx). */
    public static class ApiException extends Exception {
        private final ApiError error;

        public ApiException(ApiError error) {
            super(error.status() + " " + error.message());
            this.error = error;
        }

        public ApiError error() {
            return error;
        }
    }

    private final ObjectMapper json = new ObjectMapper();
    private final String base;
    // TODO 4.1: one HttpClient for the whole program, with a connect timeout of 3 s
    private final HttpClient http = null;

    public BookingClient(String base) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    public static void main(String[] args) {
        String base = System.getenv().getOrDefault("BOOKING_URL", "http://localhost:8080");
        BookingClient client = new BookingClient(base);
        try {
            client.run(args);
        } catch (ApiException e) {
            System.err.println("Error " + e.getMessage());
            e.error().details().forEach(d -> System.err.println("  - " + d));
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            usage();
            System.exit(1);
        } catch (Exception e) {
            // TODO 4.5: clear messages and exit code 2 for ConnectException (is the service running?),
            // HttpTimeoutException and other IOException, never a stack trace
            e.printStackTrace();
            System.exit(2);
        }
    }

    private void run(String[] args) throws IOException, InterruptedException, ApiException {
        if (args.length == 0) {
            throw new IllegalArgumentException("Missing command");
        }
        String[] params = Arrays.copyOfRange(args, 1, args.length);
        switch (args[0]) {
            case "rooms" -> printRooms(rooms());
            case "bookings" -> printBookings(bookings(params.length > 0 ? params[0] : null));
            case "book" -> {
                if (params.length < 4) {
                    throw new IllegalArgumentException("Usage: book roomId date slot name [purpose]");
                }
                Booking b = book(new BookingRequest(parseLong(params[0]), params[1], (int) parseLong(params[2]),
                        params[3], params.length > 4 ? params[4] : ""));
                System.out.println("Booked: id " + b.id() + ", room " + b.roomId() + ", " + b.date()
                        + ", slot " + b.slot());
            }
            case "cancel" -> {
                if (params.length != 1) {
                    throw new IllegalArgumentException("Usage: cancel id");
                }
                cancel(parseLong(params[0]));
                System.out.println("Booking " + params[0] + " cancelled");
            }
            default -> throw new IllegalArgumentException("Unknown command: " + args[0]);
        }
    }

    // TODO 4.3: one method for each operation of the API, with send() and Jackson

    public List<Room> rooms() throws IOException, InterruptedException, ApiException {
        // TODO 4.3
        throw new UnsupportedOperationException("TODO 4.3");
    }

    public List<Booking> bookings(String date) throws IOException, InterruptedException, ApiException {
        // TODO 4.3: encode the date with URLEncoder
        throw new UnsupportedOperationException("TODO 4.3");
    }

    public Booking book(BookingRequest request) throws IOException, InterruptedException, ApiException {
        // TODO 4.3
        throw new UnsupportedOperationException("TODO 4.3");
    }

    public void cancel(long id) throws IOException, InterruptedException, ApiException {
        // TODO 4.3
        throw new UnsupportedOperationException("TODO 4.3");
    }

    /**
     * Sends a request and returns the body of a successful response.
     * TODO 4.2: request timeout of 5 s, Accept header, JSON body (if any), and ApiException for 4xx and 5xx.
     */
    private String send(String method, String path, String body)
            throws IOException, InterruptedException, ApiException {
        // TODO 4.2
        throw new UnsupportedOperationException("TODO 4.2");
    }

    /** TODO 4.4: the ApiError of the body or, if the body is not one (a proxy, a crash...), a generic one. */
    private ApiError toError(HttpResponse<String> response) {
        // TODO 4.4
        return new ApiError(response.statusCode(), "HTTP error " + response.statusCode());
    }

    private static long parseLong(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + text);
        }
    }

    private static void printRooms(List<Room> rooms) {
        System.out.printf("%-4s %-20s %8s  %s%n", "ID", "NAME", "CAPACITY", "COMPUTERS");
        for (Room r : rooms) {
            System.out.printf(Locale.ROOT, "%-4d %-20s %8d  %s%n", r.id(), r.name(), r.capacity(),
                    r.computers() ? "yes" : "no");
        }
    }

    private static void printBookings(List<Booking> bookings) {
        System.out.printf("%-5s %-10s %4s %4s  %-20s %s%n", "ID", "DATE", "SLOT", "ROOM", "BOOKED BY", "PURPOSE");
        for (Booking b : bookings) {
            System.out.printf(Locale.ROOT, "%-5d %-10s %4d %4d  %-20s %s%n", b.id(), b.date(), b.slot(),
                    b.roomId(), b.bookedBy(), b.purpose());
        }
        System.out.println(bookings.size() + " bookings");
    }

    private static void usage() {
        System.err.println("""
                Commands:
                  rooms                                  list the rooms
                  bookings [date]                        list the bookings (of one day)
                  book roomId date slot name [purpose]   book a slot
                  cancel id                              cancel a booking""");
    }
}
