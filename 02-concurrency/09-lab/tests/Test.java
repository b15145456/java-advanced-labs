public class Test {
    public static void main(String[] args)throws Exception{
        for(int k=0;k<5;k++)System.out.println("unsafe="+Main.unsafe(8,10000));
        for(int k=0;k<3;k++){
            if(Main.locked(8,10000)!=80000||Main.atomic(8,10000)!=80000
                ||Main.locked(4,1000)!=4000||Main.atomic(4,1000)!=4000)throw new AssertionError("計數不符");
        }
        if(Main.locked(0,10)!=0||Main.atomic(10,0)!=0)throw new AssertionError("空工作結果不符");
        System.out.println("PASS");
    }
}
