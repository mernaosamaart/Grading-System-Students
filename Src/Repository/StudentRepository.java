package Repository;
import Model.Student;
import java.io.*; import java.nio.file.*; import java.util.*;
public class StudentRepository {
 private final Map<String,Student> students=new LinkedHashMap<>(); private static final String FILE="Data/students.csv";
 public StudentRepository()
    {loadFromCSV();}
 public boolean addStudent(Student s)
 {if(s==null||students.containsKey(s.getId()))return false;
students.put(s.getId(),s);saveToCSV();return true;}
 public Student getStudentById(String id)
    {return students.get(id);}
 public boolean editStudent(String id,Student s)
    {if(s==null||!students.containsKey(id)||!id.equals(s.getId()))
        return false;students.put(id,s);
        saveToCSV();
        return true;}
 public boolean deleteStudent(String id)
    {if(students.remove(id)==null)
        return false;
        saveToCSV();
        return true;}
 public List<Student> getAllStudents()
    {return new ArrayList<>(students.values());}
 private void saveToCSV()
{try{Path p=Path.of(FILE);Files.createDirectories(p.getParent());
 try(BufferedWriter w=Files.newBufferedWriter(p))
    {w.write("id,name,email,phone");w.newLine();for(Student s:students.values())
    {w.write(CsvUtil.field(s.getId())+","+
    CsvUtil.field(s.getName())+","+
    CsvUtil.field(s.getEmail())+","+
    CsvUtil.field(s.getPhone()));w.newLine();}}}
 catch(IOException e){System.out.println("Could not save students: "+e.getMessage());}}
 private void loadFromCSV()
 {Path p=Path.of(FILE);
    if(!Files.exists(p))
        return;
    try(BufferedReader r=Files.newBufferedReader(p))
        {String line;while((line=r.readLine())!=null)
        {String[] d=CsvUtil.parse(line);
            if(d.length==4&&!d[0].equalsIgnoreCase("id"))
                students.put(d[0],new Student(d[0],d[1],d[2],d[3]));}}
    catch(IOException e){System.out.println("Could not load students: "+e.getMessage());}}
}
