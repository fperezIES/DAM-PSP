package psp.booking;

/**
 * The body of POST /bookings, sent by the client:
 * {"roomId":3,"date":"2026-12-01","slot":2,"bookedBy":"Ana García","purpose":"Exam of 2DAM"}
 * <p>
 * The attributes are wrapper types (Long, Integer), not primitives: if the client does not send
 * a field, its value is null and the service can say which field is missing.
 */
public record BookingRequest(Long roomId, String date, Integer slot, String bookedBy, String purpose) {
}
