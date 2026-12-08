package Model;
public abstract class Person {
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


    public String getId (){
        return this.id;
    }
    public String setId (String id){
        return this.id=id;
    }


    public String getName (){
        return this.name;
    }
    public String setName (String name){
        return this.name=name;
    }


    public String getEmail (){
        return this.email;
    }


    public String getPhone (){
        return this.phone;
    }


}