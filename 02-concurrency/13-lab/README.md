# Lab 13｜CompletableFuture：串接、合併與錯誤處理

**學習目標：** 以非阻塞組合表達多個獨立任務的依賴，保留 executor 所有權並提供錯誤降級。

**先備知識：** lambda 與 Future（[Lab 10](../10-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. thenApply 和 thenCompose 對回傳 stage 的 function 會有什麼型別差異？
2. 若 a 失敗，b 成功，正常合併函式是否仍執行？如何使呼叫者取得 UNKNOWN？
3. 共用 2 worker pool 中的工作自己 get() 等同 pool 的其他排隊工作，可能有何後果？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/02-concurrency/13-lab.md](../../solutions/02-concurrency/13-lab.md)，不要先看。

## 學習教材

CompletableFuture 同時是 Future 及 CompletionStage：可在一個 stage 完成後自動觸發下一階，避免自己阻塞等待。它不是自動開新 thread 的萬靈丹。

- supplyAsync(Supplier<T>,executor)：在指定 executor 提交產生值的工作；沒有指定 executor 的 async 方法一般使用 common pool。
- thenApply(Function<T,U>)：正常結果轉成另一個值。
- thenCompose(Function<T,CompletionStage<U>>)：把依賴前一結果、回傳另一個 stage 的工作展平，避免 Future<Future<U>>。
- thenCombine(other,BiFunction<T,U,V>)：兩個獨立 stage 都成功完成才合併。
- exceptionally(Throwable->T)：發生例外時以替代值完成 stage；錯誤若未處理會往後傳。
- get/join 用於邊界等待，但不要在組合操作的內部等待同一有限 pool 的其他工作，可能造成 thread starvation。

```java
var executor=java.util.concurrent.Executors.newFixedThreadPool(2);
try {
    var first=java.util.concurrent.CompletableFuture.supplyAsync(()->"switch",executor);
    var next=first.thenApply(String::toUpperCase)
        .thenCompose(name->java.util.concurrent.CompletableFuture.completedFuture(name+"-1"));
    System.out.println(next.get()); // SWITCH-1
} finally { executor.shutdown(); }
```

不帶 Async 的 continuation 可能由完成前一 stage 的 thread 或呼叫者執行，故不可假設固定 thread。昂貴的 CPU/I/O continuation 應設計專用 executor 或容量限制；同步小型映射常可直接完成。非阻塞組合也不代表沒有延遲或過載：任務本身若 blocking，一樣占用 worker。用異常降級時區分真實正常資料與 fallback，避免吞掉監控訊號。

## 實作任務

實作 `static CompletableFuture<String> classify(Supplier<Integer> a,Supplier<Integer> b,Executor executor)`。兩個 supplier 取得機台 load 與 queue load，互相獨立，必須安排至傳入的 executor。兩者成功時，總和 >=80 回 BUSY，否則 NORMAL；任一 supplier 發生 exception 回 UNKNOWN。負載參數為非 null、0–100；executor 有能力接受這兩筆工作，且由 caller 管理。禁止在 classify 內使用 get/join 或 sleep 等待，不得 shutdown caller executor。

驗收涵蓋 40+40 → BUSY；30+20 → NORMAL；39+40 → NORMAL；任一 supplier 拋錯回 UNKNOWN；兩個工作可併發啟動，且回傳後 caller 可繼續使用 executor。

本關不提供骨架，請依介面需求自行建立 Main.java。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
# 自行建立 Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [CompletableFuture Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
