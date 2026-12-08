package Model;
import enums.AssessmentType;
import java.time.LocalDate;
public class Assignment extends Assessment {
    private LocalDate dueDate;
    public Assignment(String id,String title,double maxMark,double weight,LocalDate date)
    { super(id,title,maxMark,weight);
      dueDate=date; }

    @Override 
    public AssessmentType getType()
    { return AssessmentType.ASSIGNMENT; }
    
    public LocalDate getDueDate()
    { return dueDate; }
}
