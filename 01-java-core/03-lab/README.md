# Lab 03｜Generics、Wildcard 與 PECS

**學習目標：** 設計泛型 API 讓不同實際型別的容器能安全傳遞資料。

**先備：** 已會 Java 泛型集合宣告及基本迴圈。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. List<Integer> 能否直接指派給 List<Number>？為何？
2. List<? extends Number> 可否安全呼叫 add(3.5)？
3. List<? super Integer> 裡取出的元素可否直接指派給 Integer？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/03-lab.md`。

## 學習教材

泛型在編譯期限制型別。List<Integer> 不是 List<Number> 的子型別（不然後者可寫入 Double）。方法的 <T> 宣告一個型別變數，編譯器依呼叫參數推斷 T。? extends T 表示元素是未知 T 的子型別，可安全讀成 T，但不能加入任意非 null T；? super T 表示元素是 T 的某超型別，能安全寫入 T，讀出一般僅保證 Object。PECS = Producer Extends, Consumer Super。List.add 將元素追加；迴圈可逐一處理。因型別擦除，執行期通常無法用 instanceof List<String> 判斷實際泛型參數，不要透過 raw List 或 unchecked cast 逃過編譯器。若函式同時讀寫同一容器的具體型別，直接 T 可能更合適。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
static double sum(List<? extends Number> items) {
    double result=0;
    for(Number n:items)result+=n.doubleValue();
    return result;
}
static void addDefault(List<? super Integer> destinations){
    destinations.add(42);
}
// sum(List.of(1,2)); addDefault(new ArrayList<Number>());
```

### 官方參考

- https://dev.java/learn/generics/

## 實作任務

自行完成 generic transfer：將來源 List 的元素依原順序附加至目的 List 並回傳移動的元素數，來源不改。自行設計方法簽名，方法名稱 transfer；starter 只有呼叫範例，因此在完成簽名前不能編譯；來源與目的不得為同一 List，題目不要求處理別名。

**行為與驗收：** List<Integer>[1,2] 到 List<Number>[3.5] 結果 [3.5,1,2]、回傳 2；List<String> 到 List<Object> 成功；空輸入回傳 0。禁止 raw types 和強制型別轉型。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
