import java.util.*;
public class Main {
    record Event(String equipment,String status){}
    static Map<String,Long> counts(List<Event> events){throw new UnsupportedOperationException("TODO");}
    static Optional<String> mostErrors(Map<String,Long> counts){throw new UnsupportedOperationException("TODO");}
    public static void main(String[] args){
        var m=counts(List.of(new Event("A","ERROR"),new Event("A","OK"),new Event("B","ERROR"),new Event("B","ERROR"),new Event("C","OK")));
        if(!m.equals(Map.of("A",1L,"B",2L))||!mostErrors(m).equals(Optional.of("B"))||!mostErrors(Map.of("Z",2L,"A",2L)).equals(Optional.of("A"))||mostErrors(Map.of()).isPresent())throw new AssertionError(m);
        if(!counts(List.of(new Event("A","OK"))).isEmpty())throw new AssertionError();
        System.out.println("PASS");
    }
}
