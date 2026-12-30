import java.util.*;
public class Test {
    public static void main(String[] args)throws Exception{
        for(int k=0;k<5;k++)
            if(!Main.count(4,500).equals(Map.of("A",2000,"B",1000)))throw new AssertionError("總數不符");
        if(!Main.count(2,3).equals(Map.of("A",6,"B",4))
            ||!Main.count(4,0).isEmpty()
            ||!Main.count(1,1).equals(Map.of("A",1,"B",1)))throw new AssertionError("邊界結果不符");
        System.out.println("PASS");
    }
}
