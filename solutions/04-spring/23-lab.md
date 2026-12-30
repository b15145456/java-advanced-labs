# 23｜參考解答

只需在 `Lab23Test.java` 的 Item entity 宣告版本欄位，其他程式及測試維持原樣：

```java
@Entity(name="Item")
public static class Item {
    @Id Long id;
    String status;
    @Version Long version;

    protected Item(){}
    Item(long id,String status){this.id=id;this.status=status;}
}
```

執行 `mvn -Dtest=Lab23Test test`，預期先在 stale flush 發生 OptimisticLockException 並 rollback，RUN 仍在 DB；fresh transaction 取得 RUN 後可更新 READY，最後 assertion 成功。因 Hibernate 版本與映射設定可能改變 SQL 字串與初始版本值，不固定比較其數字，只觀察更新 SQL 是否有版本條件、DB 狀態與正確例外。

## 設計理由、替代方案與常見錯誤

@Id 在欄位上，直接宣告同一存取策略的 @Version Long；provider 自動初始化、更新、比對版本，業務程式不直接寫入技術用版本。可改採 pessimistic lock（例如在交易中以 PESSIMISTIC_WRITE 讀取資料）讓競爭 transaction 等待，但須縮短交易並考慮 lock timeout / deadlock；單純序列化本機執行緒不能涵蓋多 JVM 與外部 DB 客戶端。亦可用明確 SQL version 條件與 affected-rows 檢查，但需自行維護版本規則。常見錯誤：沒有 version、只以 status 比對、手動 version++、衝突發生後仍沿用舊交易重試、用無條件批次 SQL 繞過版本。

## 掌握程度答案

1. 第二個實體上的版本落後 DB；versioned update 的原版本條件不會配對當前列，provider 會把 affected rows 不符轉成 concurrency failure。
2. 不足。synchronized 只約束同一 JVM 內同一 monitor，且不必然保護跨 request 保存的舊值；DB 版本條件在共享資料端比較，可偵測其他參與同樣版本協議的節點更新。
3. 舊 transaction 可能已標 rollback-only，EntityManager 中也持有舊版本或過期資料。重新建立 transaction/context、重新讀取並判定業務是否仍允許才有意義；重試也需有限次數及可預期的併發策略，不能盲目覆蓋。

## 驗證紀錄

已核對 Jakarta Persistence 官方 Version 與 locking 規範。目標 Java 17、Spring Boot 3.5.16 管理 Hibernate/H2、Maven 3.9+。本次無 Maven 或本地 Hibernate、H2、JUnit 依賴，版本衝突測試及 SQL 輸出 **未驗證**。
