import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public class Test {
    public static void main(String[] args)throws Exception{
        var pool=Main.createPool();
        var started=new CountDownLatch(2);
        var release=new CountDownLatch(1);
        var finished=new AtomicInteger();
        Runnable hold=()->{
            started.countDown();
            try{release.await(5,TimeUnit.SECONDS);finished.incrementAndGet();}
            catch(InterruptedException e){Thread.currentThread().interrupt();}
        };
        try{
            pool.execute(hold);pool.execute(hold);
            if(!started.await(3,TimeUnit.SECONDS))throw new AssertionError("工作未開始");
            pool.execute(hold);pool.execute(hold);
            try{pool.execute(()->{});throw new AssertionError("過載未拒絕");}catch(RejectedExecutionException expected){}
        }finally{release.countDown();pool.shutdown();}
        if(!pool.awaitTermination(5,TimeUnit.SECONDS)||finished.get()!=4)throw new AssertionError("接受的工作未完成");
        System.out.println("PASS");
    }
}
