package Service;
import Model.*; 
import Repository.*;
import enums.*;
import java.util.*;
import java.util.stream.Collectors;

public class GradingSystem implements StatisticsProvider {
 private final StudentRepository studentRepository;
 private final InstructorRepository instructorRepository;
 private final CoursesRepository courseRepository;
 private final EnrollmentRepository enrollmentRepository;

 public GradingSystem(){
    studentRepository=new StudentRepository();
    instructorRepository=new InstructorRepository();
    courseRepository=new CoursesRepository(instructorRepository);
    enrollmentRepository=new EnrollmentRepository(studentRepository,courseRepository);}
 // Student operations

 public boolean addStudent(Student s)
 {return studentRepository.addStudent(s);} 
 

 public Student getStudentById(String id)
 {return studentRepository.getStudentById(id);}

 
  public boolean editStudent(String id,Student s)
  {return studentRepository.editStudent(id,s);}


  public boolean deleteStudent(String id)
  {if(!enrollmentRepository.getByStudent(id).isEmpty())
    return false;
    return studentRepository.deleteStudent(id);} 


 public List<Student> getAllStudents()
 {return studentRepository.getAllStudents();}

 // Instructor operations


 public boolean addInstructor(Instructor i)
 {return instructorRepository.addInstructor(i);}


  public Instructor getInstructorById(String id)
  {return instructorRepository.getInstructorById(id);} 


  public boolean editInstructor(String id,Instructor i)
  {return instructorRepository.editInstructor(id,i);} 

  
  public boolean deleteInstructor(String id)
  {for(Courses c:courseRepository.getAllCourses())
    if(c.getInstructor()!=null&&c.getInstructor().getId().equals(id))
    return false;return instructorRepository.deleteInstructor(id);} 


 public List<Instructor> getAllInstructors()
 {return instructorRepository.getAllInstructors();}

 // Course operations

 
 public boolean addCourse(Courses c)
 {if(c==null||c.getInstructor()!=null&&instructorRepository.getInstructorById(c.getInstructor().getId())==null)
    return false;return courseRepository.addCourse(c);} 


 public Courses getCourseById(String code)
 {return courseRepository.getCourseById(code);} 


 public boolean editCourse(String code,Courses c)
 {if(c==null||c.getInstructor()!=null&&instructorRepository.getInstructorById(c.getInstructor().getId())==null)
    return false;
    Courses old=courseRepository.getCourseById(code);
    if(old==null||!code.equals(c.getCourseCode()))
        return false;
    if(old.getInstructor()!=null)old.getInstructor().removeCourse(old);
    if(c.getInstructor()!=null)c.getInstructor().addCourse(c);
    return courseRepository.editCourse(code,c);} 


 public boolean deleteCourse(String code)
    {for(Enrollment e:enrollmentRepository.getByCourse(code))
    if(e.getStatus()==EnrollmentStatus.ACTIVE)
        return false;
        Courses c=courseRepository.getCourseById(code);
    if(c==null)
        return false;
        for(Enrollment e:enrollmentRepository.getByCourse(code))
            enrollmentRepository.deleteEnrollment(e.getEnrollmentId());
    if(c.getInstructor()!=null)c.getInstructor().removeCourse(c);
        return courseRepository.deleteCourse(code);} 


 public List<Courses> getAllCourses()
    {return courseRepository.getAllCourses();}



 public boolean assignInstructor(String code,String instructorId)
    {Courses c=courseRepository.getCourseById(code);
    Instructor i=instructorRepository.getInstructorById(instructorId);
    if(c==null||i==null)
        return false;
    if(c.getInstructor()!=null)c.getInstructor().removeCourse(c);c.setInstructor(i);i.addCourse(c);
        return courseRepository.editCourse(code,c);}


 // Enrollment operations


 public boolean enrollStudent(String studentId,String courseCode,String enrollmentId)
    {Student s=studentRepository.getStudentById(studentId);
    Courses c=courseRepository.getCourseById(courseCode);
    if(s==null||c==null||c.getInstructor()==null)return false;
        return enrollmentRepository.addEnrollment(new Enrollment(enrollmentId,s,c,java.time.LocalDate.now()));}


 public boolean withdrawStudent(String studentId,String courseCode)
    {for(Enrollment e:enrollmentRepository.getByStudent(studentId))
    if(e.getCourse().getCourseCode().equals(courseCode)&&e.getStatus()==EnrollmentStatus.ACTIVE)
    {e.withdraw();return enrollmentRepository.editEnrollment(e.getEnrollmentId(),e);}
    return false;}

    
 public Enrollment getEnrollmentById(String id)
    {return enrollmentRepository.getEnrollmentById(id);} 


 public List<Enrollment> getAllEnrollments()
    {return enrollmentRepository.getAllEnrollments();} 


 public List<Enrollment> getEnrollmentsByStudent(String id)
    {return enrollmentRepository.getByStudent(id);} 


 public List<Enrollment> getEnrollmentsByCourse(String code)
    {return enrollmentRepository.getByCourse(code);}


 public List<Courses> getCoursesByInstructor(String instructorId)
 {List<Courses> result=new ArrayList<>();
    for(Courses c:courseRepository.getAllCourses())
        if(c.getInstructor()!=null&&c.getInstructor().getId().equals(instructorId))result.add(c);
            return result;}


