# 20｜診斷 Spring AOP 的攔截邊界

60–75 分鐘 ｜先備：[19](../19-lab/README.md)、[14 Proxy](../../03-jvm-internals/14-lab/README.md)。

## 學習目標

能用可觀察的呼叫次數判斷 Spring proxy 是否執行 advice，以及解釋 self-invocation 的限制。

## 學習教材

前一個 Lab 建立容器 bean；Java Proxy Lab 說明如何經代理包裝呼叫。Spring AOP 是此概念的應用：橫切事項如指標、log、交易等可以在業務方法執行前後處理，由容器回傳 proxy。呼叫方透過代理進入 target 時，符合 pointcut 的 method invocation 才執行相應 advice。

`@EnableAspectJAutoProxy` 啟用代理建立，`@Aspect` 類別應註冊為 bean。pointcut 描述想攔截的 join point；`@annotation(完整限定annotation類名)` 匹配具有指定 annotation 的方法。自訂 annotation 需在 runtime 保留（本 Lab 已提供）。`execution(public * *(..))` 限定 public 方法。支援用 `&&` 合併 pointcut。

- `@Before` 在 target 進入前執行，不需控制原方法如何執行。
- `@Around` 可決定是否與何時呼叫 `ProceedingJoinPoint.proceed()`。若想透明地加紀錄，要保留 return 與 Throwable，通常不應吞掉例外，也不應無意重複呼叫 proceed。
- Spring AOP 是 method-execution proxy；當 target 自己調用 `this.someMethod()`，該呼叫不再經代理；即使 someMethod 有對應 annotation，advice 仍可能不執行。
- 基於 class 的代理依賴 subclass 能覆寫 method，所以 final class、final / private method 有限制；介面代理只能代理介面方法。這關固定使用 class proxy（proxyTargetClass=true）。

獨立範例是計算時間、非本題的次數紀錄：

```java
@Aspect
class DurationAspect {
    @Around("execution(public * example.Calculator.compute(..))")
    public Object measure(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            System.out.println(System.nanoTime() - start);
        }
    }
}
```

這個程式在正常及異常都會記錄耗時；若不回傳原值，會破壞被代理方法的 contract。若在 Calculator 內部呼叫 this.compute(...)，是否會記錄不是由 annotation 本身決定，而由呼叫路徑決定。

工程取捨：AOP 可減少重複邏輯，卻會增加「不在原始碼呼叫路徑中」的隱性行為；應保持 pointcut 明確並使用測試確認。Production 計數器可能被多執行緒同時更新（見 Lab 09–13），本 Lab 以單執行緒觀察，不要求併發保障。

## 實作任務

只在共用專案 `src/test/java/learn/Lab20Test.java` 的 Trace 補上行為。不改 Worker 或 Config；`Tracked.java` 已提供 runtime annotation，不應改動。

指定外部行為：

| 呼叫（透過 context 取到的 Worker） | 結果 | Trace 累積計數變化 |
|---|---|---|
| direct() | "done" | +1 |
| outer()（內部呼叫 this.direct()） | "done" | +0 |
| plain() | "plain" | +0 |
| fail() | 拋出 IllegalStateException("boom") | +1 |

只記錄具有 Tracked annotation 的 public 方法實際**經代理進入**的事件。不得改寫原方法輸出，也不得吞例外。從 Lab 目錄執行 `cd ..` 及 `mvn -Dtest=Lab20Test test`。記錄各呼叫後的計數並畫出 direct 和 outer 的實際呼叫路徑。

## 掌握程度檢查

1. 若外部先呼叫 outer()，其中 this.direct() 有 Tracked，標記方法是不是一定執行 advice？為什麼？
2. 若 Around advice 先加計數但忘記呼叫 proceed(), direct() 的原業務程式還會執行嗎？
3. 如果 class proxy 要攔截的方法被宣告 final，能正常攔截嗎？若需要讓內部呼叫觸發 advice，設計時有哪些不依賴 this 的選擇？

官方參考：[Spring Proxying Mechanisms](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)、[Declaring Advice](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/advice.html)。
