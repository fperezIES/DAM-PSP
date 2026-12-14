package psp.booking;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Handlers of /bookings. */
public class BookingController {

    public static final int FIRST_SLOT = 1;
    public static final int LAST_SLOT = 6;
    public static final int MAX_NAME = 60;
    public static final int MAX_PURPOSE = 200;

    private final RoomRepository rooms;
    private final BookingRepository bookings;

    public BookingController(RoomRepository rooms, BookingRepository bookings) {
        this.rooms = rooms;
        this.bookings = bookings;
    }

    /** GET /bookings, with the optional filters ?roomId=3 and ?date=2026-12-01 */
    public void list(Context ctx) {
        // TODO 2.2: filters ?roomId=3 and ?date=2026-12-01 (400 if the date is not valid)
        throw new UnsupportedOperationException("TODO 2.2");
    }

    /** GET /bookings/{id} */
    public void get(Context ctx) {
        // TODO 2.2
        throw new UnsupportedOperationException("TODO 2.2");
    }

    /** POST /bookings: 201 with the new booking and its address in the Location header. */
    public void create(Context ctx) {
        // TODO 2.3: read the body, validate() it, create it; 201 with Location: /bookings/{id}
        throw new UnsupportedOperationException("TODO 2.3");
    }

    /** DELETE /bookings/{id}: 204 without body, or 404. */
    public void delete(Context ctx) {
        // TODO 2.4: 204 without body, or 404
        throw new UnsupportedOperationException("TODO 2.4");
    }

    /** Checks every field and reports all the problems at once, not only the first one. */
    void validate(BookingRequest r) {
        // TODO 2.3: collect ALL the problems in a list, then throw InvalidDataException("Invalid booking", problems)
        throw new UnsupportedOperationException("TODO 2.3");
    }

    /** The date, or null if the text is not a valid ISO date such as 2026-12-01. */
    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
