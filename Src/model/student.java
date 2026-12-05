  
 package Model;
 import java.util.ArrayList;
 import java.util.Collections;
 import java.util.List;

import java.time.LocalDate;

 public class Student extends Person{   
    private List<Enrollment> registeredCourses; 

    public Student (String id,String name,String email, String phone){
      super(id , name, email,phone);
      this.registeredCourses=new ArrayList<>();
    }

@Override
 public String getRole(){
   return "Student";
 }

 public List<Enrollment> getRegisteredCourses();{
  return Collections.unmodifiableList(registeredCourses);
 }

  public void setRegisteredCourses(List<Enrollment> registeredCourses){
    if (registeredCourses== null){
      this.registeredCourses=new ArrayList<>();
    }
      else{
        this.registeredCourses=new ArrayList<>(registeredCourses);
      }
    }

    public void registerCourse(Course course){
      if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        for (Enrollment enrollment : registeredCourses) {
            if (enrollment.getCourse().getCourseCode().equalsIgnoreCase(course.getCourseCode())
                    && !enrollment.isWithdrawn()) {
                throw new IllegalStateException("Already registered in course: " + course.getCourseCode());
            }
        }
        String enrollmentId = getId() + "-" + course.getCourseCode();
        Enrollment enrollment = new Enrollment(enrollmentId, this, course, LocalDate.now());
        registeredCourses.add(enrollment);
    }

    public void withdrawCourse(Course course){
      if (course==null){
        throw new IllegalArgumentException("Course cannot be null.");
      }
      for (Enrollment enrollment : registeredCourses) {
            if (enrollment.getCourse().getCourseCode().equalsIgnoreCase(course.getCourseCode())
                    && !enrollment.isWithdrawn()) {
                enrollment.withdraw();
                return;
       }
    }

    throw new IllegalArgumentException("Active enrollment not found for course:"+course.getCourseCode());
  }

  public double getCoursegrade(String courseCode){
    if (courseCode== null|| courseCode.isBlank()){
      throw new IllegalArgumentException("Course code cannot be empty.");
    }

    for (Enrollment enrollment : registeredCourses) {
            if (enrollment.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return enrollment.calculateFinalGrade();
            }
  }
  throw new IllegalArgumentException("student is not enrolled in course:"+ courseCode);

 }
   
 public double getTotalGrades(){
  double total = 0.0;
  for (Enrollment enrollment : registeredCourses) {
            if (!enrollment.isWithdrawn()) {
                total += enrollment.calculateFinalGrade();
            }
        }
        return total;
      }
 }




