package psp.booking;

import io.javalin.config.RoutesConfig;
import io.javalin.http.HttpResponseException;
import io.javalin.validation.ValidationException;

import java.util.List;

/**
 * Turns every exception into a JSON response with the format of {@link ApiError}.
 * The client never receives a stack trace: it gives information to attackers.
 */
public class ErrorHandlers {

    private ErrorHandlers() {
    }

    public static void register(RoutesConfig routes) {
        // Given: NotFoundResponse, BadRequestResponse... of Javalin, and unknown routes (404)
        routes.exception(HttpResponseException.class, (e, ctx) ->
                ctx.status(e.getStatus()).json(new ApiError(e.getStatus(), e.getMessage())));

        // pathParamAsClass("id", Long.class) with "abc", queryParamAsClass(...).check(...)
        routes.exception(ValidationException.class, (e, ctx) -> {
            List<String> problems = e.getErrors().entrySet().stream()
                    .map(entry -> {
                        var error = entry.getValue().getFirst();
                        String text = error.getMessage().equals("TYPE_CONVERSION_FAILED")
                                ? "invalid value '" + error.value + "'"
                                : error.getMessage();
                        return entry.getKey() + ": " + text;
                    })
                    .toList();
            ctx.status(400).json(new ApiError(400, "Invalid parameter", problems));
        });

        // TODO 2.5: JacksonException (invalid JSON body) -> 400, InvalidDataException -> 400 with
        // its problems in details, SlotTakenException -> 409. Always with an ApiError.

        // Anything else is a bug or a problem of the server: log it, but do not show it
        routes.exception(Exception.class, (e, ctx) -> {
            System.err.println("Error in " + ctx.method() + " " + ctx.path() + ": " + e);
            e.printStackTrace();
            ctx.status(500).json(new ApiError(500, "Internal server error"));
        });
    }
}
