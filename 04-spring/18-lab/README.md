# 18｜以測試確認邊界行為

45–60 分鐘 ｜先備：Java 方法與例外（Lab 06），已會測試設計可先做掌握程度檢查。

## 學習目標

能針對 Java 方法的契約選出能抓出缺陷的邊界測試，並用 Maven/JUnit 確認修正前後的行為。

## 學習教材

你在後端服務早已使用測試；這關重點不是重學測試觀念，而是確認 Java 專案內的執行方式與測試證據。

- Maven 的 `pom.xml` 記錄依賴、建置外掛與編譯版本。Maven lifecycle 有固定順序；跑 `mvn test` 會進行編譯、測試碼編譯，然後執行單元測試。不需要先 package；`mvn dependency:tree` 可查看傳遞依賴。
- JUnit Jupiter 的 `@Test` 定義測試方法。匯入 `org.junit.jupiter.api.Test` 與 `org.junit.jupiter.api.Assertions.*`。用 `assertEquals(expected, actual)` 檢查結果，`assertThrows(ExceptionType.class, () -> operation())` 檢查指定顆粒度的例外。若測試未發現錯誤，不能推論實作正確。
- 對具有上下界的輸入，依有效區間、兩個界線、區間外、無效組態分類測試；不要僅選正常值。測試必須能區別看似合理但錯誤的實作。
- JUnit 的每個測試保持獨立，資料應可重建、不依賴前一個測試的狀態。生產環境 I/O 較慢，第一層先選無外部依賴的單元測試，另以整合測試覆蓋實際接口。

例如，假設另一項需求的字串正規化方法必須拒絕空白名稱：

```java
@Test
void nameIsTrimmed() {
    assertEquals("worker", normalize(" worker "));
}

@Test
void blankNameRejected() {
    assertThrows(IllegalArgumentException.class, () -> normalize(" "));
}
```

這兩個測試各自只檢查外部契約；就算內部改用不同字串處理方式也不必改測試。只做第一個測試，很可能漏掉根本沒有輸入驗證的實作。

## 實作任務

現有 `clamp(value,min,max)` 有缺陷。請在父目錄（`course/04-spring`）的 `src/test/java/learn/Lab18Test.java` 中**自行寫測試**，再修正方法。不准先改實作讓原本就綠的測試更綠。

契約：合法區間為 min ≤ max；回傳值須位於閉區間 [min,max]，若輸入已在其中即維持原值；否則回到最接近的界線。無效區間應拋 IllegalArgumentException。

驗收：

| 輸入 (value,min,max) | 預期 |
|---|---|
| (7,0,10) | 7 |
| (-3,0,10) | 0 |
| (20,0,10) | 10 |
| (0,0,10) | 0 |
| (10,0,10) | 10 |
| (12,5,5) | 5 |
| (0,10,0) | IllegalArgumentException |

至少 7 項情境，正常與例外分開；保留原始缺陷的紅燈與修正後的綠燈紀錄。從本 Lab 目錄：

```bash
cd ..
mvn -Dtest=Lab18Test test
```

首次會下載依賴。若 Maven 無法啟動，先解決環境，請勿把「沒執行」當成「測試通過」。

## 掌握程度檢查

1. 若用 `return value;` 實作，哪些上表案例仍會通過？這證明了什麼？
2. 若把 `assertThrows(Exception.class, ...)` 改成 `assertThrows(IllegalArgumentException.class, ...)`，診斷能力如何改變？
3. 若 `mvn -Dtest=Lab18Test test` 在 test-compile 階段失敗，這是不是功能測試失敗？應先檢查什麼？

官方參考：[Maven Build Lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)、[JUnit 5 User Guide](https://docs.junit.org/5.12.2/user-guide/) 的 Assertions 與 Maven 章節。
