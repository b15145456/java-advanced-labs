# 19｜控制 Spring Bean 的依賴與生命週期

45–60 分鐘 ｜先備：[18](../18-lab/README.md)、Java 物件與建構子。

## 學習目標

能讓 Spring 容器組裝物件依賴，並根據物件生命週期選擇 singleton 或 prototype。

## 學習教材

在你熟悉的微服務裡，硬寫 `new Repository()` 雖可運作，卻讓 service 綁死組態，難以替換 mock、不同實作或共用連線資源。IoC 容器把物件建立與相依管理移出使用者類別；DI 是容器提供依賴的做法。

`AnnotationConfigApplicationContext` 可用 Java configuration 啟動純 Spring 容器，不需要 HTTP server。Config 類別以 `@Configuration` 註冊；`@Bean` 方法的回傳物件由容器管理，方法參數可以宣告需要的其他 Bean。容器在建構 service 前先解析需要的依賴，只要候選類型唯一即可。缺少或有多個無法區分的候選時，context 啟動會失敗；複雜情境可用 `@Qualifier` 或 `@Primary` 指定，這關不需要。

| Scope | 同一 context 兩次 getBean | 風險 |
|---|---|---|
| singleton（預設） | 相同物件 | 多執行緒共用 mutable state，需要額外同步或改成無狀態 |
| prototype（`@Scope("prototype")`） | 不同物件 | 容器不負責 prototype 完整銷毀階段，呼叫者要考慮資源清理 |

singleton 是每個容器每個 bean 定義的範圍，不是 JVM 全域只有一份。若取得 prototype 後注入 singleton 建構子，通常只在 singleton 建構時解析一次；不會每次使用時自動建立新物件。若真要按次取得可用 `ObjectProvider<T>`。

以下用一個「可調整時間的 scheduler」組態示範組裝不同責任的物件：

```java
record Timer(java.time.Clock clock) {}

@Configuration
class TimerConfig {
    @Bean
    java.time.Clock utc() { return java.time.Clock.systemUTC(); }

    @Bean
    Timer timer(java.time.Clock clock) { return new Timer(clock); }

    @Bean
    @Scope("prototype")
    StringBuilder requestBuffer() { return new StringBuilder(); }
}

try (var context = new AnnotationConfigApplicationContext(TimerConfig.class)) {
    var timer = context.getBean(Timer.class);
    System.out.println(timer.clock().instant());
    System.out.println(context.getBean(StringBuilder.class) == context.getBean(StringBuilder.class));
}
```

輸出最後一行預期為 false。Junit 的 assertSame 用參考相等檢查，比對物件 equals 的 assertEquals 無法證明是否同一實例。

## 實作任務

在共用專案 `src/test/java/learn/Lab19Test.java` 補完 Config；不得修改現有 Service/Repo 契約或測試。

- Service 應依賴由容器管理的 Repo。Service 本身不建立或查找 Repo。
- 同一個 context 重複取得 Service，必須回傳同一實例。
- 如果呼叫者直接從容器取得 Repo，必須與 Service 所使用者為同一實例。
- Token 是一次性狀態載體，呼叫者向容器每次取得都應是新實例。
- 啟動兩個獨立 context，取得的 Service 與 Repo 不應跨 context 共用。

從本 Lab 目錄執行 `cd ..`、`mvn -Dtest=Lab19Test test`。請額外記錄兩個 scope 的實際 identity 比較值，並確認兩個測試全綠。

## 掌握程度檢查

1. 同一類別用 `new Service(repo)` 建立兩個物件，Spring singleton 規則可以保證它們相等嗎？
2. 如果 singleton Service 的建構子拿到一個 prototype Token，連續呼叫 Service 兩次取得該欄位，是否會是新 Token？
3. 假設同一個 Config 裡註冊兩個 Repo bean，且 service 的參數無法依名稱或優先標記選擇，啟動時會發生什麼事？

官方參考：[Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)、[Java-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/java.html)。
