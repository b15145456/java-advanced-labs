# Lab 14｜Annotation、Reflection 與 Dynamic Proxy

**學習目標：** 以 runtime metadata 控制介面代理的附加行為，保持原結果與例外語意。

**先備知識：** Interface、composition（[Lab 08](../../01-java-core/08-lab/README.md)）及例外（[Lab 06](../../01-java-core/06-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. 將 @Audit 的 retention 改成 CLASS 或 annotation 只搬到實作方法，介面的 Method 還能讀出標記嗎？
2. 代理中誤以 method.invoke(proxy,args) 轉送，會發生什麼？
3. 目標方法拋 IllegalStateException，若不解包 InvocationTargetException，呼叫者是否仍看到原例外？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/03-jvm-internals/14-lab.md](../../solutions/03-jvm-internals/14-lab.md)，不要先看。

## 學習教材

以下程式片段的 import 放檔案頂部、介面及類別宣告放 class 內（或獨立型別檔），執行語句放 main；若直接執行反射呼叫，可先讓 main 宣告 throws Exception。本關 runtime reflection 不會讀到只保存至 CLASS 的 annotation。

Annotation 是 metadata，不會自然產生行為；由編譯器、工具或執行期程式解讀。RetentionPolicy.RUNTIME 可由 Reflection 取得；預設 CLASS 保留在 class file 但不保證 runtime 可查，SOURCE 則編譯後不保留。Target 指定允許附掛的位置。

Reflection 可在執行期檢視方法、判斷 annotation（Method.isAnnotationPresent(Type.class)）及 invoke(target,args)。invoke 以反射呼叫目標方法；若目標拋例外，由 InvocationTargetException 包裝，getCause() 取得原始原因。正常回傳值以 Object 表示、void 為 null。若不解包，呼叫者可能見到非原始例外；JDK Proxy 介面不存在的 checked exception 還可能被 UndeclaredThrowableException 包裝。

```java
import java.lang.annotation.*;
import java.lang.reflect.*;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Experimental {}
class Report {
    @Experimental public int rows(){ return 4; }
}
// 方法資訊與執行結果
Method m=Report.class.getMethod("rows");
System.out.println(m.isAnnotationPresent(Experimental.class)); // true
System.out.println(m.invoke(new Report())); // 4
```

JDK 動態代理在 runtime 建立指定介面的實例。Proxy.newProxyInstance(loader, interfaces, handler) 以 class loader 及介面清單定義代理，handler 接收代理本身、介面 Method 以及參數陣列（無參數可為 null）。結果必須符合原介面型別；要呼叫實際物件請傳 target 而非 proxy，否則會再次進入 handler 造成遞迴。簡單例子，不需要 target：

```java
interface Greeting { String hello(String name); }
Greeting g=(Greeting)Proxy.newProxyInstance(
    Greeting.class.getClassLoader(),new Class<?>[]{Greeting.class},
    (proxy,method,args)->"Hi "+args[0]);
System.out.println(g.hello("Alex")); // Hi Alex
```

此 Lab 將 annotation 放在介面；Method 反映介面而非一定反映實作類別。自呼叫 `this.method()` 不經外部 proxy，附加行為不會自動攔截。JDK Proxy 需有介面；可替代成手寫 decorator（型別清楚但每個方法需維護），或 class-based proxy（更多限制如 final 類別／方法）。Object 的 equals/hashCode/toString 亦會送入 handler，真實系統要額外規劃其語意與 thread-safe log；本 Lab 僅驗收介面業務方法及單執行緒。

## 實作任務

自行建立 Main 類別，定義 method annotation `@Audit`（runtime 可讀取），介面 `Api` 含 `@Audit String save()`、`@Audit String fail()`、`String read()` 及 `@Audit String rename(String name)`。實作 `static Api wrap(Api target,List<String> log)`，回傳動態代理。標記方法：呼叫前記錄 START:方法名；成功記 OK:方法名並回原值；失敗記 FAIL:方法名並拋出原例外。未標記方法保留原值或例外、不記錄。不得硬編碼業務方法名或重寫其實作；以 annotation 判斷，原始參數須轉交。單一執行緒、輸入皆非 null。

預期 save、fail、read、rename("R2") 依序呼叫時，原回傳值 S、拋原 IllegalStateException、R、renamed:R2，log 正確依序含 START/OK、START/FAIL、START/OK（不含 read）。

本關不提供骨架，請依介面需求自行建立 Main.java。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
# 自行建立 Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [Proxy Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/Proxy.html)
- [Method Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/Method.html)
- [Retention Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/annotation/Retention.html)
- [InvocationTargetException Java 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/InvocationTargetException.html)
