import io.javalin.security.RouteRole;

/** Who can use a route. Every route declares its roles. */
public enum Role implements RouteRole {
    ANYONE,     // without login: /health, /login
    USER,       // any user with a valid token
    ADMIN       // only administrators
}
