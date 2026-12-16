package dao;

import models.Attendance;
import database.DatabaseConnection;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AttendanceDAO {
    public boolean insertAttendance(Attendance attendance) {
        String sql = "INSERT INTO 'attendance' ('name', 'employee_no', 'work_date', 'day', 'shift_start', 'shift_end') VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("AttendanceDB");
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, attendance.getEmployeeName());
            stmt.setString(2, attendance.getEmployeeNumber());
            stmt.setString(3, LocalDate.now().toString());
            stmt.setString(4, LocalDate.now().getDayOfWeek().toString());
            stmt.setString(5, attendance.getShiftStart().toString());
            stmt.setString(6, attendance.getShiftEnd().toString());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting attendance: " + e.getMessage());
            return false;
        }
    }

    public Attendance getAttendanceByEmployeeNumber(String employeeNumber) {
        String sql = "SELECT * FROM 'attendance' WHERE employee_no = ?";
        try (Connection conn = DatabaseConnection.getConnection("AttendanceDB");
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(2, employeeNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttendance(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving attendance: " + e.getMessage());
        }
        return null;
    }

    public Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        String employeeNo = rs.getString("employee_no");
        Attendance attendance = new Attendance(employeeNo);
        return attendance;
    }
}