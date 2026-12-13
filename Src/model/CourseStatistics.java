package Model;
import java.util.Map;
public class CourseStatistics {
    private final double average, highest, lowest, passRate;
    private final Map<String,Integer> gradeDistribution;
    public CourseStatistics
    (double average,double highest,double lowest,double passRate,Map<String,Integer> distribution)
    {
        this.average=average;
        this.highest=highest;
        this.lowest=lowest;
        this.passRate=passRate; 
        this.gradeDistribution=Map.copyOf(distribution);
    }
    public double getAverage()
    {return average;}
    public double getHighest()
    {return highest;} 
    public double getLowest()
    {return lowest;} 
    public double getPassRate()
    {return passRate;} 
    public Map<String,Integer> getGradeDistribution()
    {return gradeDistribution;}
}
