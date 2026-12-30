import java.util.concurrent.*;
import java.util.function.*;
public class Test {
    public static void main(String[] args)throws Exception{
        var pool=Executors.newFixedThreadPool(2);
        try{
            if(!Main.classify(()->40,()->40,pool).get(3,TimeUnit.SECONDS).equals("BUSY")||
                !Main.classify(()->30,()->20,pool).get(3,TimeUnit.SECONDS).equals("NORMAL")||
                !Main.classify(()->39,()->40,pool).get(3,TimeUnit.SECONDS).equals("NORMAL")||
                !Main.classify(()->{throw new IllegalStateException();},()->20,pool).get(3,TimeUnit.SECONDS).equals("UNKNOWN")||
                !Main.classify(()->20,()->{throw new IllegalStateException();},pool).get(3,TimeUnit.SECONDS).equals("UNKNOWN"))
                throw new AssertionError("分類結果不符");
            var started=new CountDownLatch(2);
            var release=new CountDownLatch(1);
            Supplier<Integer> held=()->{started.countDown();try{
                if(!release.await(5,TimeUnit.SECONDS))throw new IllegalStateException();
            }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalStateException(e);}
            return 40;};
            var result=Main.classify(held,held,pool);
            try{
                if(!started.await(3,TimeUnit.SECONDS)||result.isDone())throw new AssertionError("非同步行為不符");
            }finally{release.countDown();}
            if(!result.get(3,TimeUnit.SECONDS).equals("BUSY"))throw new AssertionError("分類結果不符");
            if(pool.submit(()->42).get()!=42)throw new AssertionError("executor 不可使用");
        }finally{pool.shutdownNow();}
        System.out.println("PASS");
    }
}
