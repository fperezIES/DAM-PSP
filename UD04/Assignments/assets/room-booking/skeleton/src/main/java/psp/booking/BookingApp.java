package psp.booking;

import io.javalin.Javalin;

/**
 * The room booking service. Arguments: the port (8080) and the database file (bookings.db).
 * <pre>mvn compile exec:java -Dexec.arguments=8080,bookings.db</pre>
 */
public class BookingApp {

    /** What GET /health returns: {"status":"UP","database":"UP"} */
    public record Health(String status, String database) {
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        String file = args.length > 1 ? args[1] : "bookings.db";

        Database db = new Database(file);
        db.init();
        Javalin app = create(db, new ServiceStats());
        // TODO 3.5: orderly shutdown with Ctrl+C (a shutdown hook that calls app.stop())
        app.start(port);
        System.out.println("Room booking service on http://localhost:" + port + "/rooms (database: " + file + ")");
    }

    /** Creates the service with all its routes, without starting it. */
    public static Javalin create(Database db, ServiceStats stats) {
        RoomController rooms = new RoomController(new RoomRepository(db));
        BookingController bookings = new BookingController(new RoomRepository(db), new BookingRepository(db));

        return Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            // TODO 3.4: one virtual thread per request, instead of a pool of 250 threads
            // TODO 3.5: when it stops, wait up to 5 s for the requests that are running
            // A booking is a few hundred bytes: reject bigger bodies (413) to protect the memory
            config.http.maxRequestSize = 10_000;
            // PUT /bookings/1 exists for no method: 405 Method Not Allowed instead of 404
            config.http.prefer405over404 = true;

            // TODO 3.3: statistics and access log of every request (before + requestLogger)
            config.requestLogger.http((ctx, millis) -> AccessLog.print(ctx, millis));

            // TODO 1.2: the routes of /rooms
            // TODO 2.2: the routes of /bookings

            // TODO 3.3: GET /health and GET /status

            ErrorHandlers.register(config.routes);
        });
    }
}
