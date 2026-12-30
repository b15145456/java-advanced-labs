# Lab 15｜參考解答

完成實作與掌握程度檢查後再閱讀。

## 完整參考程式

`RetentionLab.java`：

```java
import java.util.ArrayDeque;
import java.util.Deque;

public class RetentionLab {
    record Payload(int id, byte[] bytes) {}
    static final Deque<Payload> HISTORY = new ArrayDeque<>();

    public static void main(String[] args) {
        boolean bounded = args.length == 2 && args[0].equals("safe");
        boolean unbounded = args.length == 1 && args[0].equals("bad");
        if (!bounded && !unbounded) throw new IllegalArgumentException("bad | safe 1..8");
        int capacity = bounded ? Integer.parseInt(args[1]) : Integer.MAX_VALUE;
        if (bounded && (capacity < 1 || capacity > 8))
            throw new IllegalArgumentException("capacity must be 1..8");
        for (int i = 1; i <= 80; i++) {
            if (HISTORY.size() == capacity) HISTORY.removeFirst();
            HISTORY.addLast(new Payload(i, new byte[1024 * 1024]));
            if (i % 10 == 0) System.out.printf("processed=%d retained=%d%n", i, HISTORY.size());
        }
        System.out.printf("retained=%d first=%d last=%d%n",
                HISTORY.size(), HISTORY.getFirst().id(), HISTORY.getLast().id());
    }
}
```

## 設計理由、替代與常見錯誤

容量達上限時先移除最舊資料再配置新資料，降低峰值；即使資料暫時仍在 heap，已移除的物件若無其他參考就可回收。Deque 的兩端操作適合 FIFO 歷史。也可採用固定陣列（環狀索引），但要管理初始狀態與覆蓋次序；若要保留依時間而非筆數的歷史，需 expiry 機制並設總量保護。真正的多執行緒服務還需要同步或資料結構本身的 thread safety，不是此 Lab 的主要能力。

常見錯誤：只在末尾 clear（過程中仍會 OOM）、捕捉 OOM 後繼續、把 OOM 歸因於 GC 沒運作、容量邊界 off-by-one、只輸出 size 卻保留了錯誤的 IDs。

## 驗證紀錄

驗證日期 2026-12-30；Debian OpenJDK 21.0.13.1；G1 GC。此環境缺少獨立 javac 啟動檔與 Java 17 API signature archive，因此使用內建 compiler module 以 Java 17 語法與 class-file target 編譯：
```sh
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 RetentionLab.java
java -Xmx64m -Xms64m -Xlog:gc RetentionLab bad
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 4
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 1
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 0
```
Java 21 實際執行驗收；Java 17 runtime 與 `--release 17` 未驗證。

| 模式 | 實測 |
|---|---|
| bad | exit=1；Pause Full 63M→63M(64M)，出現 OutOfMemoryError |
| safe 4 | exit=0；80 筆完成，retained=4 first=77 last=80；GC 27M→7M(64M) |
| safe 1 | exit=0；80 筆完成，retained=1 first=80 last=80 |
| safe 0 | exit=1；IllegalArgumentException: capacity must be 1..8 |

以上特定 GC 觀察數值不是其他環境的驗收門檻。

## 掌握程度檢查答案

1. 不行。如果 static List 仍由存活的 class 強參考，陣列仍強可達；只有移除所有相應保留路徑才有回收可能。
2. 不行。短時間配置量大也會形成峰值。需要追蹤同一負載下 GC 後 live set 趨勢，並檢查 heap histogram 或 heap dump 中的保留路徑和業務生命週期。
3. 不保證。4×30 MiB 超過 heap 限制，且物件 overhead、其他資料與 GC 空間亦要計入。限制個別 payload 大小與整體 byte budget；視需求拒收、落地或串流處理。不能只用 count 當預算。
