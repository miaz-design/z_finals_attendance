// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package models;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

import dao.PersonnelDAO;
import models.Personnel;

public class Attendance {
   private final String employeeNo;
   private String employeeName;
   private LocalTime timeIn;
   private LocalTime timeOut;
   private Duration duration;
   private String remarks;
   private LocalDate workDate;
   private String day;
   private LocalTime shiftStart;
   private LocalTime shiftEnd;

   PersonnelDAO dao = new PersonnelDAO();

   public Attendance(String employeeNo) {
      this.employeeNo = employeeNo;
      this.workDate = LocalDate.now();
      this.day = this.workDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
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

   // In Attendance.java
   public Attendance(String employeeNo, String employeeName, LocalTime timeIn, LocalTime timeOut, Duration duration, String remarks, LocalDate workDate, String day, LocalTime shiftStart, LocalTime shiftEnd) {
      this.employeeNo = employeeNo;
      this.employeeName = employeeName;
      this.timeIn = timeIn;
      this.timeOut = timeOut;
      this.duration = duration;
      this.remarks = remarks;
      this.workDate = workDate;
      this.day = day;
      this.shiftStart = shiftStart;
      this.shiftEnd = shiftEnd;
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

   public boolean hasShiftTimes() {
      return this.shiftStart != null && this.shiftEnd != null;
   }

      public void markTimeIn() {
      if (!hasShiftTimes()) {
         throw new IllegalStateException("Shift times must be set before timing in.");
      }
      if (this.timeIn != null) {
         throw new IllegalStateException("Employee has already timed in.");
      }
      this.timeIn = LocalTime.now().withNano(0);
      updateRemarks();
   }

   public void markTimeOut() {
      if (this.timeIn == null) {
         throw new IllegalStateException("Employee must time in first.");
      }
      if (this.timeOut != null) {
         throw new IllegalStateException("Employee has already timed out.");
      }
      this.timeOut = LocalTime.now().withNano(0);
      this.duration = Duration.between(this.timeIn, this.timeOut);
      updateRemarks();
   }

   private void updateRemarks() {
      StringBuilder sb = new StringBuilder();
      if (timeIn != null && timeIn.isAfter(shiftStart)) {
         sb.append("LATE");
      }
      if (timeOut != null && timeOut.isBefore(shiftEnd)) {
         if (sb.length() > 0) sb.append(", ");
         sb.append("UNDERTIME");
      } 
      this.remarks = sb.length() > 0 ? sb.toString() : null;
   }

   public void setRemarks(String remarks) {
      this.remarks = remarks;
   }

   public void quickSetShiftTimes() {
      this.shiftStart = LocalTime.of(8, 0);
      this.shiftEnd = LocalTime.of(17, 0);
   }

   public void setShiftStart(String hour, String minute) {
      this.shiftStart = LocalTime.of(Integer.parseInt(hour), Integer.parseInt(minute));
   }

   public void setShiftEnd(String hour, String minute) {
      this.shiftEnd = LocalTime.of(Integer.parseInt(hour), Integer.parseInt(minute));
   }

   public LocalTime getShiftStart() {
      return this.shiftStart;
   }

   public LocalTime getShiftEnd() {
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

   public LocalTime getTimeIn() {
      return this.timeIn;
   }

   public LocalTime getTimeOut() {
      return this.timeOut;
   }

   public Duration getDuration() {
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
