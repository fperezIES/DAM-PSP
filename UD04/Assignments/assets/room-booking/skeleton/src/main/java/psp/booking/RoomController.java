package psp.booking;

import io.javalin.http.Context;

/** Handlers of /rooms. */
public class RoomController {

    private final RoomRepository rooms;

    public RoomController(RoomRepository rooms) {
        this.rooms = rooms;
    }

    /** GET /rooms, with the optional filters ?minCapacity=25 and ?computers=true */
    public void list(Context ctx) {
        // TODO 1.2: read the filters with queryParamAsClass(); minCapacity must be 0 or more (400 if not).
        throw new UnsupportedOperationException("TODO 1.2");
    }

    /** GET /rooms/{id} */
    public void get(Context ctx) {
        // TODO 1.2: 404 (NotFoundResponse) if the room does not exist
        throw new UnsupportedOperationException("TODO 1.2");
    }
}
