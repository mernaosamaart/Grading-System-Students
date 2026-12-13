package Model;
import enums.AssessmentType;
import java.time.LocalDate;
public class Project extends Assessment {
    private LocalDate submissionDate;
    public Project(String id,String title,double maxMark,double weight,LocalDate date)
    { super(id,title,maxMark,weight); 
      submissionDate=date; }
    @Override 
    public AssessmentType getType()
    { return AssessmentType.PROJECT; }
    public LocalDate getSubmissionDate()
    { return submissionDate; }
}
