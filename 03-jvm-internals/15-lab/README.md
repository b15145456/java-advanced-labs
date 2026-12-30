# Lab 15｜JVM Heap、Stack 與保留參考

預估 45–60 分鐘。先備：Lab 01（集合與參考）、Java 陣列與類別。

**學習目標：** 能從物件的可達性與 GC log 判斷記憶體成長原因，並修正無界保留參考問題。

先做最後的掌握程度檢查；若都能答對並解釋原因，且能重現並修復問題，可跳過本 Lab。

## 學習教材

JVM 每個 thread 各有自己的 stack，方法調用產生 frame，內有區域變數、操作數及其他執行資訊。Heap 為物件及陣列的主要配置區域，由 threads 共享。JIT 可能消除部分配置，不能把「區域變數在 stack」誤解成「區域變數所指的物件一定在 stack」。

GC 依可達性判斷物件是否仍有存活必要。Thread 的活動 frame、class loader 等可提供 GC Roots；靜態欄位可透過 class 的存活關係形成長期保留路徑。若新物件被集合強參考，即使業務不需要，GC 仍無法回收。物件不再強可達也只是可回收，不保證立刻回收。

例子：UI 篩選器需要暫存最近一次查詢的結果。以下示範兩個參考共用同一物件的情況，與本題的連續配置不同。

```java
byte[] query = new byte[1024];
byte[] preview = query;
query = null;          // 仍有 preview 指向原陣列
System.out.println(preview.length); // 1024
preview = null;        // 若無其他參考，原陣列可被 GC 回收
```

觀察 GC：`java -Xmx64m -Xms64m -Xlog:gc 類別` 固定 heap 上限並印出 GC 事件。日誌中的 `27M->7M(64M)` 表示此事件前後使用量及容量；實際數字依 collector、JDK 和配置量而異。正常負載會持續配置及回收，不能以一次使用量高直接判定 leak。相同負載下 GC 後使用量持續攀升且保留路徑符合業務不需要的資料，才有較強證據。

在集合內保留歷史資料時，可考慮限制數量、限制總位元組、過期失效或將資料持久化。數量限制只適合大小相近的資料；資料大小差異大時仍可能超出記憶體預算。Deque 可以在兩端插入、刪除及查看元素，`isEmpty`、`size`、`addLast`、`removeFirst`、`getFirst`、`getLast` 都是本題可用操作；`removeFirst/getFirst/getLast` 對空集合會拋例外。靜態欄位本身不是錯誤，無界且不必要的保留才是問題。提高 heap 或要求 GC 都不能讓仍強可達的物件變成可回收。

相關 API 與官方閱讀（補充，不需整章讀完）：
- [JVMS §2.5.2–2.5.3、§2.6（Stack、Heap、Frame）](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-2.html)
- [Oracle Java 21 Troubleshooting：Memory Leaks](https://docs.oracle.com/en/java/javase/21/troubleshoot/troubleshooting-memory-leaks.html)
- [Java 17 Deque API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Deque.html)

## 實作任務

模擬遙測系統重複接收 80 筆大小相同的 payload；既有故障程式會把所有資料留在記憶體。以下是故障重現，不是修正解答。建立 `RetentionLab.java`：

```java
import java.util.ArrayDeque;
import java.util.Deque;

public class RetentionLab {
    record Payload(int id, byte[] bytes) {}
    static final Deque<Payload> HISTORY = new ArrayDeque<>();
    public static void main(String[] args) {
        for (int i = 1; i <= 80; i++) {
            HISTORY.addLast(new Payload(i, new byte[1024 * 1024]));
            if (i % 10 == 0) System.out.printf("processed=%d retained=%d%n", i, HISTORY.size());
        }
        System.out.printf("retained=%d first=%d last=%d%n",
            HISTORY.size(), HISTORY.getFirst().id(), HISTORY.getLast().id());
    }
}
```

1. 增加 `bad` 模式保留原行為，和 `safe N` 模式，只允許保留最新 N 筆；N 必須為 1–8，其他參數不合法。每筆仍必須配置 1 MiB；不能改變負載、提高 heap、呼叫 System.gc、忽略錯誤或只在程式結尾清空。
2. 使用同一 JDK、相同 heap 設定比較兩個模式，記錄退出狀態、處理進度、最終保留筆數 / ID、至少一行有意義的 GC 前後數值。解釋差異及物件保留路徑。本機實驗即可，不要在生產服務執行。

### 驗收

```sh
javac --release 17 -encoding UTF-8 RetentionLab.java
java -Xmx64m -Xms64m -Xlog:gc RetentionLab bad
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 4
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 1
java -Xmx64m -Xms64m -Xlog:gc RetentionLab safe 0
```

| 輸入 | 期望 |
|---|---|
| bad | Heap 不足導致 JVM 非正常退出，記錄 GC 與 OOM |
| safe 4 | 完成 80 筆、每次保留筆數不超過 4，最後 `retained=4 first=77 last=80` |
| safe 1 | 完成 80 筆、每次保留筆數不超過 1，最後 `retained=1 first=80 last=80` |
| safe 0 | 非正常退出並說明容量不合法 |

GC log 格式、耗時與 OOM 發生的第幾筆不固定，不以特定數字判定通過。若你的 JDK 結果不同，先確認配置與 heap 限制，再以實際證據分析。

## 掌握程度檢查

1. 同一陣列同時被區域變數與 static List 參考，將區域變數指派 null 後可回收嗎？為什麼？
2. 若穩態下 GC 後 heap 使用量回到接近固定的基線，但瞬間峰值很高，能斷定 memory leak 嗎？還需要什麼證據？
3. 如果保留最新四筆，但每筆 payload 可能有 30 MiB，這個設計能保證在 64 MiB heap 下不 OOM 嗎？應改哪些限制？

完成後不看教材，用另一種集合或不同容量重做，並在課程 README 紀錄日期。
