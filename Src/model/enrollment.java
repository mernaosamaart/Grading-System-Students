package Model;
import enums.AssessmentType;
import enums.EnrollmentStatus;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
public class Enrollment {
    private String enrollmentId;
    private Student student;
    private Courses course;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private final Map<AssessmentType,Double> marks = new EnumMap<>(AssessmentType.class);
    public Enrollment(String id,Student student,Courses course,LocalDate date){
        enrollmentId=id; this.student=student; this.course=course; enrollmentDate=date; status=EnrollmentStatus.ACTIVE;
    }
    public String getEnrollmentId()
    { return enrollmentId; }
    public Student getStudent()
    { return student; }
    public Courses  getCourse()
    { return course; }
    public LocalDate getEnrollmentDate()
    { return enrollmentDate; }
    public EnrollmentStatus getStatus()
    { return status; }
    public Map<AssessmentType,Double> getMarks()
    { return new EnumMap<>(marks); }
    public Double getMark(AssessmentType type)
    { return marks.get(type); }
    public boolean addMark(AssessmentType type,double mark){
        if(type==null || mark<0 || mark>100 || status==EnrollmentStatus.WITHDRAWN) 
            return false; //condition to check if the enrollment is withdrawn or if the mark is invalid
        marks.put(type,mark); return true;
    }
    public void withdraw()
        { status=EnrollmentStatus.WITHDRAWN; }
    public void setStatusFromRepository(EnrollmentStatus value)
        { if(value!=null) status=value; }
    public boolean hasAllMarks()
    { return marks.containsKey(AssessmentType.EXAM) 
        && marks.containsKey(AssessmentType.ASSIGNMENT) && marks.containsKey(AssessmentType.PROJECT); }

    public double calculateFinalGrade(){
        double total=0;
        if(marks.containsKey(AssessmentType.EXAM)) 
            total+=marks.get(AssessmentType.EXAM)*0.50;
        if(marks.containsKey(AssessmentType.ASSIGNMENT)) 
            total+=marks.get(AssessmentType.ASSIGNMENT)*0.20;
        if(marks.containsKey(AssessmentType.PROJECT)) 
            total+=marks.get(AssessmentType.PROJECT)*0.30;
        return total;
    }
}
