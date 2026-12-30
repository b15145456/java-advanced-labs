# Lab 06｜Optional、Exception 與資源關閉

**學習目標：** 設計區分正常缺值、無效資料與 I/O 故障的 API，並確保資源關閉。

**先備：** 熟悉基本 Java 方法、迴圈及檔案路徑。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 空檔與檔案不存在是否應回相同結果？
2. 在 try-with-resources 內提早 return，reader 還會被 close 嗎？
3. Optional.of(null) 的行為與 Optional.ofNullable(null) 有何差別？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/06-lab.md`。

## 學習教材

Optional 表示預期可能沒有結果；Optional.of(value) 需要非 null，ofNullable 可包住可能 null 的值，empty 表示無值，map 與 orElseGet 支援後續處理。空結果不是所有錯誤。IOException 是 checked exception，宣告 throws 可交給呼叫端決定重試或回報；IllegalArgumentException 是 unchecked，表示不符約定的資料。try-with-resources 離開區塊時會呼叫 AutoCloseable.close，包含 return 或例外；若主操作與 close 同時拋錯，close 例外可成為 suppressed。Files.newBufferedReader(path) 預設 UTF-8，readLine 回傳不含行尾的文字或 null（EOF）。String.trim 去除首尾至 U+0020 的字元；本題空白以 trim 後為空判斷。逐行讀取可避免把大檔載入 RAM。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
static Optional<Integer> lookup(Map<String,Integer> prices,String name){
    return Optional.ofNullable(prices.get(name));
}
try(var reader=Files.newBufferedReader(Path.of("sample.txt"))){
    System.out.println(reader.readLine()); // 一行或 EOF 時 null
}
```

### 官方參考

- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Optional.html
- https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html

## 實作任務

完成 readFirstStatus(Path)：讀取 UTF-8 文字，略過空白行、trim 後取第一行；全部空白回 Optional.empty。合法值只有 RUN、STOP，其他值拋 IllegalArgumentException；檔案不存在讓 IOException 傳出。必須正確關閉 reader。

**行為與驗收：** 空行+ RUN → Optional[RUN]；只有空白 → empty；BROKEN → IllegalArgumentException；不存在 → IOException；第一行非空白為 STOP，即使後續不合法仍回 STOP；第一行非法不得略過。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
