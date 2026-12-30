# Lab 12｜ConcurrentHashMap 與原子 Map 操作

**學習目標：** 在多執行緒中維護每個 key 的一致更新，避免 thread-safe 容器上的複合操作競爭。

**先備知識：** HashMap（[Lab 01](../../01-java-core/01-lab/README.md)）及原子更新、join（[Lab 09](../09-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. ConcurrentHashMap 上分別執行 get、put，若兩執行緒讀到同值會發生什麼？
2. 記錄 A 與 B 必須要麼都成功、要麼都失敗，使用兩次 map 原子更新足夠嗎？
3. remapper 回 null 有何結果？若 remapper 執行慢 I/O 有何影響？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/02-concurrency/12-lab.md](../../solutions/02-concurrency/12-lab.md)，不要先看。

## 學習教材

ConcurrentHashMap 支援安全併發查詢及更新，不代表由多個 API 呼叫構成的動作是原子的。例如兩個 worker 依序 get("A")、加 1、put("A")，可因同時看到舊值而遺失更新。

`merge(K key,V value,BiFunction remapper)`：缺 key 就寫入 value，存在值時原子地以 remapper(oldValue,value) 決定新內容，回傳 null 則移除。compute(K,BiFunction) 讓 remapper 取得 key、舊值（無值為 null），也以 null 表示移除；computeIfAbsent 適合缺值時才建立。ConcurrentHashMap 不接受 null key/value。remapper 應短小，不在其內修改同一 map 的 mapping、不做慢 I/O，因其他更新可能被其阻塞。

```java
var table=new java.util.concurrent.ConcurrentHashMap<String,String>();
table.merge("switch-1","up",(oldValue,newValue)->oldValue+" / "+newValue);
table.merge("switch-1","down",(oldValue,newValue)->oldValue+" / "+newValue);
System.out.println(table.get("switch-1")); // up / down
```

每個 key 的 update 可具原子性；不同 key 串在一起並非 transaction。size 和迭代在更新中可反映中間狀態，不應當作整體一致 snapshot。額外一致性需求要以共同鎖或其他資料模型處理。

## 實作任務

自行建立 `static Map<String,Integer> count(int workers,int iterations)throws InterruptedException`。每個 worker 執行 iterations 迴圈，每次記錄 A 事件，從零起算的偶數索引另記錄 B 事件。全部工作完成才回 map；使用 concurrent map 更新，不可使用全域 synchronized，也不可用 get/put 的分離組合；輸入非負且結果不溢位，零迴圈或零 worker 時回空 map。

驗收：
- count(4,500) → A=2000，B=1000。
- count(2,3) → A=6，B=4。
- count(4,0) → 空；count(1,1) → A=1，B=1。

本關不提供骨架，請依介面需求自行建立 Main.java。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
# 自行建立 Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [ConcurrentHashMap Java 17 API：merge、compute](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
