package Model;
public class Person {
    protected String id;
    protected String name;
    protected String email;
    protected String phone;
    

    public Person (String id,String name,String email,String phone){

        this.id = id ;
        this.name = name ;
        this.email = email; 
        this.phone = phone; 
        
    }

    public String getRole(){
        return "Person";
    }




}