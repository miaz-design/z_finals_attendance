// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
package models;

import java.time.Duration;
import java.time.LocalDateTime;

public class Attendance {
   private final String employeeNumber;
   private final String employeeName;
   private LocalDateTime timeIn;
   private LocalDateTime timeOut;

   public Attendance(String var1, String var2) {
      this.employeeNumber = var1;
      this.employeeName = var2;
   }

   public void markTimeIn() {
      if (this.timeIn != null) {
         throw new IllegalStateException("Employee has already timed in.");
      } else {
         this.timeIn = LocalDateTime.now();
      }
   }

   public void markTimeOut() {
      if (this.timeIn == null) {
         throw new IllegalStateException("Employee must time in first.");
      } else if (this.timeOut != null) {
         throw new IllegalStateException("Employee has already timed out.");
      } else {
         this.timeOut = LocalDateTime.now();
      }
   }

   public String getEmployeeNumber() {
      return this.employeeNumber;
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

   public long getMinutesWorked() {
      return this.timeIn != null && this.timeOut != null ? Duration.between(this.timeIn, this.timeOut).toMinutes() : 0L;
   }
}
