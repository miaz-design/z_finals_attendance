package app;

import models.Personnel;
import models.Attendance;
import dao.PersonnelDAO;
import java.sql.SQLException;
import database.DatabaseConnection;
import database.DatabaseInitializer;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Main entry point.
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {

        try (java.sql.Connection conn = DatabaseConnection.getConnection(null)) {

            DatabaseInitializer.initialize(conn);

            PersonnelDAO dao = new PersonnelDAO();

            Scanner scanner = new Scanner(System.in);
            Map<String, Attendance> attendanceRecords = new HashMap<>();
            boolean running = true;

            while (running) {
                System.out.println("\nAttendance Menu");
                System.out.println("1. Time In");
                System.out.println("2. Time Out");
                System.out.println("3. Show All Attendance");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                try {
                    switch (choice) {
                        case "1" -> {
                            Attendance attendance = getAttendanceRecord(
                                scanner, dao, attendanceRecords
                            );

                            if (attendance == null) {
                                break;
                            }

                            attendance.markTimeIn();
                            System.out.println("Employee: " + attendance.getEmployeeName());
                            System.out.println("Time in recorded at " + attendance.getTimeIn());
                        }
                        case "2" -> {
                            Attendance attendance = getAttendanceRecord(
                                scanner, dao, attendanceRecords
                            );

                            if (attendance == null) {
                                break;
                            }

                            attendance.markTimeOut();
                            System.out.println("Employee: " + attendance.getEmployeeName());
                            System.out.println("Time out recorded at " + attendance.getTimeOut());
                        }
                        case "3" -> {
                            if (attendanceRecords.isEmpty()) {
                                System.out.println("No attendance records yet.");
                                break;
                            }

                            System.out.println("\nAttendance Records");

                            for (Attendance attendance : attendanceRecords.values()) {
                                System.out.println("------------------------------");
                                System.out.println("Employee: " + attendance.getEmployeeName());
                                System.out.println("Employee ID: " + attendance.getEmployeeNumber());
                                System.out.println("Time in: " + attendance.getTimeIn());
                                System.out.println("Time out: " + attendance.getTimeOut());
                                System.out.println("Minutes worked: " + attendance.getMinutesWorked());
                            }
                        }
                        case "4" -> {
                            running = false;
                            System.out.println("Attendance program closed.");
                        }
                        default -> System.out.println("Invalid option. Please choose 1-4.");
                    }
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static Attendance getAttendanceRecord(
        Scanner scanner,
        PersonnelDAO dao,
        Map<String, Attendance> attendanceRecords
    ) throws SQLException {

        System.out.print("Enter employee ID: ");
        String employeeNumber = scanner.nextLine().trim();

        Personnel personnel = dao.getByEmployeeNumber(employeeNumber);

        if (personnel == null) {
            System.out.println("Employee ID not found: " + employeeNumber);
            return null;
        }

        String employeeName = personnel.getFirstName() + " " + personnel.getLastName();

        return attendanceRecords.computeIfAbsent(
            employeeNumber,
            id -> new Attendance(id, employeeName)
        );
    }
}