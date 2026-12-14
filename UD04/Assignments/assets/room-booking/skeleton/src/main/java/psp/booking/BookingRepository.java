package psp.booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/** Stores and reads the bookings of the database. */
public class BookingRepository {

    private static final String COLUMNS =
            "SELECT id, room_id, date, slot, booked_by, purpose, created_at FROM bookings";

    private final Database db;

    public BookingRepository(Database db) {
        this.db = db;
    }

    /**
     * Stores a new booking and returns it with its id.
     * The request has already been validated by the controller.
     *
     * @throws SlotTakenException if the room already has a booking in that slot
     */
    public Booking create(BookingRequest r) {
        String createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
        String purpose = r.purpose() == null ? "" : r.purpose().strip();
        // TODO 2.1: if the slot is taken, throw SlotTakenException; if not, INSERT the booking
        // and return it with the id that the database gives it (RETURNING id).
        // TODO 3.1: make it safe when many clients book the same slot at the same time.
        throw new UnsupportedOperationException("TODO 2.1");
    }

    /** The booking with that id, or an empty Optional. */
    public Optional<Booking> findById(long id) {
        // TODO 2.1
        throw new UnsupportedOperationException("TODO 2.1");
    }

    /**
     * The bookings ordered by date, slot and room. A null filter means "any":
     * find(null, null) returns all the bookings, find(3L, null) the bookings of room 3.
     */
    public List<Booking> find(Long roomId, String date) {
        // TODO 2.1: the values always go in parameters, never inside the SQL text.
        // Hint: WHERE (? IS NULL OR room_id = ?) ... and setObject() for a Long that can be null.
        throw new UnsupportedOperationException("TODO 2.1");
    }

    /** Deletes a booking. Returns false if it did not exist. */
    public boolean delete(long id) {
        // TODO 2.1
        throw new UnsupportedOperationException("TODO 2.1");
    }

    private static Booking toBooking(ResultSet rs) throws SQLException {
        return new Booking(rs.getLong("id"), rs.getLong("room_id"), rs.getString("date"),
                rs.getInt("slot"), rs.getString("booked_by"), rs.getString("purpose"),
                rs.getString("created_at"));
    }
}
