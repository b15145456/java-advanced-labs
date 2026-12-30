# Lab 07｜Immutable Object、Record 與 Defensive Copy

**學習目標：** 建立具備 snapshot 語意的不可變物件，隔離呼叫者的後續修改。

**先備：** [Lab 01](../01-lab/README.md) 的 key 不變性；已會 Map 基本操作。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 不可修改 view 和 snapshot 在原集合變更後有何不同？
2. Map.copyOf 若 value 是 List，能防止外部改 List 內容嗎？
3. 若業務要求保留插入順序，Map.copyOf 能保證嗎？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/07-lab.md`。

## 學習教材

final 參考變數不能改指向，但物件內容不一定不變。Record 的 components 也是 final 參考，若包住可變集合仍不是深度 immutable。Collections.unmodifiableList / unmodifiableMap 提供不可修改的 view，原集合改動仍會反映。List.copyOf / Map.copyOf 提供淺層且不可修改的快照，拒絕 null 元素（Map 也拒絕 null key/value）；Map.copyOf 不保證迭代順序。若元素本身可變，仍可能需要深拷貝；本題 String 和 Integer 不可變。不可變物件應避免把可變內部狀態直接交給外部，適合共用設定、跨執行緒傳遞（並不等於所有發布或複合操作自動安全）。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
var source=new ArrayList<>(List.of("Amy"));
var view=Collections.unmodifiableList(source);
var snapshot=List.copyOf(source);
source.add("Bob");
System.out.println(view);     // [Amy, Bob]
System.out.println(snapshot); // [Amy]
```

### 官方參考

- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Map.html

## 實作任務

建立 Configuration class（不是 record），保存 Map<String,Integer> limits。建立後不受原 Map 修改影響，getter 回傳的 Map 也不允許修改；null key/value 不合法。

**行為與驗收：** source.put("max",10) 後建 Config，source 改 20，config 仍 10；getter.put 拋 UnsupportedOperationException；空 map 合法；含 null key 或 null value 必須拒絕（NullPointerException）。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
