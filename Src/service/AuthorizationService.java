package Service;
import Model.Person;
import Model.Student;
import Model.Instructor;
import Model.Administration;
import Model.Courses;
// import Repository.*;

import java.util.List;

public class AuthorizationService {

    private final GradingSystem gradingSystem;


    public AuthorizationService (GradingSystem gradingSystem) {
    this.gradingSystem = gradingSystem;
 }
    // Access adminstrator on system
    public boolean canManageStudents (Person user){
        return user instanceof Administration;
    }
    public boolean canManageInstructors (Person user){
        return user instanceof Administration;
    }
    public boolean canManageCourses (Person user){
        return user instanceof Administration;
    }
    public boolean canManageEnrollments (Person user){
        return user instanceof Administration;
    }


    // Access Istructor

    public boolean canViewAssignedCourses (Person user) {
        return user instanceof Instructor ;
    } 
   
    public boolean canRecordMarks(Person user, String courseCode) {
        if(user instanceof Administration ){
            return true;}
        if (!(user instanceof Administration)||courseCode == null){
            return false;}
        
        List<Courses> assignedCourses =gradingSystem.getCoursesByInstructor(user.getId());

        for (Courses course : assignedCourses) {

            if (course.getCourseCode().equalsIgnoreCase(courseCode)) {
                return true;
            }
        }

        return false;
    }

    public boolean canViewCourseStatistics(Person user, String courseCode) {
        return canRecordMarks(user, courseCode);
    }

    //student access 
    public boolean canViewOwnGrades(Person user){
        return user instanceof Student ;
    }
    public boolean canRegisterForCourse(Person user){
        return user instanceof Student ;
    }
    public boolean canWithdrawFromCourse(Person user){
        return user instanceof Student ;
    }



}
    

