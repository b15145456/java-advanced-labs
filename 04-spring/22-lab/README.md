# 22｜界定 Spring 交易的原子性範圍

60–90 分鐘 ｜先備：[19](../19-lab/README.md)、[20](../20-lab/README.md)、SQL/DB transaction（既有能力）。

## 學習目標

能以資料庫實際狀態驗證兩次 JDBC 寫入是否屬於同一交易，並判斷例外與 proxy 對 rollback 的影響。

## 學習教材

你熟悉微服務中的 DB 交易 ACID，這裡專注 Spring 如何銜接 JDBC。JdbcTemplate 包裝連線取得及 SQL 操作；PlatformTransactionManager 決定 Begin/Commit/Rollback。實驗中用 DataSourceTransactionManager 綁定同一 DataSource 的 Connection 至當前執行緒，使透過這個 DataSource 的 JdbcTemplate 操作參與同一交易。

`org.springframework.transaction.annotation.Transactional` 是容器交易 metadata。預設 propagation REQUIRED：已有交易則加入，否則開新交易。要啟用交易支援（本 Lab Config 有 @EnableTransactionManagement）並由容器 proxy 調用被管理的 service；直接 new 或 self-invocation 不會自動產生新交易邊界。參見 Lab 20 的代理呼叫路徑，不重複講解。

在預設 rollback rules 中，RuntimeException / Error 傳出交易邊界會 rollback；checked exception 通常不觸發，若契約要求可依類型用 rollbackFor 配置。若捕捉例外後正常返回，攔截器可能將它視為成功（除非交易已被底層標成 rollback-only 等），因此「程式有 catch」與「資料有 rollback」是兩回事。

另一個情境：初始庫存為 10，某作業要更新庫存後依業務條件決定是否撤銷。

```java
// 示意：InventoryService 是容器 bean，jdbc 由同一 DataSource 管理。
@Transactional
public void reserve(String sku, int amount) {
    int changed = jdbc.update(
        "update stock set qty=qty-? where sku=? and qty>=?",
        amount, sku, amount);
    if (changed != 1) {
        throw new IllegalStateException("Insufficient stock");
    }
}
```

預設執行成功就 commit；條件不符合，RuntimeException 傳出時回滾。參數 placeholder 可以避免手動字串拼接。測試需要在交易結束後另行查詢資料，若測試也宣告 @Transactional 且最後自動 rollback，可能遮蔽 service 邊界失誤。交易須短且避免無關網路 I/O，因為會佔用 connection / lock；同一 DB 的本地交易不能直接保證外部 API 或另一個資料庫的副作用一起回滾。

## 實作任務

在共用專案 `src/test/java/learn/Lab22Test.java`，只完成既有 Service 的 savePair(boolean fail)。表 logs 已由測試建立，id 是 primary key。需求：

- 成功（fail=false）後新增 id=1 與 id=2 各一筆。
- fail=true 表示第一筆成功寫入後發生模擬業務失敗，必須拋 IllegalStateException；呼叫結束後原本資料集不變（不可留下第一筆）。
- 測試預先插入無關 id=9 的既有資料，在事務失敗時也不能被刪除；若 id=2 已存在使第二次插入衝突，第一筆不得留下，既有 id=2、9 保持。
- 不可先檢查 fail 直接丟例外來跳過第一步；寫入失敗不得以補償性的 delete 偽造完整 rollback。使用現有容器及 JDBC 元件，不改測試。

驗收：`cd ..`、`mvn -Dtest=Lab22Test test`。三項測試應通過；記錄一項反證實驗：暫時停用你使用的交易邊界，觀察測試中第一筆是否殘留，之後恢復原程式。

此題使用 H2 in-memory DB，實際輸入與 transaction manager 足以觀察基本原子性，但不代表 PostgreSQL 等資料庫在隔離級別、鎖競爭等行為皆相同。

## 掌握程度檢查

1. 交易方法捕捉 RuntimeException 並正常返回，為什麼可能留下部分寫入？
2. 若 fail=true 改成拋 IOException，保持預設 @Transactional 設定，是否一定回滾？
3. 若兩個寫入分別使用不同 DataSource，該 DataSourceTransactionManager 是否必然控制兩者？

官方參考：[Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)、[Rollback Rules](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html)。
