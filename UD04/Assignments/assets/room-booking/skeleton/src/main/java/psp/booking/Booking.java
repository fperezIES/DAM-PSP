package psp.booking;

/**
 * A booking of a room for one slot of one day, as it is stored and returned by the service.
 * The dates are ISO texts: "2026-12-01" (date) and "2026-11-20T10:15:30Z" (createdAt).
 */
public record Booking(long id, long roomId, String date, int slot,
                      String bookedBy, String purpose, String createdAt) {
}
