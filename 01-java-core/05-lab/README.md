# Lab 05｜Stream Collectors 與多層統計

**學習目標：** 將事件依業務欄位聚合並正確處理統計排名的平手與空集合。

**先備：** [Lab 02](../02-lab/README.md) 排序、[Lab 04](../04-lab/README.md) Stream、[Lab 06](../06-lab/README.md) Optional（建議先讀 06）。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 用 toMap 但 key 重複且未提供 merge function 時會怎樣？
2. 如果結果的 map 為空，max() 應回何值？
3. 若比較器只比較筆數，兩個機台平手會有哪些不確定性？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/05-lab.md`。

## 學習教材

在 [Lab 04](../04-lab/README.md) 已建立 pipeline；本關關注終端聚合。Collectors.groupingBy(classifier, downstream) 先分類，再讓下游統計，例如 counting 回 Long；summingInt 加總數字。沒有明確 merge 時，toMap 對重複 key 會失敗。Map.entrySet() 取得 key/value 供排序；Map.Entry.comparingByValue 與 comparingByKey 是依值與 key 比較的工具；[Lab 02](../02-lab/README.md) 說明 reversed/thenComparing 的作用域。Stream.min/max 找到比較器定義下的最小/最大值，若沒有結果回 Optional.empty（[Lab 06](../06-lab/README.md)）。map 的迭代順序不可假設。若只需第一名直接比較比排序整個集合更省；counting 的中間 map 記憶體取決於分類數。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
record Purchase(String category,int cost){}
var data=List.of(new Purchase("food",5),new Purchase("book",9),new Purchase("food",7));
var totals=data.stream().collect(Collectors.groupingBy(Purchase::category,Collectors.summingInt(Purchase::cost)));
System.out.println(totals.get("food")); // 12
System.out.println(totals.values().stream().max(Integer::compareTo)); // Optional[12]
```

### 官方參考

- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html

## 實作任務

給機台 Event(equipment,status)，只統計 ERROR 分組筆數，回 Map<String,Long>。新增 mostErrors 從 map 中找最大值，平手取 ID 字典序最小；無錯誤回 Optional.empty。

**行為與驗收：** (A,ERROR),(A,OK),(B,ERROR),(B,ERROR),(C,OK) → {A=1,B=2}，最多 B；{Z=2,A=2} → A；空 map → empty；全部為 OK 時 counts 為空。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
