# Lab 17｜JFR 與 CPU Hotspot 定位

預估 60–90 分鐘。先備：Lab 10（Thread lifecycle、中斷）、Lab 16（thread stack 與診斷證據）。

**學習目標：** 能以 JFR 執行樣本及可重現的 CPU / wall-time 量測定位不必要的 CPU 工作，並證明改善沒有縮減原有的工作需求。

先做掌握程度檢查；若能說明且實際量測過類似案例，可以跳過。

## 學習教材

CPU 使用率突然升高，原因可能是大量實際計算、busy waiting、GC、JIT、解鎖競爭等，不能只從使用率判斷是哪個 Java method。CPU time 是 thread 真正執行的累積時間，wall time 包含排程與等待；兩者差異可協助區別計算型與等待型工作。CPU time 宜和相同負載、相同觀察範圍的 wall time 比較。

以一個不同的資料壓縮案例為例：如果壓縮 200 個 block 花 wall time 4 秒、thread CPU 3.8 秒，且多數 execution samples 最上方是 transform()，它可能是 CPU-bound；若發送 200 個 block 花 5 秒但 thread CPU 0.1 秒，則大量時間不是在該 thread 執行 CPU。後者可能等待網路/磁碟/鎖，不能單憑 CPU 數字判定「全程是網路等待」。應再看 stack 與對應 I/O 或鎖事件。

Java Flight Recorder (JFR) 記錄 JVM/應用事件。使用 `settings=profile` 擷取 execution samples，之後用 `jfr summary` 先確認有事件，再用 `jfr print --events jdk.ExecutionSample` 檢查 stack trace。Sample 是時間點的觀察，不是 method 呼叫次數；同一 sample 可能同時包含某個 method 與呼叫它的 caller。先看頂部 active frame、再觀察呼叫鏈。少量樣本不能精確換算到 CPU 毫秒，應重跑並延長相同工作負載。錄製會有額外成本，不能用一次錄製數字直接承諾正式效能。

例如，若另一個程式 ExamplePrinter 在 stack 上反覆出現 `Formatter.format` 呼叫，而 CPU 使用確實偏高，就先查這個方法是否在熱路徑過度格式化。重新設計後要在相同輸出數量、相同輸出語意及同樣測試環境重跑，避免靠刪除真正必要的計算取得改善。

### 量測與等待 API

```java
long before = System.nanoTime();
// 執行要量測的工作
long elapsedNs = System.nanoTime() - before;
```

`nanoTime` 用於 elapsed time（差值），不是日期時間；ThreadMXBean 的 `getCurrentThreadCpuTime()` 回傳該 thread 的 CPU time，需先確認支援且已啟用；回傳 -1 不能當成 0。這個量測不含其他 thread 的 GC、JIT 等 CPU 時間，所以不是整個 process 的 CPU usage。

Busy wait 不斷檢查條件會佔用 CPU；若只需要等待固定時間，`Thread.sleep(ms)` 會讓 thread 暫時停止執行、可提早被 interrupt（丟出 InterruptedException），實際等待受 OS 排程影響，不保證剛好指定的時間。若等待外部事件，可使用 blocking queue、condition、latch 等具體同步工具；短時間 spin 有較低喚醒延遲的潛在好處，但不適用於不必要的毫秒級空轉。不應以 busy loop 作一般定時機制。

