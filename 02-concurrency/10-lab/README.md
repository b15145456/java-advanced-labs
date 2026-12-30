# Lab 10｜ExecutorService、Callable 與 Future

**學習目標：** 使用受管理的 worker 執行可回傳結果的任務，正確處理錯誤、逾時與中斷。

**先備知識：** Thread 與 join（[Lab 09](../09-lab/README.md)）；例外（[Lab 06](../../01-java-core/06-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. Future.get(100ms) timeout 代表被提交的工作已停止嗎？
2. Callable 拋 IllegalStateException 時，Future.get 會如何呈現？
3. 工作忽略中斷一直迴圈，即使 cancel(true) 回傳 true，是否能保證 worker 停止？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/02-concurrency/10-lab.md](../../solutions/02-concurrency/10-lab.md)，不要先看。

## 學習教材

`ExecutorService` 讓提交者與 worker 分離，避免每項工作直接建立 Thread。Runnable 無回傳值；Callable<V> 可回傳結果並拋例外；`submit(Callable<V>)` 回傳 Future<V>，Future 是稍後取得結果的控制句柄。

`get()` 阻塞到完成；`get(n,TimeUnit.MILLISECONDS)` 只限制等待時間。逾時是 TimeoutException，工作例外包成 ExecutionException；工作被取消是 CancellationException；等待者自身被中斷是 InterruptedException。Future.cancel(true) 嘗試中斷工作，無法強制停止不配合中斷的任務。

```java
var pool = java.util.concurrent.Executors.newSingleThreadExecutor();
try {
    var result=pool.submit(()->"device-" + 42);
    System.out.println(result.get()); // device-42
} finally {
    pool.shutdown(); // 不再接受提交；已提交工作可以執行
}
```

`shutdownNow()` 嘗試中斷執行中工作、回傳尚未開始的工作，且不等待實際終止；若需要等待可搭配 awaitTermination。若等待者中斷，讓 InterruptedException 傳回上層，不把它偽裝成一般錯誤；若 API 不允許傳出，應恢復中斷旗標。只有明確擁有 executor 的模組才應關閉它。長生命週期服務不要每請求建立 thread pool；本 Lab 為單次呼叫特意擁有一個簡單 pool。

## 實作任務

建立 `static String run(Callable<String> task,long timeoutMs) throws InterruptedException`。每次呼叫擁有單 worker executor，提交任務。成功回傳任務原字串；執行錯誤回 FAILED；逾時回 TIMEOUT 並嘗試停止工作；呼叫者等待時中斷，原 InterruptedException 傳出。任一路徑都必須發起 executor 關閉。假設 timeoutMs 為正值、task 非 null，工作能配合中斷。

測試：成功 OK；任務拋 IllegalStateException 回 FAILED；長 sleep 且期限 100ms 回 TIMEOUT，工作應收到中斷；已中斷的呼叫者等待長工作須收到 InterruptedException。

骨架已提供：先將 starter/Main.java 複製到本目錄再自行完成。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
cp starter/Main.java Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [Future Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Future.html)
- [ExecutorService Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html)
