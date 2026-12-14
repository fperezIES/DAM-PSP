package psp.booking;

import java.sql.SQLException;

/**
 * An unexpected error of the database. It is unchecked, so the handlers do not need
 * "throws SQLException": the error handler of the service turns it into a 500 response.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(SQLException cause) {
        super(cause.getMessage(), cause);
    }
}
