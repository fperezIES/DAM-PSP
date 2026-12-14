package psp.booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Reads the rooms of the database. */
public class RoomRepository {

    private static final String COLUMNS = "SELECT id, name, capacity, computers FROM rooms";

    private final Database db;

    public RoomRepository(Database db) {
        this.db = db;
    }

    /**
     * The rooms with at least {@code minCapacity} places, ordered by id.
     * If {@code onlyComputers} is true, only the rooms with computers.
     */
    public List<Room> findAll(int minCapacity, boolean onlyComputers) {
        // TODO 1.1: a PreparedStatement with ? for the two filters. Use toRoom() for each row.
        // Wrap SQLException in DataAccessException.
        throw new UnsupportedOperationException("TODO 1.1");
    }

    /** The room with that id, or an empty Optional if it does not exist. */
    public Optional<Room> findById(long id) {
        // TODO 1.1
        throw new UnsupportedOperationException("TODO 1.1");
    }

    private static Room toRoom(ResultSet rs) throws SQLException {
        return new Room(rs.getLong("id"), rs.getString("name"),
                rs.getInt("capacity"), rs.getBoolean("computers"));
    }
}
