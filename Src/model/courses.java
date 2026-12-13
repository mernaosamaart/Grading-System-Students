package Model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDate;
public class Courses {
    private String courseCode, title;
    private Instructor instructor;
    private int creditHours;
    private final List<Assessment> assessments = new ArrayList<>();
    public Courses(String courseCode,String title,Instructor instructor,int creditHours){
        this.courseCode=courseCode; 
        this.title=title;
        this.instructor=instructor; 
        this.creditHours=creditHours;
        
        addAssessment(new Exam(courseCode+"-EX","Final Exam",100,0.50,LocalDate.of(2027,1,10)));
        addAssessment(new Assignment(courseCode+"-AS","Course Assignment",100,0.20,LocalDate.of(2026,12,20)));
        addAssessment(new Project(courseCode+"-PR","Course Project",100,0.30,LocalDate.of(2027,1,5)));
    }
    public String getCourseCode()
    { return courseCode; }
    public String getTitle()
    { return title; }
    public Instructor getInstructor()
    { return instructor; }
    public int getCreditHours()
    { return creditHours; }
    public void setTitle(String title)
    { this.title=title; }
    public void setInstructor(Instructor instructor)
    { this.instructor=instructor; }
    public void setCreditHours(int hours)
    { if(hours>0) creditHours=hours; }
    public void addAssessment(Assessment assessment)
    { if(assessment!=null) 
        assessments.add(assessment); }
    public List<Assessment> getAssessments()
    { return Collections.unmodifiableList(assessments); } //search for it 
}
