# Lab 10｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.util.concurrent.*;
public class Main {
    static String run(Callable<String> task,long timeoutMs)throws InterruptedException{
        var pool=Executors.newSingleThreadExecutor();
        try {
            Future<String> work=pool.submit(task);
            try{return work.get(timeoutMs,TimeUnit.MILLISECONDS);}
            catch(TimeoutException e){work.cancel(true);return "TIMEOUT";}
            catch(ExecutionException e){return "FAILED";}
            catch(InterruptedException e){work.cancel(true);throw e;}
        } finally { pool.shutdownNow(); }
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

分辨兩側的錯誤：任務拋出的例外由 Future 包裝；呼叫端被中斷是控制訊號，必須傳遞。timeout/interruption 需要明確取消；finally 確保釋放 pool 的請求。shutdownNow 不是阻塞等到全部停止；若工作不理會中斷，仍須設計 I/O timeout 或更高層隔離。生產環境可注入共享 executor（不應由單次 run 關閉），由外層生命週期管理。以 get(timeout) 取代 sleep，但不要只 get(timeout) 不處理工作仍在跑的情況。

## 掌握程度檢查答案

1. 否，僅等待端停止等待；工作要另行取消。
2. ExecutionException，getCause() 可取得原例外。
3. 否，取消對工作而言是協作式中斷；Future 狀態與實際 thread 停止是兩回事。
