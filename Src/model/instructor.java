package Model;
// import Repository.InstructorRepository;
public class Instructor extends Person{
  private String department;
  private String academicTitle;

public Instructor (String id,String name,String email,String phone,String department,String academicTitle){
      super(id,name,email,phone);   
      this.department = department;
      this.academicTitle = academicTitle;
        
}

@Override 
 public String getRole(){
   return "Instructor";
 }

public String getDepartment (){
    return this.department;}
public void setDepartment (String department){
    this.department=department;}

public String getAcademicTitle (){
    return this.academicTitle;}
public void setAcademicTitle (String academicTitle){
    this.academicTitle=academicTitle;
}





}





