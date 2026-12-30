# Lab 04｜Lambda、Functional Interface 與 Stream

**學習目標：** 利用純函式式 Stream pipeline 篩選、轉換並輸出符合契約的結果。

**先備：** [Lab 01](../01-lab/README.md) 的相等語意；[Lab 03](../03-lab/README.md) 可讀懂泛型簽名。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 若終端操作未呼叫，filter 會處理哪些元素？
2. 若 map 產生相同值，distinct 放 map 前或後是否等價？
3. toList() 結果可否 add？需要可修改的結果怎麼辦？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/04-lab.md`。

## 學習教材

Functional interface 可由 lambda 或 method reference 表達單一抽象方法。Predicate<T> 判斷是否保留，Function<T,R> 產生新值，Consumer 接收值。Stream 由來源、中間操作、終端操作組成。filter 選資料，map 改變資料型別，distinct 依據 equals 判斷重複（[Lab 01](../01-lab/README.md)），sorted() 使用元素自然排序（例如 String），toList() 終端產生不可修改 List。中間操作惰性；終端才驅動需要的資料，甚至可能因最佳化省略操作；不能依賴 side effect。Stream 不可重用，不應在處理過程修改來源，若資料量大 sorted / distinct 可能需額外緩衝；不必要的排序應省略，parallel 不必然更快。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
var values=List.of(2,7,4,3);
Predicate<Integer> even=n->n%2==0;
var query=values.stream().filter(even).map(n->n*n);
System.out.println(query.toList()); // [4,16]
// 再次消費 query 不合法
```

### 官方參考

- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html

## 實作任務

輸入 List<Reading>(equipmentId,temperature,status)，只選 status=RUN 且 temperature>=80 的資料，取得 equipmentId 且去重、字典序排列。實作 select，不修改輸入、不使用 for。

**行為與驗收：** [(E2,80,RUN),(E1,90,RUN),(E2,95,RUN),(E3,99,DOWN),(E4,79,RUN)] → [E1,E2]；空集合 → []；只有一筆 RUN、溫度恰為 80 時保留；全不符合則空。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
