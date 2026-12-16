package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:database/hris.db";
    //private static final String AttendanceDB = "jdbc:sqlite:database/attendanceUpdated.db";

    public static Connection getConnection(String dbUrl) throws SQLException {

        if (dbUrl != null && !dbUrl.isEmpty()) {
            return DriverManager.getConnection(dbUrl);
        } else {
            //default
            return DriverManager.getConnection(URL);
        }
    }
}