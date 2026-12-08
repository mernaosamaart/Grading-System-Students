package Model;
import enums.AssessmentType;
public abstract class Assessment {
    private String assessmentId, title;
    private double maxMark, weight;
    public Assessment(String assessmentId,String title,double maxMark,double weight){
        this.assessmentId=assessmentId; 
        this.title=title; 
        this.maxMark=maxMark; 
        this.weight=weight;
    }
    public abstract AssessmentType getType();
    public String getAssessmentId()
    { return assessmentId; }

    public String getTitle()
    { return title; }
    public double getMaxMark()
    { return maxMark; }
    public double getWeight()
    { return weight; }
}
