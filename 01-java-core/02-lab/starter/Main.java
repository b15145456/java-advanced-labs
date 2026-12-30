import java.util.*;
public class Main {
    record Alarm(String id,int severity,long time){}
    static List<Alarm> sort(List<Alarm> alarms){throw new UnsupportedOperationException("TODO");}
    public static void main(String[] args){
        var a=new ArrayList<>(List.of(new Alarm("A",2,100),new Alarm("B",3,120),new Alarm("D",3,90),new Alarm("C",3,90)));
        var ids=sort(a).stream().map(Alarm::id).toList();
        if(!ids.equals(List.of("C","D","B","A"))||!a.get(0).id().equals("A")||!sort(List.of()).isEmpty()||sort(List.of(a.get(0),a.get(0))).size()!=2)throw new AssertionError(ids);
        var extremes=List.of(new Alarm("LO",Integer.MIN_VALUE,1),new Alarm("HI",Integer.MAX_VALUE,1));
        if(!sort(extremes).get(0).id().equals("HI"))throw new AssertionError("extreme severity order");
        System.out.println("PASS");
    }
}
