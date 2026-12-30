# Lab 11｜ThreadPoolExecutor、BlockingQueue 與背壓

**學習目標：** 配置具有有限並行與有限排隊容量的 executor，透過可重現實驗判斷過載行為。

**先備知識：** ExecutorService 與 shutdown（[Lab 10](../10-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. core=2、max=8、無界 queue，在長工時高負載下是否會長到 8 個 worker？
2. 何時增加 queue 可能改善瞬間尖峰，何時反而惡化延遲？
3. CallerRunsPolicy 與 AbortPolicy 對 API request thread 的體驗差異？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/02-concurrency/11-lab.md](../../solutions/02-concurrency/11-lab.md)，不要先看。

## 學習教材

ThreadPoolExecutor 建立 thread pool 需要 corePoolSize、maximumPoolSize、keepAliveTime（時間與單位）、BlockingQueue<Runnable> 和拒絕策略。執行規則是：尚未達 core 時先建立 thread；達 core 後先嘗試入列；入列失敗才嘗試增至 maximum；若達上限或已 shutdown，拒絕任務。keepAliveTime 影響多餘空閒 worker 的生命週期，除非允許 core timeout，否則通常不影響 core。

建構子參數依序為 `(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, RejectedExecutionHandler handler)`；依需求決定數值及實際 queue、handler。

固定大小 pool 的核心與最大數相同。注意 `Executors.newFixedThreadPool(n)` 使用無界佇列，過載時會排隊而不是及時拒絕。無界 queue 可使延遲及記憶體持續成長，並掩蓋下游瓶頸。有界 queue（如 ArrayBlockingQueue）限制積壓。預設 AbortPolicy 明確以 RejectedExecutionException 告知呼叫者；CallerRunsPolicy 可讓提交者自己做任務形成節流，但會使提交端阻塞且 shutdown 後不執行；DiscardPolicy 有靜默遺失風險，除非允許 drop，通常不適合關鍵工作。

阻塞佇列簡化實驗：

```java
var q=new java.util.concurrent.ArrayBlockingQueue<String>(1);
System.out.println(q.offer("first"));  // true
System.out.println(q.offer("second")); // false
System.out.println(q.poll()); // first
```

可觀測工程實驗不應倚賴 sleep：CountDownLatch(n) 可用 countDown 將計數遞減，await 等至零。例如測試可用一個 latch 等 worker 到齊，另一個 latch 暫停 worker，精準控制 queue 在滿載時的狀態。任務釋放後使用 shutdown/awaitTermination 等待完成。

## 實作任務

自行建立 `static ThreadPoolExecutor createPool()`。最多 2 個同時執行的工作，另允許排隊 2 個工作（每個都是非 null Runnable），第 5 個尚未完成的工作必須明確拒絕（RejectedExecutionException），不能等到排隊空位，也不能在提交者直接執行。已接受工作不因拒絕而丟棄，釋放阻塞並正常關閉後 4 個工作都完成。不得使用無界佇列或無聲丟棄。

測試以 latch 確保首 2 個 worker 正在執行，並確認其後兩批可接受，過載拒絕。

本關不提供骨架，請依介面需求自行建立 Main.java。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
# 自行建立 Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [ThreadPoolExecutor Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)
- [Executors Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executors.html)
- [CountDownLatch Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CountDownLatch.html)
