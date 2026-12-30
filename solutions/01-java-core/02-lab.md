# Lab 02｜資料結構選擇、排序與 Comparator：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    record Alarm(String id,int severity,long time){}
    static List<Alarm> sort(List<Alarm> alarms){
        var copy=new ArrayList<>(alarms);
        copy.sort(Comparator.comparingInt(Alarm::severity).reversed()
            .thenComparingLong(Alarm::time).thenComparing(Alarm::id));
        return copy;
    }
    public static void main(String[] args){
        var a=new ArrayList<>(List.of(new Alarm("A",2,100),new Alarm("B",3,120),new Alarm("D",3,90),new Alarm("C",3,90)));
        var ids=sort(a).stream().map(Alarm::id).toList();
        if(!ids.equals(List.of("C","D","B","A"))||!a.get(0).id().equals("A")||!sort(List.of()).isEmpty()||sort(List.of(a.get(0),a.get(0))).size()!=2)throw new AssertionError(ids);
        var extremes=List.of(new Alarm("LO",Integer.MIN_VALUE,1),new Alarm("HI",Integer.MAX_VALUE,1));
        if(!sort(extremes).get(0).id().equals("HI"))throw new AssertionError("extreme severity order");
        System.out.println("PASS");
    }
}
```

## 設計理由

每個規則只反轉 severity；複製 List 保證來源不變。

## 替代方案與取捨

亦可 stream.sorted 收集新列表；若需可修改結果要明確選擇收集方式。

## 常見錯誤

反轉整段 comparator、用減法導致溢位、用 TreeSet 導致去重。

## 掌握程度檢查答案

1. 所有已串接欄位的方向都會反轉。
2. TreeSet 通常只留一個；List 仍保留原本所有元素。
3. 不需，線性掃描或 max 即可。
