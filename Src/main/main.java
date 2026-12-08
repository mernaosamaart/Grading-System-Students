package main;
import Service.GradingSystem;
import Model.*;
import enums.*;
public class main {
 public static void main(String[] args){
  GradingSystem system=new GradingSystem();
  System.out.println("STUDENT GRADING SYSTEM");
  System.out.println("Students loaded: "+system.getAllStudents().size());
  System.out.println("Instructors loaded: "+system.getAllInstructors().size());
  System.out.println("Courses loaded: "+system.getAllCourses().size());
  System.out.println("Enrollments loaded: "+system.getAllEnrollments().size());
  if(!system.getAllStudents().isEmpty()){
   Student s=system.getAllStudents().get(0);
   System.out.println("Sample student: "+s.getId()+" - "+s.getName());
   System.out.printf("Current GPA: %.2f / 4.00%n",system.getGPA(s.getId()));
  }
  System.out.println("Academic data is loaded from the Data CSV files.");
 }
}
