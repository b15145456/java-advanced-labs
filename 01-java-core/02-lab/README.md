# Lab 02｜資料結構選擇、排序與 Comparator

**學習目標：** 為含多個欄位的紀錄定義完整排序規則並保留原始資料。

**先備：** [Lab 01](../01-lab/README.md) 的相等概念；已會 List 與 record 基本語法。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 把 reversed 放在整段 thenComparing 後面，次要欄位會如何排序？
2. 若兩筆資料的 Comparator 結果是 0，TreeSet 與 List.sort 的資料數有什麼差異？
3. 若只需找 highest severity，是否需要排序整份列表？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/02-lab.md`。

## 學習教材

ArrayList 提供索引查詢，線性搜尋通常 O(n)；Map 適合 key 查詢，HashMap 不保證迭代順序，TreeMap 適合排序 key，LinkedHashMap 保留插入順序。排序不是查找本身。List.sort 會修改原 List，若需要保留輸入則先 new ArrayList<>(input)。Comparator 回傳負/零/正表示順序；comparingInt、comparingLong、comparing 依欄位型別建立比較器，thenComparing 只在前一條規則相同時套用。reversed() 反轉它當下作用的整段 Comparator。避免以減法比較數值，極值可能溢位。String 自然排序依字典式 UTF-16 順序（本題 ASCII ID）；若需要 locale 排序要另定。TreeSet 以 compare=0 判斷同一排序元素，可能刪掉業務上不同或重複紀錄；List 能保留。排序通常 O(n log n)，若只需取得最大值可以線性掃描。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.* / java.util.function.* / java.util.stream.* / java.nio.file.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
var words=new ArrayList<>(List.of("zz","a","ab","y"));
words.sort(Comparator.comparingInt(String::length)
    .thenComparing(Comparator.naturalOrder()));
System.out.println(words); // [a,y,ab,zz]
```

### 官方參考

- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html

## 實作任務

定義 Alarm(id,severity,time) record。輸入 List，回傳新 List，severity 大到小、time 小到大、id 字典序。原 List 不可修改，不使用 TreeSet 丟掉資料。

**行為與驗收：** 輸入 (A,2,100),(B,3,120),(C,3,90),(D,3,90)，結果 ID C,D,B,A；空集合空；重複完全相同 alarm 仍保留兩筆；severity 為 Integer.MAX_VALUE 與 Integer.MIN_VALUE 時，大值仍排前。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
