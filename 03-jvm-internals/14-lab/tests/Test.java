import java.util.*;
public class Test {
    public static void main(String[] args){
        var log=new ArrayList<String>();
        var failure=new IllegalStateException("F");
        Main.Api target=new Main.Api(){
            public String save(){return "S";}
            public String fail(){throw failure;}
            public String read(){return "R";}
            public String rename(String name){return "renamed:"+name;}
        };
        var wrapped=Main.wrap(target,log);
        if(!"S".equals(wrapped.save())||!"R".equals(wrapped.read()))throw new AssertionError("回傳不符");
        try{wrapped.fail();throw new AssertionError("例外未傳出");}catch(IllegalStateException actual){
            if(actual!=failure)throw new AssertionError("例外不符");
        }
        if(!"renamed:R2".equals(wrapped.rename("R2")))throw new AssertionError("參數行為不符");
        if(!log.equals(List.of("START:save","OK:save","START:fail","FAIL:fail","START:rename","OK:rename")))throw new AssertionError(log);
        System.out.println("PASS");
    }
}
