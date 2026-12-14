package psp.booking;

/** The room already has a booking in that slot. The service answers 409 Conflict. */
public class SlotTakenException extends RuntimeException {

    public SlotTakenException(long roomId, String date, int slot) {
        super("Room " + roomId + " is already booked on " + date + ", slot " + slot);
    }
}
