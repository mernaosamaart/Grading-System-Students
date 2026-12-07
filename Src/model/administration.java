package Model;

public class Administration extends Person {



    public Administration() {
        super("", "", "", "");
    }

    @Override
    public String getRole() {
        return "Administration";
    }

}
