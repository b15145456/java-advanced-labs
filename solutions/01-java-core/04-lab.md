# Lab 04｜Lambda、Functional Interface 與 Stream：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    record Reading(String equipmentId,int temperature,String status){}
    static List<String> select(List<Reading> input){
        return input.stream().filter(r->"RUN".equals(r.status())&&r.temperature()>=80)
            .map(Reading::equipmentId).distinct().sorted().toList();
    }
    public static void main(String[] args){
        var in=List.of(new Reading("E2",80,"RUN"),new Reading("E1",90,"RUN"),new Reading("E2",95,"RUN"),new Reading("E3",99,"DOWN"),new Reading("E4",79,"RUN"));
        if(!select(in).equals(List.of("E1","E2"))||!select(List.of()).isEmpty())throw new AssertionError();
        if(!select(List.of(new Reading("T",80,"RUN"))).equals(List.of("T"))||!select(List.of(new Reading("T",79,"RUN"))).isEmpty())throw new AssertionError();
        System.out.println("PASS");
    }
}
```

## 設計理由

先過濾下降後續資料量，再用 ID 做值相等，因此同機台不同 reading 仍合併。

## 替代方案與取捨

迴圈搭配 TreeSet 也可完成，但本關練習 Stream；若結果必須可變，可 new ArrayList<>(result)。

## 常見錯誤

在 map 裡寫共享 List、先 distinct Reading 而非 ID、溫度邊界用 >。

## 掌握程度檢查答案

1. 不會由中間操作自行驅動。
2. 不等價；不同來源可能 map 成相同值。
3. 不可；建立 ArrayList 副本或使用明確可變收集器。
