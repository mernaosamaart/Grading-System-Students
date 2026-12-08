package Repository;
import Model.*;
import enums.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

    public class EnrollmentRepository {
        private final Map<String,Enrollment> enrollments=new LinkedHashMap<>();
        private final StudentRepository students;
        private final CoursesRepository courses;
        private static final String FILE="Data/enrollments.csv";
        public EnrollmentRepository(StudentRepository students,CoursesRepository courses)
        {this.students=students;this.courses=courses;loadFromCSV();}
        public boolean addEnrollment(Enrollment e)
        {if(e==null||enrollments.containsKey(e.getEnrollmentId()))
            return false;for(Enrollment old:enrollments.values())
        if(old.getStudent().getId().equals(e.getStudent().getId())&&old.getCourse().getCourseCode().equals(e.getCourse().getCourseCode())
            &&old.getStatus()==EnrollmentStatus.ACTIVE)
           return false;enrollments.put(e.getEnrollmentId(),e);e.getStudent().getRegisteredCourses().add(e);
           saveToCSV();
           return true;}

        public Enrollment getEnrollmentById(String id)
        {return enrollments.get(id);}
        public boolean editEnrollment(String id,Enrollment updated)
        {if(updated==null||!enrollments.containsKey(id)||!id.equals(updated.getEnrollmentId()))
            return false;enrollments.put(id,updated);
            saveToCSV();
         return true;}

        public boolean deleteEnrollment(String id)
        {Enrollment e=enrollments.remove(id);
            if(e==null)return false;e.getStudent().removeEnrollment(e);
            saveToCSV();
        return true;}
        public List<Enrollment> getAllEnrollments()
        {return new ArrayList<>(enrollments.values());}
        public List<Enrollment> getByStudent(String id)
        {List<Enrollment> out=new ArrayList<>();
            for(Enrollment e:enrollments.values())
                if(e.getStudent().getId().equals(id))out.add(e);
        return out;}

        public List<Enrollment> getByCourse(String code)
        {List<Enrollment> out=new ArrayList<>();
            for(Enrollment e:enrollments.values())
                if(e.getCourse().getCourseCode().equals(code))out.add(e);
        return out;}

        private void saveToCSV()
        {try{Path p=Path.of(FILE);Files.createDirectories(p.getParent());
        try(BufferedWriter w=Files.newBufferedWriter(p))
        {w.write("enrollmentId,studentId,courseCode,enrollmentDate,status,exam,assignment,project");
        w.newLine();for(Enrollment e:enrollments.values())
            {w.write(String.join(",",CsvUtil.field(e.getEnrollmentId()),CsvUtil.field(e.getStudent().getId()),CsvUtil.field(e.getCourse().getCourseCode()),e.getEnrollmentDate().toString(),e.getStatus().name(),mark(e,AssessmentType.EXAM),mark(e,AssessmentType.ASSIGNMENT),mark(e,AssessmentType.PROJECT)));w.newLine();}}}catch(IOException e){System.out.println("Could not save enrollments: "+e.getMessage());}}
       
        private String mark(Enrollment e,AssessmentType t)
        {Double m=e.getMark(t);return m==null?"":m.toString();}
        
        private void loadFromCSV()
        {Path p=Path.of(FILE);
            if(!Files.exists(p))return;
            
        try(BufferedReader r=Files.newBufferedReader(p))
        {String line;while((line=r.readLine())!=null)
            {String[] d=CsvUtil.parse(line);if(d.length!=8||d[0].equalsIgnoreCase("enrollmentId"))continue;
            Student s=students.getStudentById(d[1]);Courses c=courses.getCourseById(d[2]);
            if(s==null||c==null){System.out.println("Skipped enrollment with missing student/course: "+d[0]);continue;}
            Enrollment e=new Enrollment(d[0],s,c,LocalDate.parse(d[3]));
        if(!d[5].isBlank())e.addMark(AssessmentType.EXAM,Double.parseDouble(d[5]));
        if(!d[6].isBlank())e.addMark(AssessmentType.ASSIGNMENT,Double.parseDouble(d[6]));
        if(!d[7].isBlank())e.addMark(AssessmentType.PROJECT,Double.parseDouble(d[7]));
        e.setStatusFromRepository(EnrollmentStatus.valueOf(d[4]));enrollments.put(e.getEnrollmentId(),e);s.getRegisteredCourses().add(e);}}

        catch(IOException|IllegalArgumentException e)
        {System.out.println("Could not load enrollments: "+e.getMessage());}}
    }
