package Model;
import java.util.List;
import Service.GradingSystem;

public class Administration extends Person{
  private GradingSystem gradingSystem;
  private String adminLevel;


public Administration(String id, String name, String email, String phone,GradingSystem gradingSystem) {
    super(id, name, email, phone);
    this.adminLevel = "Admin";
    this.gradingSystem = gradingSystem;
}


 public void assignInstructor(Courses course , Instructor instructor){
   course.setInstructor(instructor);
   }

 public void addCourse(Courses course){
      gradingSystem.addCourse(course);
  if (!gradingSystem.addCourse(course)) {
            throw new IllegalArgumentException("Course could not be added.");
        };
  }

  public String getAdminLevel (){
    return adminLevel;
  }
  
  public void deleteCourse(String courseCode){
    gradingSystem.deleteCourse(courseCode);
  }

  public List<Courses> getAllCourses(){
    return gradingSystem.getAllCourses();
  }

@Override 
 public String getRole(){
   return "Administration";
 }

}
