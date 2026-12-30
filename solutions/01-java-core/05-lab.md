# Lab 05｜Stream Collectors 與多層統計：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    record Event(String equipment,String status){}
    static Map<String,Long> counts(List<Event> events){
        return events.stream().filter(e->"ERROR".equals(e.status()))
            .collect(java.util.stream.Collectors.groupingBy(Event::equipment,java.util.stream.Collectors.counting()));
    }
    static Optional<String> mostErrors(Map<String,Long> counts){
        var order=Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey());
        return counts.entrySet().stream().min(order).map(Map.Entry::getKey);
    }
    public static void main(String[] args){
        var m=counts(List.of(new Event("A","ERROR"),new Event("A","OK"),new Event("B","ERROR"),new Event("B","ERROR"),new Event("C","OK")));
        if(!m.equals(Map.of("A",1L,"B",2L))||!mostErrors(m).equals(Optional.of("B"))||!mostErrors(Map.of("Z",2L,"A",2L)).equals(Optional.of("A"))||mostErrors(Map.of()).isPresent())throw new AssertionError(m);
        if(!counts(List.of(new Event("A","OK"))).isEmpty())throw new AssertionError();
        System.out.println("PASS");
    }
}
```

## 設計理由

計數分組與挑選優勝者分離；min 配合筆數降序、ID 升序。

## 替代方案與取捨

可以用 Map.merge 加上單次迴圈；若只要排名而非全部名次，min/max 避免排序。

## 常見錯誤

未過濾 OK、把 Long 比成 Integer、平手結果依賴 HashMap 迭代順序。

## 掌握程度檢查答案

1. 會拋 IllegalStateException（重複 key）。
2. Optional.empty。
3. 缺少明確次要排序，選出哪個與 encounter order 等因素相關；不符合確定契約。
