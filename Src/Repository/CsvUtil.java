package Repository;
import java.util.ArrayList;
import java.util.List;
public final class CsvUtil {
    private CsvUtil(){}
    public static String[] parse(String line){
         List<String> values=new ArrayList<>();
         StringBuilder current=new StringBuilder();
         boolean quoted=false;

        for(int i=0;i<line.length();i++){
            char c=line.charAt(i);
            if(c=='"'){
                if(quoted && i+1<line.length() && line.charAt(i+1)=='"'){current.append('"');i++;}
                else quoted=!quoted;
            } else if(c==',' && !quoted)
                {values.add(current.toString());current.setLength(0);} 
            else current.append(c);
        }
        values.add(current.toString()); 
        return values.toArray(new String[0]);
    }
    public static String field(String value)
    { if(value==null)return ""; 
        return "\""+value.replace("\"","\"\"")+"\""; }
}
