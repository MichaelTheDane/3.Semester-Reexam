package app.exceptions;

import java.sql.SQLException;

public class DatabaseException extends Exception {
    public DatabaseException(SQLException ex, String s) {
    }
}
