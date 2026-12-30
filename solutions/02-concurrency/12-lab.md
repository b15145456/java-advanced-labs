# Lab 12｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.util.*;
import java.util.concurrent.*;
public class Main {
    static Map<String,Integer> count(int workers,int iterations)throws InterruptedException{
        var events=new ConcurrentHashMap<String,Integer>();
        Thread[] threads=new Thread[workers];
        for(int w=0;w<workers;w++){
            threads[w]=new Thread(()->{
                for(int i=0;i<iterations;i++){
                    events.merge("A",1,Integer::sum);
                    if(i%2==0)events.merge("B",1,Integer::sum);
                }
            });
            threads[w].start();
        }
        for(Thread t:threads)t.join();
        return events;
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

merger 以同 key 的原子性完成短小的數值加總，無需自己跨多呼叫加鎖。可用 compute 替換 merge，或 map 的 value 為 AtomicInteger / LongAdder（須留意 value 初始化與讀取時機）；高競爭時 LongAdder 適合統計但 update 時 sum 不是原子快照。常見錯誤：將 thread-safe 容器等同 thread-safe workflow、只 join 最後一個 thread、把 remapper 寫成複雜的跨 key 更新。

## 掌握程度檢查答案

1. lost update；兩者可寫回同一結果。
2. 不足；另一個執行緒可觀察 A 已更新、B 未更新，且失敗無 rollback 保證。
3. 移除或不建立該 mapping；慢 I/O 可能阻塞其他更新。
