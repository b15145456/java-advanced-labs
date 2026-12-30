# Lab 01｜物件相等、HashMap 與 HashSet

**學習目標：** 依業務身分定義一致的相等語意，讓不同物件可作為同一個 Map key。

**先備：** 無需其他 Lab；已會 class、方法與集合基本操作。｜預估 45–60 分鐘

## 掌握程度檢查（可先做）

1. 若 a.equals(b)=true，但 hashCode 不同，HashMap 查詢可能發生什麼？
2. 若兩個不同 ID 具有相同 hashCode，HashSet 是否一定只剩一筆？
3. 把可變 displayName 納入相等，但需求身分不含 displayName，會發生什麼？

先預測、再說明原因。若能解釋並能完成下方驗收，可跳過此關；答案在課程根目錄 `solutions/01-java-core/01-lab.md`。

## 學習教材

業務物件的「相同」可能不是同一個 instance。對 reference，== 比較兩個參考是否指向同一物件；Object 預設 equals 也是身分比較，但類別可以自訂值相等。equals 必須具備自反、對稱、傳遞、一致，且對 null 回 false。覆寫 equals 時必須保持 hashCode 的合約：相等一定得到相同雜湊，碰撞不代表相等。HashMap/HashSet 先用雜湊縮小搜尋範圍，仍用相等判斷辨識 key。不可依賴 bucket 實作細節或固定順序。用 @Override 讓編譯器檢查簽名；instanceof 可同時做型別與 null 判斷；Objects.hash 可合成雜湊，Objects.requireNonNull 會拒絕 null。
失效情境：可變 key 的身分欄位修改後會破壞 Map 的查找前提；常數 hashCode 雖可能符合合約，但碰撞集中會降低效率。若所有欄位都是身分，record 能減少重複程式；若展示資料不屬於身分，普通 final class 較容易明確表達規則。

### 獨立範例

這是觀念實驗片段，請自行放入 main，根據需要 import java.util.*。有 static method 的片段放在 class 裡、main 外。先預測再執行。

```java
var first=new String("Aa");
var second=new String("BB");
System.out.println(first == new String("Aa")); // false
System.out.println(first.equals(new String("Aa"))); // true
System.out.println(first.hashCode()==second.hashCode()); // true
System.out.println(new HashSet<>(List.of(first,second)).size()); // 2
```

若要自訂普通類別的相等，可參考下列單一數值例子（宣告於 class 內、main 外；本題的業務身分由兩個字串組成，不同於此範例）。

```java
static final class Ticket {
    final int sequence;
    Ticket(int sequence) { this.sequence = sequence; }
    @Override public boolean equals(Object other) {
        if (!(other instanceof Ticket)) return false;
        Ticket t = (Ticket) other;
        return sequence == t.sequence;
    }
    @Override public int hashCode() { return Integer.hashCode(sequence); }
}
// new Ticket(9).equals(new Ticket(9)) 為 true
```

`instanceof` 可拒絕 null 或錯誤類別；Java 17 也支援 `other instanceof Ticket t` 的 pattern matching 寫法，t 在判斷成功的區域內可直接使用。多欄位雜湊可用 `Objects.hash(x, y)`。

### 官方參考

- https://dev.java/learn/api/collections-and-streams/collections-framework/intro/
- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html
- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Objects.html

## 實作任務

建立普通 class EquipmentKey，只有 site 與 equipmentId 代表身分，displayName 不參與相等。不能改用 record；三個欄位不可變；禁止 null。用 HashMap<EquipmentKey,String> 存取狀態。自行決定 equals/hashCode 的實作。

**行為與驗收：** new EquipmentKey("S1","M1","A") 和 ("S1","M1","B") 相等、hashCode 相同；("S2","M1","A") 或 ("S1","M2","A") 不相等；把前兩者放入 HashSet 後 size=1；Map 先以 A 為 key 放入 "RUN"，再用 B 取得 "RUN"；equals(null) 與不同型別皆為 false，且 a.equals(b) 與 b.equals(a) 一致。

所有未另行說明的業務資料欄位皆視為非 null；不要修改驗收期待值。至少加一筆你自己設計的邊界測試。以 `starter/Main.java` 為起點，內有行為驗收與必要骨架。

```sh
cd starter
javac --release 17 -encoding UTF-8 Main.java
java Main
```

預期 PASS；如果還沒實作，失敗或編譯失敗是正常的。

**掌握證據：** 行為驗收通過、獨立回答上方問題、說明一項替代方案，3–7 天後不看教材重做。
