# Lab 14｜參考解答

驗證環境：OpenJDK 21.0.13.1；以 Java 17 source/target 編譯，並執行 Test.java 驗收。狀態：PASS（2026-12-30，JavaCompiler -source 17 -target 17 執行，OpenJDK 21 runtime；沒有獨立 JDK 17 的 --release 17 驗證）。

## 參考解答

```java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
public class Main {
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface Audit{}
    interface Api {
        @Audit String save();
        @Audit String fail();
        String read();
        @Audit String rename(String name);
    }
    static Api wrap(Api target,List<String> log){
        return (Api)Proxy.newProxyInstance(Api.class.getClassLoader(),new Class<?>[]{Api.class},(proxy,method,args)->{
            boolean tracked=method.isAnnotationPresent(Audit.class);
            String name=method.getName();
            if(tracked)log.add("START:"+name);
            try {
                Object result=method.invoke(target,args);
                if(tracked)log.add("OK:"+name);
                return result;
            }catch(InvocationTargetException e){
                if(tracked)log.add("FAIL:"+name);
                throw e.getCause();
            }
        });
    }
}
```

將以上存為 Main.java，再依 Lab README 驗收。

## 設計理由、替代方案與常見錯誤

單一 handler 讀取 marker 並轉交原始 Method 與 args，可讓新增業務方法自動依 annotation 規則處理。InvocationTargetException 的 cause 保留原 Java 例外。手寫 decorator 可避免 runtime reflection，少量方法較簡單；大量介面需維護多份 wrapper，使用代理能集中橫切關注點。生產環境應界定外部副作用失敗（如 log 本身拋錯）、多執行緒、Object method 語意與 class loader 存取限制。常見錯誤是 proxy 遞迴／吞掉 exception／使用 CLASS retention。

## 掌握程度檢查答案

1. CLASS runtime 無法依此讀取；Method 代表介面的宣告，不會自動檢查實作方法上的 annotation。
2. 代理呼叫自己，重新進入 handler，通常終成無限遞迴及 StackOverflowError。
3. 不會；反射例外是包裝，若 handler 不解包且介面未宣告該 checked exception，Proxy 可再包成 UndeclaredThrowableException。
