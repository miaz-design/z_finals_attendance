package app;

import database.DatabaseConnection;
import database.DatabaseInitializer;
import ui.AttendanceFrame;

import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection conn = DatabaseConnection.getConnection(null)) {

            // Initialize the HRIS database
            DatabaseInitializer.initialize(conn);

            // Open the attendance window
            SwingUtilities.invokeLater(() -> {
                AttendanceFrame frame = new AttendanceFrame();
                frame.setVisible(true);
            });

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}