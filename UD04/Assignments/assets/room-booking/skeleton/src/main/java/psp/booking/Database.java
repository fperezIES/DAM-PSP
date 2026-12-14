package psp.booking;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite database of the service: a single file, without a server.
 * <p>
 * Each operation opens its own connection with {@link #connect()} and closes it with
 * try-with-resources. Opening a connection to SQLite is fast, and this way the threads
 * of the service never share a connection.
 */
public class Database {

    private final String url;

    public Database(String file) {
        this.url = "jdbc:sqlite:" + file;
    }

    /** Opens a new connection. The caller must close it (try-with-resources). */
    public Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");     // check REFERENCES (off by default in SQLite)
            // TODO 3.2: wait up to 5 s if another connection is writing
        }
        return connection;
    }

    /** Creates the tables and the rooms, if they do not exist yet. */
    public void init() {
        try (Connection connection = connect(); Statement st = connection.createStatement()) {
            // TODO 3.2: WAL mode, readers do not wait for the writer.
            // It is stored in the database file, so it is enough to set it once.
            for (String sql : readScript("/schema.sql")) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Health check: true if the database answers a trivial query. */
    public boolean isUp() {
        try (Connection connection = connect();
             Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    /** Reads a SQL script of the resources and splits it into statements. */
    private static String[] readScript(String resource) {
        try (InputStream in = Database.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + resource);
            }
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("--[^\\n]*", "");          // remove the comments
            return java.util.Arrays.stream(script.split(";"))
                    .map(String::strip)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