 public List<Student> getStudentsInInstructorCourse(String instructorId,String courseCode)
    {Courses c=courseRepository.getCourseById(courseCode);
    if(c==null||c.getInstructor()==null||!c.getInstructor().getId().equals(instructorId))
        return List.of();LinkedHashMap<String,Student> unique=new LinkedHashMap<>();
    for(Enrollment e:enrollmentRepository.getByCourse(courseCode))
        if(e.getStatus()==EnrollmentStatus.ACTIVE)unique.put(e.getStudent().getId(),e.getStudent());
            return new ArrayList<>(unique.values());}



 // Grade operations: marks are percentages out of 100; weights 50/20/30


 public boolean recordMark(String studentId,String courseCode,AssessmentType type,double mark)
    {if(mark<0||mark>100||type==null)
        return false;for(Enrollment e:enrollmentRepository.getByStudent(studentId))
            if(e.getCourse().getCourseCode().equals(courseCode)&&e.getStatus()==EnrollmentStatus.ACTIVE)
                {if(!e.addMark(type,mark))
                    return false;return enrollmentRepository.editEnrollment(e.getEnrollmentId(),e);}
            return false;}


 public boolean recordMark(String enrollmentId,AssessmentType type,double mark)
    {Enrollment e=enrollmentRepository.getEnrollmentById(enrollmentId);
    if(e==null||mark<0||mark>100||!e.addMark(type,mark))
        return false;
    return enrollmentRepository.editEnrollment(enrollmentId,e);}


 public double getCourseGrade(String studentId,String courseCode)
    {for(Enrollment e:enrollmentRepository.getByStudent(studentId))
        if(e.getCourse().getCourseCode().equals(courseCode)&&e.getStatus()==EnrollmentStatus.ACTIVE&&e.hasAllMarks())
            return e.calculateFinalGrade();
        return -1;}

        
 // GPA scale 4.0: grade bands are documented in README


 public double gradePoints(double percentage)
     {if(percentage>=90)
        return 4.0;
    if(percentage>=85)
        return 3.7;
    if(percentage>=80)
        return 3.3;
    if(percentage>=75)
        return 3.0;
    if(percentage>=70)
        return 2.7;
    if(percentage>=65)
        return 2.3;
    if(percentage>=60)
        return 2.0;
    if(percentage>=55)
        return 1.7;
    if(percentage>=50)
        return 1.0;
    return 0.0;
}
 public double getGPA(String studentId)
    {double weighted=0,credits=0;
    for(Enrollment e:enrollmentRepository.getByStudent(studentId))
        {if(e.getStatus()==EnrollmentStatus.ACTIVE&&e.hasAllMarks())
            {int ch=e.getCourse().getCreditHours();weighted+=gradePoints(e.calculateFinalGrade())*ch;credits+=ch;}}
            return credits==0?0:weighted/credits;}


            
 public Transcript getStudentTranscript
    (String studentId){Student s=studentRepository.getStudentById(studentId);
    if(s==null)return null;
        return new Transcript
    (s,enrollmentRepository.getByStudent(studentId),getGPA(studentId));}


    
 public List<Student> getTopStudents(String courseCode,int n)
    {return enrollmentRepository.getByCourse(courseCode).stream().
        filter(e->e.getStatus()==EnrollmentStatus.ACTIVE&&e.hasAllMarks()).
        sorted((a,b)->Double.compare(b.calculateFinalGrade(),a.calculateFinalGrade()))
        .limit(Math.max(0,n)).map(Enrollment::getStudent).collect(Collectors.toList());}



 public List<Student> getStudentsAtRisk()
    {Set<String> ids=new LinkedHashSet<>();
        List<Student> result=new ArrayList<>();
        for(Enrollment e:enrollmentRepository.getAllEnrollments())
            if(e.getStatus()==EnrollmentStatus.ACTIVE&&e.hasAllMarks()&&
                e.calculateFinalGrade()<=50&&
                ids.add(e.getStudent().getId()))result.add(e.getStudent());
    return result;}


    
@Override

 public CourseStatistics getCourseStatistics(String courseCode)
 {List<Double> grades=enrollmentRepository.getByCourse(courseCode)
    .stream().filter(e->e.getStatus()==EnrollmentStatus.ACTIVE&&e.hasAllMarks())
    .map(Enrollment::calculateFinalGrade)
    .collect(Collectors.toList());
        if(grades.isEmpty())
            return new CourseStatistics(0,0,0,0,Map.of());
            double sum=0,hi=-1,lo=101;int pass=0;Map<String,Integer> dist=new LinkedHashMap<>();
            for(String band:List.of("A (90-100)","B (80-89)","C (70-79)","D (60-69)","F (0-59)"))
                dist.put(band,0);
            for(double g:grades){sum+=g;hi=Math.max(hi,g);lo=Math.min(lo,g);
                if(g>=50)pass++;
                String band=g>=90?"A (90-100)":g>=80?"B (80-89)":g>=70?"C (70-79)":g>=60?"D (60-69)":"F (0-59)";
                dist.put(band,dist.get(band)+1);
            }return new CourseStatistics(sum/grades.size(),hi,lo,100.0*pass/grades.size(),dist);}
}
