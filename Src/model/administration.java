package Model;

public class Administration extends Person {


    private String adminLevel;
    public Administration(String id,String name,String email,String phone,String adminLevel){
        super(id,name,email,phone); this.adminLevel=adminLevel;
    }

    @Override
    public String getRole() {
        return "Administration";
    }
    public String getAdminLevel(){ return adminLevel; }
    public void setAdminLevel(String adminLevel){ this.adminLevel=adminLevel; }
}
