# Lab 07｜Immutable Object、Record 與 Defensive Copy：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    static final class Configuration {
        private final Map<String,Integer> limits;
        Configuration(Map<String,Integer> limits){this.limits=Map.copyOf(limits);}
        Map<String,Integer> limits(){return limits;}
    }
    public static void main(String[] args){
        var input=new HashMap<>(Map.of("max",10));var c=new Configuration(input);input.put("max",20);
        if(!c.limits().equals(Map.of("max",10)))throw new AssertionError();
        try{c.limits().put("x",1);throw new AssertionError("mutable");}catch(UnsupportedOperationException expected){}
        if(!new Configuration(Map.of()).limits().isEmpty())throw new AssertionError();
        var invalid=new HashMap<String,Integer>();invalid.put("x",null);try{new Configuration(invalid);throw new AssertionError("null value");}catch(NullPointerException expected){}
        invalid.clear();invalid.put(null,1);try{new Configuration(invalid);throw new AssertionError("null key");}catch(NullPointerException expected){}
        System.out.println("PASS");
    }
}
```

## 設計理由

copyOf 同時拒絕 null 與隔離原 Map 結構；元素為不可變型別。

## 替代方案與取捨

若需保留插入順序，可先複製到 LinkedHashMap 再包 unmodifiableMap，另外驗證 null。

## 常見錯誤

只宣告 final、直接包原 Map 的 view、把複製等同深拷貝。

## 掌握程度檢查答案

1. view 仍看到原變更；snapshot 不會。
2. 不能，value 引用可能仍指同一可變物件。
3. 不能；API 不保證順序。
