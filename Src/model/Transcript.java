package Model;
import java.util.List;
public class Transcript {
    private final Student student;
    private final List<Enrollment> enrollments; 
    private final double gpa;
    public Transcript(Student student,List<Enrollment> enrollments,double gpa)
    {this.student=student;
     this.enrollments=List.copyOf(enrollments);
     this.gpa=gpa;}
     
    public Student getStudent()
    {return student;} 
    public List<Enrollment> getEnrollments()
    {return enrollments;} 
    public double getGpa()
    {return gpa;}
    @Override
        public String toString() {
            return "Transcript{" +
                    "student=" + student +
                    ", enrollments=" + enrollments +
                    ", gpa=" + gpa +
                    '}';
        }
}
