// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package models;

import java.time.LocalDate;
//import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

import dao.PersonnelDAO;
import models.Personnel;

public class Attendance {
   private final String employeeNo;
   private String employeeName;
   private LocalDateTime timeIn;
   private LocalDateTime timeOut;
   private LocalDateTime duration;
   private String remarks;
   private LocalDate workDate;
   private String day;
   private LocalDateTime shiftStart;
   private LocalDateTime shiftEnd;

   PersonnelDAO dao = new PersonnelDAO();

   public Attendance(String employeeNo) {
      this.employeeNo = employeeNo;
      try {
         Personnel employeeData = dao.getByEmployeeNumber(employeeNo);
         if (employeeData != null) {
            this.employeeName = employeeData.getFirstName() + " " + employeeData.getLastName();
         } else {
            System.out.println("Employee ID not found: " + employeeNo);
         }
      } catch (java.sql.SQLException e) {
         System.out.println("Database error: " + e.getMessage());
      }
   }

   public Attendance(String employeeNo, String employeeName, String timeIn, String timeOut, String duration, String remarks, String workDate, String day, String shiftStart, String shiftEnd) {
      this.employeeNo = employeeNo;
      this.employeeName = employeeName;
      this.timeIn = timeIn != null ? LocalDateTime.parse(timeIn) : null;
      this.timeOut = timeOut != null ? LocalDateTime.parse(timeOut) : null;
      this.duration = duration != null ? LocalDateTime.parse(duration) : null;
      this.remarks = remarks;
      this.workDate = workDate != null ? LocalDate.parse(workDate) : null;
      this.day = day;
      this.shiftStart = shiftStart != null ? LocalDateTime.parse(shiftStart) : null;
      this.shiftEnd = shiftEnd != null ? LocalDateTime.parse(shiftEnd) : null;
   }

   //public void getEmployeeName

   public void checkShiftTimes() {
      if (this.shiftStart == null) {
         System.out.println("Notice: Shift start time is not set. Please set the shift start time.");
      }
      if (this.shiftEnd == null) {
         System.out.println("Notice: Shift end time is not set. Please set the shift end time.");
      }
   }

   public void markTimeIn() {
      checkShiftTimes();

      if (this.timeIn != null) {
         throw new IllegalStateException("Employee has already timed in.");
      } else {
         this.timeIn = LocalDateTime.now();
      }
   }

   public void markTimeOut() {
      checkShiftTimes();

      if (this.timeIn == null) {
         throw new IllegalStateException("Employee must time in first.");
      } else if (this.timeOut != null) {
         throw new IllegalStateException("Employee has already timed out.");
      } else {
         this.timeOut = LocalDateTime.now();
      }
   }

   public void setRemarks(String remarks) {
      this.remarks = remarks;
   }

   public void quickSetShiftTimes() {
      this.shiftStart = LocalDate.now().atTime(LocalTime.of(8, 0));
      this.shiftEnd = LocalDate.now().atTime(LocalTime.of(17, 0));
   }

   public void setShiftStart(String hour, String minute) {
      this.shiftStart = LocalDate.now().atTime(LocalTime.of(Integer.parseInt(hour), Integer.parseInt(minute)));
   }

   public void setShiftEnd(String hour, String minute) {
      this.shiftEnd = LocalDate.now().atTime(LocalTime.of(Integer.parseInt(hour), Integer.parseInt(minute)));
   }

   public LocalDateTime getShiftStart() {
      return this.shiftStart;
   }

   public LocalDateTime getShiftEnd() {
      return this.shiftEnd;
   }

   public String getRemarks() {
      return this.remarks;
   }

   public String getEmployeeNumber() {
      return this.employeeNo;
   }

   public String getEmployeeName() {
      return this.employeeName;
   }

   public LocalDateTime getTimeIn() {
      return this.timeIn;
   }

   public LocalDateTime getTimeOut() {
      return this.timeOut;
   }

   public LocalDateTime getDuration() {
      return this.duration;
   }

   public LocalDate getWorkDate() {
      return this.workDate;
   }

   public String getDay() {
      return this.day;
   }
   //This should probably be on the dao
   //public long calculateDurationWorked() {
   //   return this.timeIn != null && this.timeOut != null ? Duration.between(this.timeIn, this.timeOut).toMinutes() : 0L;
   //}
}
