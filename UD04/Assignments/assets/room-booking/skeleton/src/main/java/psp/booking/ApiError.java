package psp.booking;

import java.util.List;

/**
 * The body of every error response of the service, so that clients always get the same format:
 * {"status":400,"message":"Invalid booking","details":["slot must be between 1 and 6"]}
 */
public record ApiError(int status, String message, List<String> details) {

    public ApiError(int status, String message) {
        this(status, message, List.of());
    }
}
