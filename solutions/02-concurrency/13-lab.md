# Lab 13｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.util.concurrent.*;
import java.util.function.*;
public class Main {
    static CompletableFuture<String> classify(Supplier<Integer> a,Supplier<Integer> b,Executor executor){
        var one=CompletableFuture.supplyAsync(a,executor);
        var two=CompletableFuture.supplyAsync(b,executor);
        return one.thenCombine(two,(x,y)->x+y>=80?"BUSY":"NORMAL")
            .exceptionally(error->"UNKNOWN");
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

先安排兩個供應工作，可平行執行；合併只依賴雙方結果，不在組合方法阻塞。最後 exceptionally 統一提供 UNKNOWN。替代方案 allOf 後取結果（兩者已完成可安全 join），工作很多時更方便，惟要另存結果且無型別合併；直接 thenCompose 會把原本無依賴的工作串成序列。若 executor 過載而提交時被拒絕，應另定義拒絕降級行為（本 Lab 不包含此情況）。常見錯誤：使用 common pool 無法控制負載、吞掉 exception 當作 NORMAL、關閉外部 executor。

## 掌握程度檢查答案

1. thenApply 得到巢狀 Future，thenCompose 平坦地串成結果 Future。
2. 正常合併需要兩邊正常完成，失敗傳到後續 stage；最後 exceptionally 可提供 UNKNOWN。
3. 若所有 worker 阻塞等待排隊工作，無空閒 worker 可處理依賴，可能飢餓／停滯。
