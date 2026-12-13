package Model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Student extends Person {
    private final List<Enrollment> registeredCourses = new ArrayList<>();
    public Student(String id,String name,String email,String phone)
    { super(id,name,email,phone); }
    @Override 
    public String getRole()
    { return "Student"; }
    
    public void addEnrollment(Enrollment enrollment) {
        registeredCourses.add(enrollment);
    }
    public List<Enrollment> getRegisteredCourses()
    { return Collections.unmodifiableList(registeredCourses); }
    public void registerCourse(Enrollment enrollment)
    {
        if(enrollment!=null && !registeredCourses.contains(enrollment))
             registeredCourses.add(enrollment);
    }
    public void removeEnrollment(Enrollment enrollment)
    { registeredCourses.remove(enrollment); }
    public double getCourseGrade(String courseCode){
        for(Enrollment e:registeredCourses)
         if(e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)
             && e.getStatus()==enums.EnrollmentStatus.ACTIVE && e.hasAllMarks())
             return e.calculateFinalGrade();
        return -1.0;
    }
    public double getTotalGrades(){
        double total=0;
        int count=0;
        for(Enrollment e:registeredCourses) 
            if(e.getStatus()==enums.EnrollmentStatus.ACTIVE && e.hasAllMarks())
                { total+=e.calculateFinalGrade(); count++; }
        return count==0?0:total;
    }
}
