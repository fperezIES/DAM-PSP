import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Contacts in a SQLite database: a single file, without a server. */
public class SqliteContactRepository implements ContactRepository {

    private final String url;

    public SqliteContactRepository(String file) {
        this.url = "jdbc:sqlite:" + file;
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS contacts (
                        id    INTEGER PRIMARY KEY AUTOINCREMENT,
                        name  TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        email TEXT
                    )""");
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot create the database", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<Contact> findAll(String nameFilter) {
        String sql = "SELECT id, name, phone, email FROM contacts"
                + " WHERE ? IS NULL OR lower(name) LIKE '%' || lower(?) || '%' ORDER BY id";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nameFilter);
            ps.setString(2, nameFilter);
            try (ResultSet rs = ps.executeQuery()) {
                List<Contact> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(toContact(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Optional<Contact> findById(long id) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT id, name, phone, email FROM contacts WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toContact(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Contact create(NewContact data) {
        String sql = "INSERT INTO contacts (name, phone, email) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, data.name());
            ps.setString(2, data.phone());
            ps.setString(3, data.email());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Contact(rs.getLong("id"), data.name(), data.phone(), data.email());
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Optional<Contact> update(long id, NewContact data) {
        String sql = "UPDATE contacts SET name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, data.name());
            ps.setString(2, data.phone());
            ps.setString(3, data.email());
            ps.setLong(4, id);
            if (ps.executeUpdate() == 0) {
                return Optional.empty();
            }
            return Optional.of(new Contact(id, data.name(), data.phone(), data.email()));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM contacts WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Contact toContact(ResultSet rs) throws SQLException {
        return new Contact(rs.getLong("id"), rs.getString("name"), rs.getString("phone"), rs.getString("email"));
    }
}
