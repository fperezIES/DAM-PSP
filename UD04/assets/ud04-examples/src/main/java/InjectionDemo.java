import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** SQL injection with a Statement, and the same query with a PreparedStatement. Section 5.1. */
public class InjectionDemo {

    static final String URL = "jdbc:sqlite:injection-demo.db";

    /** NEVER do this: the text of the user becomes part of the SQL. */
    static int countUnsafe(String username) throws SQLException {
        String sql = "SELECT count(*) FROM users WHERE username = '" + username + "'";
        try (Connection c = DriverManager.getConnection(URL); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.getInt(1);
        }
    }

    /** Safe: the value travels separately from the SQL. */
    static int countSafe(String username) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement("SELECT count(*) FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        }
    }

    /** Creates the table of users with three rows (only the names matter here). */
    static void createUsers() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL); Statement st = c.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS users");
            st.executeUpdate("CREATE TABLE users (username TEXT PRIMARY KEY, password_hash TEXT, role TEXT)");
            st.executeUpdate("INSERT INTO users VALUES ('ana', 'x', 'USER'), ('luis', 'x', 'USER'), ('admin', 'x', 'ADMIN')");
        }
    }

    public static void main(String[] args) throws SQLException {
        createUsers();
        for (String input : new String[] {"ana", "x' OR '1'='1"}) {
            System.out.println("Input: " + input);
            System.out.println("  SQL: SELECT count(*) FROM users WHERE username = '" + input + "'");
            System.out.println("  unsafe -> " + countUnsafe(input));
            System.out.println("  safe   -> " + countSafe(input));
        }
    }
}
