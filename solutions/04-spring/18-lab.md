# 18｜參考解答

完成練習後再打開。

## 參考實作與測試

用完整類別取代共用 Maven 專案的 `src/test/java/learn/Lab18Test.java`（不需要其他檔案）：

```java
package learn;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Lab18Test {
    static int clamp(int value, int min, int max) {
        if (min > max) throw new IllegalArgumentException("Invalid interval");
        return Math.max(min, Math.min(value, max));
    }

    @Test void inside() { assertEquals(7, clamp(7, 0, 10)); }
    @Test void below() { assertEquals(0, clamp(-3, 0, 10)); }
    @Test void above() { assertEquals(10, clamp(20, 0, 10)); }
    @Test void lowerBoundary() { assertEquals(0, clamp(0, 0, 10)); }
    @Test void upperBoundary() { assertEquals(10, clamp(10, 0, 10)); }
    @Test void singlePoint() { assertEquals(5, clamp(12, 5, 5)); }
    @Test void invalidInterval() {
        assertThrows(IllegalArgumentException.class, () -> clamp(0, 10, 0));
    }
}
```

執行 `mvn -Dtest=Lab18Test test`。預期完整七項測試通過。

## 設計理由、替代方案與常見錯誤

先驗證合約，再限制上下界；Math.min/max 不需要額外的加法減法，不會因計算距離產生 int overflow。另一種做法是三個分支（低、區間內、高）並在第一個分支前驗證上下界，可讀性同樣良好。測試可改為參數化測試，但本關保留獨立方法以凸顯邊界與錯誤型別。常見錯誤是允許 min>max、把 min==max 當非法、用 assertThrows(Exception.class) 遮蔽非預期例外、或沒有先以原實作觀察測試失敗。

## 掌握程度答案

1. (7,0,10)、(0,0,10)、(10,0,10) 會通過；只測區間內與界線不能覆蓋所有缺陷，單正常資料與邊界正好是回傳原值時無法抓出恆等函式。
2. 較精確的斷言可以擋下 NullPointerException 等無關失敗；assertThrows 仍允許指定型別的子類別。
3. 還沒執行測試。先檢查 Java 版本、import、語法、依賴解析與 test-compile 的第一個錯誤訊息，再重新執行。

## 驗證紀錄

- 指定環境：Java 17 相容、Spring Boot 3.5.16 管理 JUnit 5、Maven 3.9+。
- 已用 OpenJDK 21.0.13.1 的 source-file launcher 獨立執行相同 clamp 方法與七個契約案例：原實作違反四項契約，參考解答 7/7 通過。Maven / JUnit 整體測試 **未驗證**：此次執行環境沒有 Maven，也沒有本地 JUnit/Spring 依賴。
