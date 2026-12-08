package Repository;
import Model.Instructor;
import enums.AcademicTitle;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class InstructorRepository {
    private final Map<String,Instructor> instructors=new LinkedHashMap<>();
    private static final String FILE="Data/instructors.csv";
    public InstructorRepository()
    {loadFromCSV();}
    public boolean addInstructor(Instructor i)
    {if(i==null||instructors.containsKey(i.getId()))
        return false;instructors.put(i.getId(),i);
        saveToCSV();
        return true;}
    public Instructor getInstructorById(String id)
    {return instructors.get(id);}
    public boolean editInstructor(String id,Instructor i)
    {if(i==null||!instructors.containsKey(id)||!id.equals(i.getId()))
        return false;instructors.put(id,i);
        saveToCSV();
        return true;}
    public boolean deleteInstructor(String id)
    {if(instructors.remove(id)==null)return false;
        saveToCSV();
        return true;}
    public List<Instructor> getAllInstructors()
    {return new ArrayList<>(instructors.values());}
    private void saveToCSV()
    {try{Path p=Path.of(FILE);
        Files.createDirectories(p.getParent());
        try(BufferedWriter w=Files.newBufferedWriter(p))
        {w.write("id,name,email,phone,academicTitle,department");
        w.newLine();for(Instructor i:instructors.values())
            {w.write(String.join(",",
             CsvUtil.field(i.getId()),
             CsvUtil.field(i.getName()),
             CsvUtil.field(i.getEmail()),
             CsvUtil.field(i.getPhone()),
             CsvUtil.field(i.getAcademicTitle().name()),
             CsvUtil.field(i.getDepartment())));w.newLine();}}}
        catch(IOException e)
        {System.out.println("Could not save instructors: "+e.getMessage());}}
    private void loadFromCSV()
    {Path p=Path.of(FILE);
        if(!Files.exists(p))return;
        try(BufferedReader r=Files.newBufferedReader(p))
        {String line;while((line=r.readLine())!=null)
            {String[] d=CsvUtil.parse(line);
            if(d.length==6&&!d[0].equalsIgnoreCase("id"))
                {String title=d[4].trim().toUpperCase().replace(' ','_');
        try{AcademicTitle t=AcademicTitle.valueOf(title);
            instructors.put(d[0],new Instructor(d[0],d[1],d[2],d[3],t,d[5]));}
        catch(IllegalArgumentException ex){System.out.println("Unknown title for instructor "+d[0]+": "+d[4]);}}}}
        catch(IOException e){System.out.println("Could not load instructors: "+e.getMessage());}}
}
