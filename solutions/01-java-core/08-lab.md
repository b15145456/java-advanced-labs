# Lab 08｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
public class Main {
    interface AlarmPolicy { boolean shouldNotify(int severity); }
    interface Notifier { void send(String id); }
    static class AlarmService {
        private final AlarmPolicy policy;
        private final Notifier notifier;
        AlarmService(AlarmPolicy policy, Notifier notifier) {
            this.policy=policy;
            this.notifier=notifier;
        }
        boolean handle(String id,int severity) {
            if (!policy.shouldNotify(severity)) return false;
            notifier.send(id);
            return true;
        }
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

決策與副作用分離，共用判斷成功後才呼叫通知，可單獨替換兩個依賴。可改用具名類別而非 lambda，當策略有狀態或複雜驗證更易讀；若 SMTP 障礙需 retry，應在通知器或明確的重試層規劃。硬編碼 threshold、fake 只回傳成功而不驗證副作用、吞掉例外都是常見錯誤。

## 掌握程度檢查答案

1. 永遠允許即讓這個輸入通過；換注入的策略即可，服務不變。
2. fake 收集 id，提供可觀察副作用；真正通訊協定、認證及外部連線仍需整合測試。
3. 具體依賴綁定在服務內，無法替換 fake；測試可能觸發真實網路，維護成本提高。
