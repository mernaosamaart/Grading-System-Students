package Repository;
import Model.Courses;
import Model.Instructor;
import java.io.*;
import java.nio.file.*;
import java.util.*;
 public class CoursesRepository {
    private final Map<String,Courses> courses=new LinkedHashMap<>();
    private final InstructorRepository instructors;
    private static final String FILE="Data/courses.csv";

    public CoursesRepository(InstructorRepository instructors)
    {this.instructors=instructors;
    loadFromCSV();}
    public boolean addCourse(Courses c)
    {if(c==null||courses.containsKey(c.getCourseCode()))
        return false;courses.put(c.getCourseCode(),c);
        saveToCSV();
        return true;}
    public Courses getCourseById(String code)
    {return courses.get(code);}

    public boolean editCourse(String code,Courses updated)
    {if(updated==null||!courses.containsKey(code)||!code.equals(updated.getCourseCode()))
        return false;courses.put(code,updated);
        saveToCSV();
        return true;}


    public boolean deleteCourse(String code)
    {if(courses.remove(code)==null)return false;saveToCSV();return true;}
   
    public ArrayList<Courses> getAllCourses()
    {return new ArrayList<>(courses.values());}
    private void saveToCSV()

    {try{Path p=Path.of(FILE);Files.createDirectories(p.getParent());
    try(BufferedWriter w=Files.newBufferedWriter(p))
    {w.write("courseCode,title,instructorId,creditHours");
     w.newLine();
     for(Courses c:courses.values())
        {String iid=c.getInstructor()==null?"":c.getInstructor().getId();
     w.write(String.join(",",CsvUtil.field(c.getCourseCode()),CsvUtil.field(c.getTitle()),CsvUtil.field(iid),String.valueOf(c.getCreditHours())));
     w.newLine();}}}
    catch(IOException e){System.out.println("Could not save courses: "+e.getMessage());}}
    private void loadFromCSV(){Path p=Path.of(FILE);if(!Files.exists(p))return;
    try(BufferedReader r=Files.newBufferedReader(p))
    {String line;while((line=r.readLine())!=null){String[] d=CsvUtil.parse(line);
      if(d.length==4&&!d[0].equalsIgnoreCase("courseCode"))
        {Instructor i=d[2].isBlank()?null:instructors.getInstructorById(d[2]);
            int credits=Integer.parseInt(d[3]);
            Courses c=new Courses(d[0],d[1],i,credits);
            courses.put(d[0],c);if(i!=null)i.addCourse(c);}}}
    catch(IOException|NumberFormatException e){System.out.println("Could not load courses: "+e.getMessage());}}
 }
