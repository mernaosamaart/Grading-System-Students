package Model;
import enums.AcademicTitle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Instructor extends Person {
    private AcademicTitle academicTitle;
    private String department;
    private final List<Courses> coursesTaught = new ArrayList<>();
    public Instructor(String id,String name,String email,String phone,AcademicTitle title,String department){
        super(id,name,email,phone);
        this.academicTitle=title;
        this.department=department;
    }
    @Override public String getRole()
    { return "Instructor"; }
    public AcademicTitle getAcademicTitle()
    { return academicTitle; }
    public void setAcademicTitle(AcademicTitle title)
    { this.academicTitle=title; }
    public String getDepartment(){ return department; }
    public void setDepartment(String department)
    { this.department=department; }
    public List<Courses> getCoursesTaught()
    { return Collections.unmodifiableList(coursesTaught); }
    public void addCourse(Courses course)
    { if(course!=null && !coursesTaught.contains(course))
         coursesTaught.add(course); }
    public void removeCourse(Courses course)
    { coursesTaught.remove(course); }
}
