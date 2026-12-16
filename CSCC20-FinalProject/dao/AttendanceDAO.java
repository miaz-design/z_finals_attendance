package dao;

import models.Attendance;
import models.Personnel;
import database.DatabaseConnection;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AttendanceDAO {
    private static final String ATTENDANCE_URL = "jdbc:sqlite:database/attendanceUpdated.sqlite";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
        public boolean insertAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (name, employee_no, time_in, time_out, duration, remarks, work_date, day, shift_start, shift_end) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection(ATTENDANCE_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, attendance.getEmployeeName());
            stmt.setString(2, attendance.getEmployeeNumber());
            stmt.setString(3, formatTime(attendance.getTimeIn()));
            stmt.setString(4, formatTime(attendance.getTimeOut()));
            stmt.setString(5, formatDuration(attendance.getDuration()));
            stmt.setString(6, attendance.getRemarks());
            stmt.setString(7, attendance.getWorkDate().toString());
            stmt.setString(8, attendance.getDay());
            stmt.setString(9, formatTime(attendance.getShiftStart()));
            stmt.setString(10, formatTime(attendance.getShiftEnd()));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting attendance: " + e.getMessage());
            return false;
        }
    }

        public boolean updateTimeOut(Attendance attendance) {
        String sql = "UPDATE attendance SET time_out = ?, duration = ?, remarks = ? WHERE employee_no = ? AND work_date = ?";
        try (Connection conn = DatabaseConnection.getConnection(ATTENDANCE_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, formatTime(attendance.getTimeOut()));
            stmt.setString(2, formatDuration(attendance.getDuration()));
            stmt.setString(3, attendance.getRemarks());
            stmt.setString(4, attendance.getEmployeeNumber());
            stmt.setString(5, attendance.getWorkDate().toString());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating time out: " + e.getMessage());
            return false;
        }
    }

    public List<Attendance> getAttendanceByEmployeeNumber(String employeeNumber) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE employee_no = ? ORDER BY work_date DESC, login_no DESC";
        try (Connection conn = DatabaseConnection.getConnection(ATTENDANCE_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employeeNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving attendance: " + e.getMessage());
        }
        return list;
    }

    public List<Attendance> getAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance ORDER BY work_date DESC, login_no DESC";
        try (Connection conn = DatabaseConnection.getConnection(ATTENDANCE_URL);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving all attendance: " + e.getMessage());
        }
        return list;
    }

    public Attendance getTodayAttendance(String employeeNumber) {
        for (Attendance a : getAttendanceByEmployeeNumber(employeeNumber)) {
            if (LocalDate.now().equals(a.getWorkDate())) {
                return a;
            }
        }
        return null;
    }

    public Attendance getLatestAttendance(String employeeNumber) {
        List<Attendance> list = getAttendanceByEmployeeNumber(employeeNumber);
        return list.isEmpty() ? null : list.get(0);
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
            timeInStr != null ? LocalTime.parse(timeInStr) : null,
            timeOutStr != null ? LocalTime.parse(timeOutStr) : null,
            durationStr != null ? parseDuration(durationStr) : null,
            rs.getString("remarks"),
            workDateStr != null ? LocalDate.parse(workDateStr) : null,
            rs.getString("day"),
            shiftStartStr != null ? LocalTime.parse(shiftStartStr) : null,
            shiftEndStr != null ? LocalTime.parse(shiftEndStr) : null
        );
    }

    public Attendance login(String employeeNumber) {
        Attendance today = getTodayAttendance(employeeNumber);
        if (today != null) {
            return today;
        }

        Attendance latest = getLatestAttendance(employeeNumber);

        String name = null;
        try {
            Personnel p = new PersonnelDAO().getByEmployeeNumber(employeeNumber);
            if (p != null) {
                name = p.getFirstName() + " " + p.getLastName();
            }
        } catch (SQLException e) {
            System.out.println("Error checking HRIS: " + e.getMessage());
        }

        if (name == null && latest != null) {
            name = latest.getEmployeeName();
        }
        if (name == null) {
            return null;
        }

        LocalDate now = LocalDate.now();
        return new Attendance(
            employeeNumber,
            name,
            null, null, null, null,
            now,
            now.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
            latest != null ? latest.getShiftStart() : null,
            latest != null ? latest.getShiftEnd() : null
        );
    }

    private String formatTime(LocalTime t) {
        return t != null ? t.format(TIME_FMT) : null;
    }

    private String formatDuration(Duration d) {
        if (d == null) return null;
        long s = d.getSeconds();
        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    private Duration parseDuration(String s) {
        return Duration.between(LocalTime.MIDNIGHT, LocalTime.parse(s));
    }
}