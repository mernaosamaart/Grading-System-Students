package Model;
import enums.AssessmentType;
import java.time.LocalDate;
public class Exam extends Assessment {
    private LocalDate examDate;
    public Exam(String id,String title,double maxMark,double weight,LocalDate date)
    { super(id,title,maxMark,weight); 
        examDate=date; }
    @Override 
    public AssessmentType getType()
    { return AssessmentType.EXAM; }
    public LocalDate getExamDate()
    { return examDate; }
}
