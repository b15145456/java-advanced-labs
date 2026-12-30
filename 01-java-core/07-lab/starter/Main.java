import java.util.*;
public class Main {
    static final class Configuration {
        Configuration(Map<String,Integer> limits){/* TODO */}
        Map<String,Integer> limits(){throw new UnsupportedOperationException("TODO");}
    }
    public static void main(String[] args){
        var input=new HashMap<>(Map.of("max",10));var c=new Configuration(input);input.put("max",20);
        if(!c.limits().equals(Map.of("max",10)))throw new AssertionError();
        try{c.limits().put("x",1);throw new AssertionError("mutable");}catch(UnsupportedOperationException expected){}
        if(!new Configuration(Map.of()).limits().isEmpty())throw new AssertionError();
        var invalid=new HashMap<String,Integer>();invalid.put("x",null);try{new Configuration(invalid);throw new AssertionError("null value");}catch(NullPointerException expected){}
        invalid.clear();invalid.put(null,1);try{new Configuration(invalid);throw new AssertionError("null key");}catch(NullPointerException expected){}
        System.out.println("PASS");
    }
}
