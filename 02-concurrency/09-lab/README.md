# Lab 09｜Race Condition、synchronized 與 AtomicInteger

**學習目標：** 在多執行緒共享狀態下保證單一更新的原子性，並區分可見性與原子性。

**先備知識：** Java class、lambda 與介面（Lab 08）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. 一般 int 改成 volatile int，計算 `count++` 能保證正確嗎？兩個同步執行緒可以如何交錯？
2. 主執行緒不 join 就讀結果，即使 worker 更新都原子，有哪些可能？
3. 兩個庫存欄位 A/B 必須保持總和不變，改用兩個 AtomicInteger 是否足夠？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/02-concurrency/09-lab.md](../../solutions/02-concurrency/09-lab.md)，不要先看。

## 學習教材

每個執行緒有自己的 stack，卻可持有相同 heap 物件的參考。共享欄位的 read-modify-write（讀取、計算、寫回）由多步組成，不同步交錯就可能 lost update。假設兩個執行緒同時讀取庫存 10 各扣 1，若都寫回 9，最終少扣一次。

`volatile` 提供欄位寫入對後續讀取的 happens-before，但不讓 read-modify-write 成為不可分割操作。使用同一 monitor 的 `synchronized` 讓競爭執行緒依序進入臨界區，且解鎖發生於下一次鎖定之前（happens-before）。`AtomicInteger` 的單一操作如 incrementAndGet、addAndGet、compareAndSet 有原子性，但多個獨立 atomic 呼叫不能組成一筆原子交易。

```java
class Inventory {
    private int stock=10;
    synchronized boolean reserve(int n) {
        if(stock<n)return false;
        stock-=n;
        return true;
    }
}
var inventory=new Inventory();
var approved=new java.util.concurrent.atomic.AtomicInteger();
Runnable buy=()->{if(inventory.reserve(7)) approved.addAndGet(1);};
Thread a=new Thread(buy), b=new Thread(buy);
a.start(); b.start(); a.join(); b.join();
System.out.println(approved.get()); // 1
```

`Thread.start` 啟動工作；`join` 成功回傳後才保證該執行緒的活動對呼叫者可見（不等於保證多工更新皆未遺失）。啟動所有 worker 再等全部結束；不要以 sleep 猜工作完成。鎖適合多欄位 invariant，需要設計一致的鎖；原子計數器適合單欄位更新，但高競爭仍可能增加成本。

## 實作任務

實作 `Main.unsafe(int workers,int iterations)`、`locked`、`atomic`，每個 worker 模擬 iterations 個事件。三版本分別使用一般共享 int、鎖保護及原子計數，全部工作完成才回傳總數。參數為非負且總數不溢位；零個 worker 或零次事件結果為 0；方法保留 InterruptedException。

8×10000，4×1000 與 0 組合均需驗收。locked 和 atomic 每次必須符合 workers × iterations。unsafe 重複執行五次記錄值，但不保證能重現 lost update；不以每次都出錯為通過條件。

骨架已提供：先將 starter/Main.java 複製到本目錄再自行完成。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
cp starter/Main.java Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [Java Language Specification §17.4.5 happens-before](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.4.5)
- [AtomicInteger Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/atomic/AtomicInteger.html)
