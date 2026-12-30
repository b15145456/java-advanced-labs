# Lab 09｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.util.concurrent.atomic.AtomicInteger;
public class Main {
    private static void repeat(int workers,int iterations,Runnable update)throws InterruptedException{
        Thread[] threads=new Thread[workers];
        for(int i=0;i<workers;i++){
            threads[i]=new Thread(()->{for(int j=0;j<iterations;j++)update.run();});
            threads[i].start();
        }
        for(Thread t:threads)t.join();
    }
    static int unsafe(int workers,int iterations)throws InterruptedException{
        int[] count={0};
        repeat(workers,iterations,()->count[0]++);
        return count[0];
    }
    static int locked(int workers,int iterations)throws InterruptedException{
        int[] count={0};
        Object lock=new Object();
        repeat(workers,iterations,()->{synchronized(lock){count[0]++;}});
        return count[0];
    }
    static int atomic(int workers,int iterations)throws InterruptedException{
        AtomicInteger count=new AtomicInteger();
        repeat(workers,iterations,count::incrementAndGet);
        return count.get();
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

使用陣列包裝可變 int，避免 lambda 不能修改 effectively final local variable。所有 worker 共享同一個 lock；若每個 worker 使用自己的 lock，毫無互斥作用。AtomicInteger 簡潔；LongAdder 高競爭時可增吞吐但 sum 不是併發更新中的原子快照，對本實驗 join 完成後才讀而言可替換。不要因 unsafe 偶然正確判斷實作安全。

## 掌握程度檢查答案

1. 不行，讀取→加一→寫回的複合操作仍可交錯；兩 worker 同讀 10 又同寫 11。
2. 讀到尚未全部執行的中間值，原子性不保證完成時間。
3. 不夠，兩次更新之間可被觀察或其他操作介入。使用共同同步邊界保護 invariant。
