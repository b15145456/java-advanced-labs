# 19｜參考解答

只需替換 `Lab19Test.java` 裡的 Config 類別：

```java
@Configuration
static class Config {
    @Bean Repo repo(){return new Repo();}
    @Bean Service service(Repo repo){return new Service(repo);}
    @Bean @Scope("prototype") Token token(){return new Token();}
}
```

其他原始測試碼均保留，不需修改。預期 `mvn -Dtest=Lab19Test test` 兩項測試通過。

## 設計理由、替代方案與常見錯誤

透過方法參數解析容器所管理的 Repo，不在 service 建構子內決定實作。用 constructor injection 讓物件建立時即擁有必須依賴，可保留 final 欄位，測試亦容易注入替代實作。另一種方式使用 `@Component`、component scanning 與建構子注入；它適合大量採用 annotation 的應用程式，但對本 Lab 來說 Java configuration 更清楚、容易掌控掃描範圍。常見錯誤為 `new Service(new Repo())` 建立容器外 Repo，誤以為 singleton 跨容器共用，或直接改 Bean 類別的 equals 讓測試看似通過（assertSame 不比 equals）。

## 掌握程度答案

1. 否，直接 new 的物件不是該容器所管理的 bean，Spring 無法替任意 new 的 Java 物件實施 scope。
2. 否，singleton 建構時只注入一次；若要每次建立 prototype，需要例如 ObjectProvider.getObject()。
3. 缺乏可判定候選時會發生 NoUniqueBeanDefinitionException，通常外層還有 UnsatisfiedDependencyException；修正方式是依需求提供明確的 bean 選擇條件。

## 驗證紀錄

官方 Bean scopes 文件已核對。目標 Java 17、Spring Boot 3.5.16、Maven 3.9+。本次執行環境僅有 OpenJDK 21.0.13.1 runtime，未安裝 Maven，沒有本地 Spring/JUnit JAR。因此 Spring 容器及兩項測試 **未驗證**；以上為待在學習者電腦執行的預期結果。
