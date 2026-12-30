import java.util.*;
public class Main {
    record Reading(String equipmentId,int temperature,String status){}
    static List<String> select(List<Reading> input){throw new UnsupportedOperationException("TODO");}
    public static void main(String[] args){
        var in=List.of(new Reading("E2",80,"RUN"),new Reading("E1",90,"RUN"),new Reading("E2",95,"RUN"),new Reading("E3",99,"DOWN"),new Reading("E4",79,"RUN"));
        if(!select(in).equals(List.of("E1","E2"))||!select(List.of()).isEmpty())throw new AssertionError();
        if(!select(List.of(new Reading("T",80,"RUN"))).equals(List.of("T"))||!select(List.of(new Reading("T",79,"RUN"))).isEmpty())throw new AssertionError();
        System.out.println("PASS");
    }
}
