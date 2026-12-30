# Lab 03｜Generics、Wildcard 與 PECS：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    static <T> int transfer(List<? extends T> src,List<? super T> dst){
        for(T item:src)dst.add(item);
        return src.size();
    }
    public static void main(String[] args){
        var numbers=new ArrayList<Number>();numbers.add(3.5);
        if(transfer(List.of(1,2),numbers)!=2||!numbers.equals(List.of(3.5,1,2)))throw new AssertionError(numbers);
        var objects=new ArrayList<Object>();if(transfer(List.of("x"),objects)!=1||!objects.equals(List.of("x"))||transfer(List.<String>of(),objects)!=0)throw new AssertionError();
        var src=new ArrayList<>(List.of(4));var dst=new ArrayList<Number>();transfer(src,dst);if(!src.equals(List.of(4)))throw new AssertionError("source changed");
        System.out.println("PASS");
    }
}
```

## 設計理由

來源只讀、目的只寫，編譯期約束可自然表達需求。

## 替代方案與取捨

可用 dst.addAll(src) 避免手寫迴圈；契約仍需 wildcard，且同一或共享 backing collection 不在題目支援範圍。

## 常見錯誤

把兩個參數宣告為 List<T> 限制太嚴、unchecked cast、誤把來源清空。

## 掌握程度檢查答案

1. 不能；Java 泛型 invariant。若允許，可能寫入非 Integer。
2. 不能；實際可能是 List<Integer>。
3. 不能；可能原本包含 Object 或其他 Number。
