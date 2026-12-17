package ui;

import dao.AttendanceDAO;
import models.Attendance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AttendanceFrame extends JFrame {

    private AttendanceDAO attendanceDAO;
    private JTextField employeeNumberField;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    private DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("hh:mm:ss a");

    public AttendanceFrame() {

        attendanceDAO = new AttendanceDAO();

        setTitle("HRIS - Attendance Management");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
        loadAttendanceRecords();
    }

    private void createInterface() {

        setLayout(new BorderLayout(10, 10));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JLabel titleLabel = new JLabel("Attendance Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Employee input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        inputPanel.add(new JLabel("Employee Number:"));

        employeeNumberField = new JTextField(18);
        inputPanel.add(employeeNumberField);

        JButton timeInButton = new JButton("Time In");
        JButton timeOutButton = new JButton("Time Out");
        JButton refreshButton = new JButton("Refresh Records");

        inputPanel.add(timeInButton);
        inputPanel.add(timeOutButton);
        inputPanel.add(refreshButton);

        topPanel.add(inputPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Attendance table
        String[] columns = {
                "Employee Number",
                "Employee Name",
                "Date",
                "Day",
                "Time In",
                "Time Out",
                "Duration",
                "Remarks"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setRowHeight(25);
        attendanceTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 15, 15)
        );

        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        timeInButton.addActionListener(e -> timeIn());
        timeOutButton.addActionListener(e -> timeOut());
        refreshButton.addActionListener(e -> loadAttendanceRecords());
    }

    private void timeIn() {

        String employeeNumber = employeeNumberField.getText().trim();

        if (employeeNumber.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter an employee number."
            );
            return;
        }

        Attendance attendance = attendanceDAO.login(employeeNumber);

        if (attendance == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Employee number not found."
            );
            return;
        }

        try {
            // Set the default shift if no shift is saved yet
            if (!attendance.hasShiftTimes()) {
                attendance.quickSetShiftTimes();
            }

            attendance.markTimeIn();

            boolean saved = attendanceDAO.insertAttendance(attendance);

            if (saved) {
                JOptionPane.showMessageDialog(
                        this,
                        "Time In recorded successfully at "
                                + formatTime(attendance.getTimeIn())
                );

                loadAttendanceRecords();
                employeeNumberField.setText("");

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save attendance record."
                );
            }

        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void timeOut() {

        String employeeNumber = employeeNumberField.getText().trim();

        if (employeeNumber.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter an employee number."
            );
            return;
        }

        Attendance attendance =
                attendanceDAO.getTodayAttendance(employeeNumber);

        if (attendance == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No Time In record found for today."
            );
            return;
        }

        try {
            attendance.markTimeOut();

            boolean updated = attendanceDAO.updateTimeOut(attendance);

            if (updated) {
                JOptionPane.showMessageDialog(
                        this,
                        "Time Out recorded successfully at "
                                + formatTime(attendance.getTimeOut())
                );

                loadAttendanceRecords();
                employeeNumberField.setText("");

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to update attendance record."
                );
            }

        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadAttendanceRecords() {

        tableModel.setRowCount(0);

        List<Attendance> records = attendanceDAO.getAllAttendance();

        for (Attendance attendance : records) {

            Object[] row = {
                    attendance.getEmployeeNumber(),
                    attendance.getEmployeeName(),
                    attendance.getWorkDate(),
                    attendance.getDay(),
                    formatTime(attendance.getTimeIn()),
                    formatTime(attendance.getTimeOut()),
                    formatDuration(attendance),
                    attendance.getRemarks() == null
                            ? "On Time"
                            : attendance.getRemarks()
            };

            tableModel.addRow(row);
        }
    }

    private String formatTime(LocalTime time) {

        if (time == null) {
            return "-";
        }

        return time.format(timeFormat);
    }

    private String formatDuration(Attendance attendance) {

        if (attendance.getDuration() == null) {
            return "-";
        }

        long hours = attendance.getDuration().toHours();
        long minutes = attendance.getDuration().toMinutesPart();
        long seconds = attendance.getDuration().toSecondsPart();

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );
    }
}