# Lab 16｜參考解答

先自行診斷取得證據再閱讀。

## 完整程式

`DeadlockLab.java`：

```java
import java.util.concurrent.CountDownLatch;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;

public class DeadlockLab {
    static final Object A = new Object(), B = new Object();
    static final CountDownLatch BOTH_OWNED = new CountDownLatch(2);
    static final CountDownLatch START = new CountDownLatch(1);
    static int operations;

    static void await(CountDownLatch gate) {
        try { gate.await(); }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted", e);
        }
    }
    static void bad(Object first, Object second) {
        synchronized (first) {
            BOTH_OWNED.countDown();
            await(BOTH_OWNED);
            synchronized (second) { operations++; }
        }
    }
    static void fixed() {
        await(START);
        synchronized (A) {
            synchronized (B) { operations++; }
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
        if (args.length != 1 || !(args[0].equals("bad") || args[0].equals("fixed")))
            throw new IllegalArgumentException("bad | fixed");
        boolean fix = args[0].equals("fixed");
        Thread x = new Thread(fix ? DeadlockLab::fixed : () -> bad(A, B), "worker-A");
        Thread y = new Thread(fix ? DeadlockLab::fixed : () -> bad(B, A), "worker-B");
        x.setDaemon(true);
        y.setDaemon(true);
        x.start();
        y.start();
        START.countDown();
        System.out.println("PID=" + ProcessHandle.current().pid());
        if (!fix) {
            observeDeadlock();
            Thread.sleep(15_000);
            return;
        }
        x.join(1_500);
        y.join(1_500);
        if (x.isAlive() || y.isAlive() || operations != 2)
            throw new AssertionError("workers did not complete");
        System.out.println("operations=" + operations);
    }
}
```

## 設計理由與取捨

bad 的等待圖 worker-A 持有 A，等待 worker-B 的 B；worker-B 持有 B，等待 worker-A 的 A。兩者互相等待。fixed 保證每一條更新路徑都先 A 後 B；因此不能出現持有 B 而等待 A 的反向邊。START 僅在持鎖前作為起跑閘門，兩個操作都在取得兩把鎖後執行；join 後確認 worker 結束和 operations=2。monitor 亦提供 operations++ 所需的互斥。

替代方法：若可改變資源模型，使用單一鎖或原子交易（減少同步錯誤但可能限制平行度）；若採有時間上限的 tryLock，失敗需正確釋放已持有的鎖並定義 retry / backoff/放棄語意。常見錯誤：仍在 A monitor 內等待對方也能持有 A 的 latch；只改其中一個執行路徑；join 返回即宣告成功；忽略死鎖，只以 daemon 使程序結束。

## 實際驗證

2026-12-30，Debian OpenJDK 21.0.13.1，編譯用 `java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 DeadlockLab.java`。Java 17 runtime 與 --release 未驗證。

- bad：程式內 ThreadMXBean 找到兩個 worker 互相等鎖；另使用 Linux `kill -3 <PID>` 取得 JVM 原生 thread dump，顯示 `Found one Java-level deadlock:`。
- dump 摘要實測：

```text
"worker-A":
  waiting to lock ... (object 0x000000076de15140, a java.lang.Object),
  which is held by "worker-B"
"worker-B":
  waiting to lock ... (object 0x000000076de15130, a java.lang.Object),
  which is held by "worker-A"
```

- MXBean 同樣指出 worker-A blocked on Object@7cc355be、locked Object@1d81eb93，worker-B 相反。識別值只在各自診斷輸出內配對。
- fixed：重複執行 10 次，每次 `operations=2`，正常退出；無 join timeout。
- jcmd attach 在此隔離環境未能取得 target socket（AttachNotSupportedException），因此 **jcmd 外部 attach 未驗證成功**；上述兩種替代診斷已實際完成。

## 掌握程度檢查答案

1. 不能。先看該鎖持有者是否也等待其他鎖或條件，再看後續 dump；若 B 繼續處理且釋放鎖，A 就能前進。要找閉合的等待相依循環。
2. 不能。雖消除了反向取得 monitor 的循環，latch 的條件相依仍可能形成循環。應把等待條件放在持鎖區外或重新安排依賴。
3. 不能。有限時間的 join 返回後先檢查 `isAlive()`；若仍活著要以 timeout/驗收失敗處理，並檢查實際操作計數。
