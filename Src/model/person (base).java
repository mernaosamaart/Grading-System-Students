public class person {
    protected string id;
    protected string name;
    protected string email;
    protected string phone;

    public person (string id,string name,string email,string phone){

        this.id = id ;
        this.name = name ;
        this.email = email; 
        this.phone = phone; 
        
    }

    public getRole(){
        return "person";
    }




}