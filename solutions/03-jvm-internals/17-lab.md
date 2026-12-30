# Lab 17｜參考解答

## 完整程式

`HotspotLab.java`：

```java
import java.lang.management.ManagementFactory;

public class HotspotLab {
    static long busyPause() {
        long deadline = System.nanoTime() + 30_000_000L;
        long noise = 1;
        while (System.nanoTime() < deadline) noise = (noise * 31 + 7) % 1000003;
        return noise;
    }
    static void pauseFixed() throws InterruptedException {
        Thread.sleep(30);
    }
    public static void main(String[] args) throws InterruptedException {
        if (args.length != 1 || !(args[0].equals("bad") || args[0].equals("fixed")))
            throw new IllegalArgumentException("bad | fixed");
        boolean fixed = args[0].equals("fixed");
        var bean = ManagementFactory.getThreadMXBean();
        boolean cpuSupported = bean.isCurrentThreadCpuTimeSupported();
        if (cpuSupported && !bean.isThreadCpuTimeEnabled()) bean.setThreadCpuTimeEnabled(true);
        long cpu0 = cpuSupported ? bean.getCurrentThreadCpuTime() : -1;
        long t0 = System.nanoTime();
        long checksum = 0;
        for (int count = 0; count < 160; count++) {
            if (fixed) pauseFixed();
            else checksum ^= busyPause();
        }
        long elapsed = System.nanoTime() - t0;
        long used = cpuSupported ? bean.getCurrentThreadCpuTime() - cpu0 : -1;
        System.out.printf("processed=160 wallMs=%d threadCpuMs=%d checksum=%d%n",
            elapsed / 1_000_000, used < 0 ? -1 : used / 1_000_000, checksum);
    }
}
```

## 設計理由、替代與常見錯誤

故障版的算術沒有業務用途，目的只是等待。fixed 讓 OS 排程其他 thread；仍保留每輪約 30ms 延遲、160 輪及量測。InterruptedException 向上傳遞使實驗可停止；若在服務層捕捉，應依 cancellation 語意處理並視情況恢復 interrupt flag。真正有訊息才處理的服務更適合阻塞 IO、BlockingQueue 或 event-driven 設計，不必周期性空輪詢。極低延遲場景可能選擇短 spin，但必須量化其額外 CPU 成本。

常見錯誤：刪除等待使 wall time 降低但違反需求、將 CPU time 誤寫成整個 process CPU、只看樣本筆數判斷絕對 CPU 毫秒、比較不同輪數或不同 recorder 設定、把偶爾出現的 sample 當成未改善。

## 實測結果

驗證日期 2026-12-30，Debian OpenJDK 21.0.13.1；內建 compiler module `-source 17 -target 17` 編譯。因此環境未提供獨立工具啟動檔，使用同一 JDK 的 jfr module 讀取實際錄製檔（非模擬）：

```sh
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 HotspotLab.java
java -XX:StartFlightRecording=settings=profile,filename=bad.jfr HotspotLab bad
java -m jdk.jfr/jdk.jfr.internal.tool.Main summary bad.jfr
java -m jdk.jfr/jdk.jfr.internal.tool.Main print --events jdk.ExecutionSample bad.jfr
# fixed 同樣方式，檔名不同
```

Java 17 runtime 與 --release 未直接驗證；實驗成功產出並讀取兩個 JFR。

| 觀察 | bad | fixed |
|---|---:|---:|
| 處理輪數 | 160 | 160 |
| wall time | 4,805ms | 4,837ms |
| 主 thread CPU | 4,788ms | 22ms |
| 主 thread CPU / wall | 約 99.6% | 約 0.45% |
| jdk.ExecutionSample | 10 | 1 |
| application sample 方法 | HotspotLab.busyPause，10 個樣本同時包含 caller main | HotspotLab.pauseFixed，1 次出現 |

壓力大小與 JDK/作業系統會改變數值；這次 sample 數很少，只能與 CPU time 和已知 workload 一起看，不應直接用 10:1 聲稱十倍效能。主 thread CPU 顯著下降、wall time 接近、輪數相同，表示主要不必要 CPU 工作被移除。

## 掌握程度檢查答案

1. 不代表。樣本是取樣時點的 stack，長時間運作的 method 更容易被抽到；同一方法可以在單次呼叫被多次取樣，短呼叫也可能從未被取樣。樣本數不是呼叫次數或精確耗時。
2. 不一定。此案例的目的為在 160 輪維持定時等待，同時降低空轉 CPU；wall time 接近約定等待總時間，CPU 使用下降，因此符合改善要求。若實際有 latency SLA，另量測 p95/p99 與 deadline 誤差。
3. 不宜當唯一解。定時 polling 可能增加最多接近 polling interval 的喚醒延遲，也可能在無訊息時持續喚醒；blocking I/O 或 selector 可由事件驅動，並依需求處理 timeout、interrupt、backpressure。sleep 只是固定延遲或有界退避的選項。
