package Service;

import Model.Person;
import Model.Student;
import Model.Administration;
import Model.Instructor;
import enums.UserRole;
// import Repository.*;

// import java.io.File;
// import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import Exceptions.AuthenticationException;

public class AuthenticationService {

    private final GradingSystem gradingSystem;
    private static final String FILE = "Data/administration.csv";
    private static final Path Admin_file= Path.of (FILE);


    public AuthenticationService (GradingSystem gradingSystem) {
    if (gradingSystem==null)
        throw new IllegalArgumentException("Grading System can NOT be null check file");
    this.gradingSystem = gradingSystem;
    }

    public  Person authenticate (UserRole user,String name ,String id){
        if (user==null || name == null || id==null) 
            return null;
        name = name.trim();
        id = id.trim();
        switch (user){
            case STUDENT:
                Student student = gradingSystem.getStudentById(id);
                if (student!=null && student.getName().equalsIgnoreCase(name))
                    return student;
                break;
            case INSTRUCTOR :
                Instructor instructor = gradingSystem.getInstructorById(id);
                if (instructor!=null && instructor.getName().equalsIgnoreCase(name))
                    return instructor;
                
            break;

            case ADMINSTRATION :
                return authenticateAdministrator (name,id);
            
            
            default:
            break;
        }

    
        return null ;
    }

    private Administration authenticateAdministrator (String name ,String id){
        if (!Files.exists(Admin_file))
            throw new AuthenticationException ("file not exist check missing files file should be "+Admin_file);
    try { List<String> lines=Files.readAllLines(Admin_file);
        for (String line : lines){
            if (line.trim().isEmpty()||line.startsWith("ID,"))
                continue;
            String[] fields=line.split(",",-1);
            if (fields.length<5)
                continue;
            String saveId=fields[0].trim();
            String saveName=fields[1].trim();
            String saveEmail=fields[2].trim();
            String savePhone=fields[3].trim();

            if(saveId.equalsIgnoreCase(id)&&saveName.equalsIgnoreCase(name)){
                return new Administration (saveId,saveName,saveEmail,savePhone,gradingSystem);
            }
        
        
        
        }
    }
    catch (Exception e){
        throw new AuthenticationException ("Error reading admin file: " + e.getMessage());
    }
    return null;
    }

}
    

