import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Opaque tokens: random strings that the server remembers, with the user and an expiry time. */
public class TokenService {

    public record Session(String username, Role role, Instant expiresAt) {
    }

    private static final Duration LIFETIME = Duration.ofHours(1);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    /** Creates a new token for a user who has just logged in. */
    public String create(String username, Role role) {
        byte[] bytes = new byte[32];                                   // 256 random bits
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(username, role, Instant.now().plus(LIFETIME)));
        return token;
    }

    /** The session of a token, if the token exists and has not expired. */
    public Optional<Session> find(String token) {
        if (token == null) {
            return Optional.empty();
        }
        Session session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(session.expiresAt())) {
            sessions.remove(token);                                    // expired: forget it
            return Optional.empty();
        }
        return Optional.of(session);
    }

    /** Logout: the token stops working at once. */
    public void revoke(String token) {
        sessions.remove(token);
    }
}
