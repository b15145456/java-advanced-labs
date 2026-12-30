# 20｜參考解答

替換 `Lab20Test.java` 中 Trace 類別：

```java
@Aspect
public static class Trace {
    int count;

    @Before("execution(public * *(..)) && @annotation(learn.Tracked)")
    public void record() {
        count++;
    }
}
```

`mvn -Dtest=Lab20Test test` 預期一項行為測試通過，依序累積計數 1、1、1、2。

## 設計理由、替代方案與常見錯誤

只需在進入標記方法之前記錄一次，使用 Before 可少處理 return、Throwable。可改為 `@Around` 並令方法回傳 Object、參數為 ProceedingJoinPoint（需額外 import org.aspectj.lang.ProceedingJoinPoint）、宣告 throws Throwable、增加 count 後原樣 `return p.proceed();`，不捕捉或隱藏失敗，適合需要量測或管理完整呼叫邊界的需求。但本題不必承擔這些額外責任。

直接由 new 建 target 會避開 proxy；過濾條件太寬則 plain() 也被計數。計數欄位只供單執行緒檢查，production 可用 AtomicLong 或 metrics library 取代。實務的 proxy 呼叫問題優先重構為另一個具有明確職責的容器 bean，再由原 bean 注入並呼叫它；不建議讓業務邏輯耦合 AopContext。

## 掌握程度答案

1. 不一定。此案例 outer 進入代理，但呼叫 target 的 this.direct 不再經代理，advice 不執行。
2. 不執行；Around advice 有權控制是否續傳到 target，必須呼叫 proceed 才能依序執行後續 advice / target。
3. class proxy 不能覆寫 final method，因此不能以該機制攔截。可將需要 advice 的工作移到另一個 bean 並透過注入呼叫，或允許配置代理引用；後者耦合框架，通常優先重構。

## 驗證紀錄

已核對 Spring 官方 proxy/Self-invocation 與 advice 文件。目標 Java 17、Spring Boot 3.5.16、Maven 3.9+。此次執行環境未安裝 Maven，也無 Spring/AspectJ/JUnit JAR；測試與代理實際執行 **未驗證**。
