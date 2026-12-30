# Lab 11｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.util.concurrent.*;
public class Main {
    static ThreadPoolExecutor createPool(){
        return new ThreadPoolExecutor(2,2,0,TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(2),new ThreadPoolExecutor.AbortPolicy());
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

core=max=2 限制同時執行的工作；queue 容量為 2，兩個 worker 與兩個排隊工作已用滿後才拒絕。keepAlive 設 0 因不存在額外的 non-core worker。AbortPolicy 可由上層明確轉成 429/503 或退避重試（須避免重試風暴）。替代方案：semaphore 設定提交者 concurrency bound；CallerRuns 回壓卻可能拖累 API thread；持久 queue 可保存工作但不能無限制接收。常見錯誤：無界 queue、測試靠 sleep 隨機交錯、拒絕時默默丟棄。

## 掌握程度檢查答案

1. 通常不會；core 滿後無界 queue 仍可接受，不會進入擴大 worker 的路徑。
2. 短且有限度突發可利用 queue 緩衝；長期到達率高於處理能力，增加 queue 只延後拒絕並提高等待。
3. CallerRuns 由呼叫者同步執行要花時間，形成回壓；AbortPolicy 立即回報拒絕，需由上層處理。