官方補充（與上述學習教材互相對照）：
- [Flight Recorder Configurations（Java 17）](https://docs.oracle.com/en/java/javase/17/jfapi/flight-recorder-configurations.html)
- [jfr（Java 17）](https://docs.oracle.com/en/java/javase/17/docs/specs/man/jfr.html)
- [ThreadMXBean API（Java 17）](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadMXBean.html)
- [Java Troubleshooting：Diagnostic Tools](https://docs.oracle.com/en/java/javase/21/troubleshoot/diagnostic-tools.html)

## 實作任務

一個控制器的 heartbeat 校驗模擬程式每次要等待至少約 30ms 才能進入下一輪。故障版把等待變成無效算術空轉，不代表必要的業務計算。請定位 hotspot，再修正等待策略。保留每輪的等待語意，工作次數仍為 160。Checksum 只是阻止故障版的任意計算被忽略的診斷值，不是 heartbeat 的輸出要求。

以下 `HotspotLab.java` 為故障刺激與量測程式，可直接建立（它不是修正解答）：

```java
import java.lang.management.ManagementFactory;

public class HotspotLab {
    static long busyPause() {
        long deadline = System.nanoTime() + 30_000_000L;
        long noise = 1;
        while (System.nanoTime() < deadline) noise = (noise * 31 + 7) % 1000003;
        return noise;
    }
    public static void main(String[] args) throws InterruptedException {
        var bean = ManagementFactory.getThreadMXBean();
        boolean supported = bean.isCurrentThreadCpuTimeSupported();
        if (supported && !bean.isThreadCpuTimeEnabled()) bean.setThreadCpuTimeEnabled(true);
        long cpu0 = supported ? bean.getCurrentThreadCpuTime() : -1;
        long t0 = System.nanoTime(), checksum = 0;
        for (int count = 0; count < 160; count++) checksum ^= busyPause();
        long wall = System.nanoTime() - t0;
        long cpu = supported ? bean.getCurrentThreadCpuTime() - cpu0 : -1;
        System.out.printf("processed=160 wallMs=%d threadCpuMs=%d checksum=%d%n",
            wall / 1_000_000, cpu < 0 ? -1 : cpu / 1_000_000, checksum);
    }
}
```

1. 增加 `bad` 與 `fixed` 模式，保留故障的原樣；先錄製 bad 的 JFR，找出主要 execution sample 的 active method 與 caller、計算 thread CPU / wall ratio。
2. fixed 需維持 160 輪，每輪等待約 30ms（不要縮短等待），不能再持續進行無用的算術；應能在中斷時停止，而非吞掉 InterruptedException。量測程式不應改變。
3. 以同樣 JVM 版本及 JFR 設定重跑 fixed；比較兩份樣本與 CPU time。不要把 JFR 改成不同取樣設定來呈現改善。

### 驗收

```sh
javac --release 17 -encoding UTF-8 HotspotLab.java
java -XX:StartFlightRecording=settings=profile,dumponexit=true,filename=bad.jfr HotspotLab bad
jfr summary bad.jfr
jfr print --events jdk.ExecutionSample bad.jfr
java -XX:StartFlightRecording=settings=profile,dumponexit=true,filename=fixed.jfr HotspotLab fixed
jfr summary fixed.jfr
jfr print --events jdk.ExecutionSample fixed.jfr
```

在個人本機執行。只需少量負載，不要在生產服務直接執行診斷實驗。

- 兩次都輸出 processed=160；wall time 大約 4.8 秒或更長（依排程波動）；不可減少每輪等待來取得 CPU 改善。
- 兩個 .jfr 可讀，記錄各自樣本數、最常見的 application active method 與 caller；bad 若樣本為空，可重錄或合理延長兩邊的相同負載；fixed 若無 application sample 亦可能合理，以有效錄製、同一負載和 CPU 時間下降作交叉證據，不要求非零樣本。
- 回報實際 thread CPU / wall time 與差異。如果系統不支援 Thread CPU time，可標示 -1 不支援，另採 OS CPU 指標並說明量測對象。fixed CPU time 應明顯降低且結果可重現；不強制固定百分比。
- 解釋為什麼高 CPU 是這個不必要等待造成，以及為什麼修正保持原行為。

## 掌握程度檢查

1. method A 出現在 70 個 stack samples，是否代表呼叫過 70 次、且每次 CPU 耗時相同？為什麼？
2. fixed 的 wall time 略增，但 thread CPU time 大幅下降，是否必然是效能倒退？此案例該如何判斷？
3. 如果等待的是 Socket 收到訊息而不是固定時間，可不可以用 sleep 30ms 迴圈當唯一解？有哪些取捨？

幾天後調整等待時間與輪數，不看解答重新錄製比較。
