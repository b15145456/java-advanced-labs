import java.util.*;
public class Main {
    // TODO: 定義 transfer 方法。
    public static void main(String[] args){
        var numbers=new ArrayList<Number>();numbers.add(3.5);
        if(transfer(List.of(1,2),numbers)!=2||!numbers.equals(List.of(3.5,1,2)))throw new AssertionError(numbers);
        var objects=new ArrayList<Object>();if(transfer(List.of("x"),objects)!=1||!objects.equals(List.of("x"))||transfer(List.<String>of(),objects)!=0)throw new AssertionError();
        var src=new ArrayList<>(List.of(4));var dst=new ArrayList<Number>();transfer(src,dst);if(!src.equals(List.of(4)))throw new AssertionError("source changed");
        System.out.println("PASS");
    }
}
