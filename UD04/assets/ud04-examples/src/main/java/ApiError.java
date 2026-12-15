import java.util.List;

/** The body of every error: {"status":404,"message":"Contact 9 not found","details":[]} */
public record ApiError(int status, String message, List<String> details) {

    public ApiError(int status, String message) {
        this(status, message, List.of());
    }
}
