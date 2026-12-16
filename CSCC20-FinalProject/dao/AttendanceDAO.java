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
        String sql = "INSERT INTO 'attendance' ('name', 'employee_no', 'time_in', 'time_out', 'duration', 'remarks', 'work_date', 'day', 'shift_start', 'shift_end') VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("AttendanceDB");
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, attendance.getEmployeeName());
            stmt.setString(2, attendance.getEmployeeNumber());
            stmt.setString(3, attendance.getTimeIn() != null ? attendance.getTimeIn().toString() : null);
            stmt.setString(4, attendance.getTimeOut() != null ? attendance.getTimeOut().toString() : null);
            stmt.setString(5, attendance.getDuration() != null ? attendance.getDuration().toString() : null);
            stmt.setString(6, attendance.getRemarks());
            stmt.setString(7, attendance.getWorkDate() != null ? attendance.getWorkDate().toString() : null);
            stmt.setString(8, attendance.getDay());
            stmt.setString(9, attendance.getShiftStart().toString());
            stmt.setString(10, attendance.getShiftEnd().toString());
            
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
        String timeInStr = rs.getString("time_in");
        String timeOutStr = rs.getString("time_out");
        String durationStr = rs.getString("duration");
        String workDateStr = rs.getString("work_date");
        String shiftStartStr = rs.getString("shift_start");
        String shiftEndStr = rs.getString("shift_end");

        return new Attendance(
            rs.getString("employee_no"),
            rs.getString("name"),
            timeInStr != null ? LocalDateTime.parse(timeInStr) : null,
            timeOutStr != null ? LocalDateTime.parse(timeOutStr) : null,
            durationStr != null ? LocalDateTime.parse(durationStr) : null,
            rs.getString("remarks"),
            workDateStr != null ? LocalDate.parse(workDateStr) : null,
            rs.getString("day"),
            shiftStartStr != null ? LocalDateTime.parse(shiftStartStr) : null,
            shiftEndStr != null ? LocalDateTime.parse(shiftEndStr) : null
        );
    }
}