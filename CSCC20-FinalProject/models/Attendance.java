// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package models;

//import java.time.Duration;
import java.time.LocalDateTime;

public class Attendance {
   private final String employeeNo;
   private LocalDateTime timeIn;
   private LocalDateTime timeOut;
   private String remarks;
   private LocalDateTime shiftStart;
   private LocalDateTime shiftEnd;


   public Attendance(String var1, String var2) {
      this.employeeNo = var1;
   }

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

   public String getRemarks() {
      return this.remarks;
   }

   public String getEmployeeNumber() {
      return this.employeeNo;
   }

   public LocalDateTime getTimeIn() {
      return this.timeIn;
   }

   public LocalDateTime getTimeOut() {
      return this.timeOut;
   }

   //This should be on the dao
   //public long calculateDurationWorked() {
   //   return this.timeIn != null && this.timeOut != null ? Duration.between(this.timeIn, this.timeOut).toMinutes() : 0L;
   //}
}
