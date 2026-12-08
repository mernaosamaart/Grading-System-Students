package Model;
// import Repository.InstructorRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Instructor extends Person{
  private String department;
    private final List<Courses> coursesTaught = new ArrayList<>();    public Instructor(String id,String name,String email,String phone,AcademicTitle title,String department){        super(id,name,email,phone); this.academicTitle=title;        this.department=department;    }    @Override public String getRole()    { return "Instructor"; }    public AcademicTitle getAcademicTitle()    { return academicTitle; }    public void setAcademicTitle(AcademicTitle title)    { this.academicTitle=title; }    public String getDepartment(){ return department; }    public void setDepartment(String department)    { this.department=department; }    public List<Courses> getCoursesTaught()    { return Collections.unmodifiableList(coursesTaught); }    public void addCourse(Courses course)    { if(course!=null && !coursesTaught.contains(course))         coursesTaught.add(course); }    public void removeCourse(Courses course)    { coursesTaught.remove(course); }  private String academicTitle;
   private final List<Course> coursesTaught = new ArrayList<>();   


public Instructor (String id,String name,String email,String phone,String department,String academicTitle){
      super(id,name,email,phone);   
      this.department = department;
      this.academicTitle = academicTitle;
        
}

@Override 
 public String getRole(){
   return "Instructor";
 }

public String getDepartment (){
    return this.department;}
public void setDepartment (String department){
    this.department=department;}

public String getAcademicTitle (){
    return this.academicTitle;}
public void setAcademicTitle (String academicTitle){
    this.academicTitle=academicTitle;
}

 public List<Course> getCoursesTaught() {
        return Collections.unmodifiableList(coursesTaught);
    }

    
    void assignCourse(Course course) {
        if (!coursesTaught.contains(course)) coursesTaught.add(course);
        course.setInstructorInternal(this);
    }

    void unassignCourse(Course course) {
        coursesTaught.remove(course);
        if (course.getInstructor() == this) course.setInstructorInternal(null);
    }

    
    public List<Student> getStudents(String courseCode) {
        Course course = findOwnCourse(courseCode);
        List<Student> students = new ArrayList<>();
        for (Enrollment e : course.getEnrollments()) {
            if (e.isActive()) students.add(e.getStudent());
        }
        return students;
    }

    /** Records one mark for one assessment of one student in one of this instructor's courses. */
    public void setGrade(String studentId, String courseCode, String assessmentId, double mark) {
        Course course = findOwnCourse(courseCode);

        Assessment assessment = course.findAssessment(assessmentId);
        if (assessment == null) {
            throw new IllegalArgumentException("Assessment not found: " + assessmentId);
        }

        Enrollment enrollment = null;
        for (Enrollment e : course.getEnrollments()) {
            if (e.isActive() && e.getStudent().getId().equals(studentId)) {
                enrollment = e;
                break;
            }
        }
        if (enrollment == null) throw new StudentNotFoundException(studentId);

        enrollment.addMark(assessment, mark);   // throws InvalidMarkException if out of range
    }

    /** Average, highest, lowest, pass rate and grade distribution for one of this instructor's courses. */
    public CourseStatistics getCourseStatistics(String courseCode) {
        Course course = findOwnCourse(courseCode);

        List<Double> grades = new ArrayList<>();
        for (Enrollment e : course.getEnrollments()) {
            // Skip withdrawn students, and students with no marks yet (no data is not a zero)
            if (e.isActive() && e.hasMarks()) grades.add(e.calculateFinalGrade());
        }

        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (String band : new String[]{"A", "B", "C", "D", "F"}) distribution.put(band, 0);

        if (grades.isEmpty()) return new CourseStatistics(0, 0, 0, 0, distribution);

        double sum = 0, highest = grades.get(0), lowest = grades.get(0);
        int passed = 0;
        for (double g : grades) {
            sum += g;
            highest = Math.max(highest, g);
            lowest = Math.min(lowest, g);
            if (g >= course.getPassMark()) passed++;
            distribution.merge(letter(g), 1, Integer::sum);
        }
        return new CourseStatistics(sum / grades.size(), highest, lowest,
                passed * 100.0 / grades.size(), distribution);
    }

    // ---- Helpers ----

    /** An instructor can only touch the courses they teach. */
    private Course findOwnCourse(String courseCode) {
        for (Course c : coursesTaught) {
            if (c.getCourseCode().equals(courseCode)) return c;
        }
        throw new CourseNotFoundException(courseCode);
    }

    private static String letter(double grade) {
        if (grade >= 90) return "A";
        if (grade >= 80) return "B";
        if (grade >= 70) return "C";
        if (grade >= 60) return "D";
        return "F";
    }
}




}





