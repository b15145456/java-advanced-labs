import java.util.concurrent.*;
public class Test {
    public static void main(String[] args)throws Exception{
        if(!"OK".equals(Main.run(()->"OK",2000)))throw new AssertionError("成功結果不符");
        if(!"FAILED".equals(Main.run(()->{throw new IllegalStateException();},2000)))throw new AssertionError("錯誤結果不符");
        var interrupted=new CountDownLatch(1);
        String timed=Main.run(()->{
            try{Thread.sleep(5000);}
            catch(InterruptedException e){interrupted.countDown();throw e;}
            return "LATE";},1000);
        if(!"TIMEOUT".equals(timed)||!interrupted.await(3,TimeUnit.SECONDS))throw new AssertionError("逾時行為不符");
        Thread.currentThread().interrupt();
        try{Main.run(()->{Thread.sleep(5000);return "LATE";},10000);throw new AssertionError("未傳出中斷");}
        catch(InterruptedException expected){}
        finally{Thread.interrupted();}
        System.out.println("PASS");
    }
}
