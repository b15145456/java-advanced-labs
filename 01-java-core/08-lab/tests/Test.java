import java.util.*;
public class Test {
    public static void main(String[] args){
        var sent=new ArrayList<String>();
        var service=new Main.AlarmService(s->s>=3,sent::add);
        if(service.handle("A",2)||!service.handle("B",3)||!sent.equals(List.of("B")))throw new AssertionError("處理結果不符");
        if(new Main.AlarmService(s->false,sent::add).handle("C",5)||!sent.equals(List.of("B")))throw new AssertionError("拒絕結果不符");
        if(!new Main.AlarmService(s->true,sent::add).handle("D",0)||!sent.equals(List.of("B","D")))throw new AssertionError("接受結果不符");
        var fault=new IllegalStateException("offline");
        try {
            new Main.AlarmService(s->true,id->{throw fault;}).handle("E",1);
            throw new AssertionError("未保留例外");
        } catch(IllegalStateException actual) { if(actual!=fault)throw new AssertionError("例外不符"); }
        System.out.println("PASS");
    }
}
