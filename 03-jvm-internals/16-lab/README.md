# Lab 16｜Thread Dump 與 Deadlock 診斷

預估 50–70 分鐘。先備：Lab 09（synchronized 與可見性）、Lab 10（Thread lifecycle）。

**學習目標：** 能用 thread dump 的鎖持有/等待證據確認死鎖，並以可驗收的同步策略解除循環等待。

先做掌握程度檢查；若都能解釋且能實際診斷、修正，再跳過。

## 學習教材

每個 Java 物件可作為 monitor。`synchronized (obj)` 進入前取得 monitor，離開區塊（包含例外）才釋放。若另一 thread 已持有同個 monitor，競爭者可能呈現 `BLOCKED`。阻塞本身不一定是 bug：鎖擁有者還在做有限工作，結束就會釋放。

Deadlock 是循環相依，最常見情況為互斥、持有且等待、無強制取走鎖、循環等待同時存在。Thread dump 的 stack frame 能顯示程式停在哪個方法，`waiting to lock` 與 `locked` 表現等待及持有的 monitor；用同一份 dump 中的 object identifier 配對，不可把不同次 dump 的位址直接視為相同物件。

例：資源 R、S、T 的等待圖如下（不是本題的兩個 worker）。

```text
job-1 owns R; waits for S
job-2 owns S; waits for T
job-3 owns T; waits for R
```

可以畫出 job-1 → job-2 → job-3 → job-1；所有工作相互等待，沒有單一工作能先前進。只看到 job-1 BLOCKED 仍不足以確定是否有循環。

消除循環的方法之一是制定全域資源排序，要求所有需要多把鎖的路徑依同一順序取得；也可使用單一大鎖，但會失去獨立資源的平行性。`ReentrantLock.tryLock(timeout,unit)` 能在逾時後選擇釋放、重試或返回錯誤，但需要在 finally 保證 unlock，還須避免 livelock / starvation。不應以延長 sleep 代替修正。注意在持鎖區內等待 latch / future / 外部 IO 也可能造成非 monitor 型的相依阻塞。

實驗用 CountDownLatch：counter 初始 N，`countDown()` 使 counter 減一；`await()` 持續等到零（可中斷）；它不會釋放 thread 已持有的其他 Java monitor。Thread `join(ms)` 是有時間上限的等待，返回後要用 `isAlive()` 判斷是否完成，不能只以 join 已返回代表成功。Daemon thread 不會阻止 JVM 在所有 non-daemon threads 結束後退出。

診斷指令（只診斷自己啟動的程序）：

```sh
jcmd -l
jcmd <PID> Thread.print -l
```

若精簡 JDK 或容器限制 attach，可用完整 JDK 的 Linux/macOS HotSpot JVM 的 `kill -QUIT <PID>`（發送 SIGQUIT；預設把 thread dump 印在目標程序終端），或程式內 ThreadMXBean.findDeadlockedThreads() 與 getThreadInfo(ids,true,true) 顯示鎖持有/等待。JVM 啟動選項或系統可能限制這些方法，不要為本 Lab 修改生產系統。

- [Oracle ThreadMXBean API（Java 17）](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadMXBean.html)
- [jcmd 指令（Java 17）](https://docs.oracle.com/en/java/javase/17/docs/specs/man/jcmd.html)
- [CountDownLatch API（Java 17）](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CountDownLatch.html)

## 實作任務

某資源配置服務兩條路徑都必須順利取得兩個資源 monitor，才能更新共用操作計數。以下故障案例刻意保證雙方在競爭第二把鎖前都持有第一把鎖。建立 `DeadlockLab.java`（用於觀察故障，非修正）：

```java
import java.util.concurrent.CountDownLatch;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;

public class DeadlockLab {
    static final Object A = new Object(), B = new Object();
    static final CountDownLatch BOTH_OWNED = new CountDownLatch(2);
    static int operations;
    static void bad(Object first, Object second) {
        synchronized (first) {
            BOTH_OWNED.countDown();
            try { BOTH_OWNED.await(); }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            synchronized (second) { operations++; }
        }
    }
    static void observeDeadlock() throws InterruptedException {
        var bean = ManagementFactory.getThreadMXBean();
        for (int n = 0; n < 20; n++) {
            long[] ids = bean.findDeadlockedThreads();
            if (ids != null) {
                for (ThreadInfo info : bean.getThreadInfo(ids, true, true)) System.out.println(info);
                return;
            }
            Thread.sleep(100);
        }
        System.out.println("No deadlock detected in observation window");
    }
    public static void main(String[] args) throws InterruptedException {
        Thread x = new Thread(() -> bad(A, B), "worker-A");
        Thread y = new Thread(() -> bad(B, A), "worker-B");
        x.setDaemon(true); y.setDaemon(true);
        x.start(); y.start();
        System.out.println("PID=" + ProcessHandle.current().pid());
        observeDeadlock();
        Thread.sleep(15000);
    }
}
```

1. 先重現 `bad` 模式，使用 jcmd（或上述替代方式）取得證據，列出兩個 worker 各自持有的 lock、等待的 lock 及程式位置，畫出循環。
2. 保留原故障作為對照；新增 `fixed` 模式，兩個 worker 都確實取得 A、B 兩個 monitor 並各完成一次操作。兩者仍要在同一次執行中並行啟動；不得改成先完成第一個再啟動第二個、改用單一全域鎖、跳過任一操作或以強制中斷換取退出。不得讓 worker 持鎖時等待另一個 worker 必須取得同把鎖才可觸發的條件。

### 驗收

```sh
javac --release 17 -encoding UTF-8 DeadlockLab.java
java DeadlockLab bad
# 另一個終端：使用上述 jcmd 指令（PID 為程式輸出的數字）
java DeadlockLab fixed
```

- bad：自動在約 15 秒後退出；診斷需含兩個 worker 的互相等待關係及 stack frame。位址與 PID 不固定。
- fixed：啟動兩個 worker，等待上限總計 3 秒，兩者皆已結束，印出 `operations=2`。若超時或 count != 2，必須回報失敗而非正常成功。重複執行至少 10 次。
- 記錄修正前後程式差異、等待圖及修正後不是只靠運氣通過的理由。

## 掌握程度檢查

1. Dump 中 A BLOCKED，B RUNNABLE 且持有 A 等待的鎖；沒有其他等待證據。能判定 deadlock 嗎？下一步怎麼確認？
2. 若兩段方法都先取得 A 再取得 B，但其中一段持有 A 時等待一個只能由另一段呼叫 countDown 的 latch，能保證不死鎖嗎？為什麼？
3. `t.join(1000)` 返回但 t 仍 alive，應視為任務完成嗎？固定版本應如何驗收？

隔幾天改成三個資源再重做，記錄日期。
