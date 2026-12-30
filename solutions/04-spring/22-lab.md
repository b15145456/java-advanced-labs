# 22｜參考解答

在 `Lab22Test.java` 的 Service 內替換 savePair 方法：

```java
@Transactional
public void savePair(boolean fail) {
    jdbc.update("insert into logs(id) values (?)", 1);
    if (fail) throw new IllegalStateException("simulated failure");
    jdbc.update("insert into logs(id) values (?)", 2);
}
```

保留 Config 與三個測試。預期 `mvn -Dtest=Lab22Test test` 3 項測試通過；成功資料為 [1,2,9]、模擬失敗 [9]、主鍵衝突 [2,9]。暫時移除 @Transactional 的反證實驗中，失敗測試預期出現 id=1 殘留，還原 annotation 後再次測試。

## 設計理由、替代方案與常見錯誤

將整個業務動作而非單條 SQL 放進 transaction boundary，兩次更新使用同一 DataSource 及 transaction manager；RuntimeException 或 JDBC constraint error（Spring 轉譯為 unchecked DataIntegrityViolationException 子類別）傳出時，由交易基礎設施負責 rollback，不刪除原有資料。若有執行期決定交易範圍的需求，可用 TransactionTemplate 的 callback 明確界定交易；相比 declarative annotation 更可控制，但引入額外程式碼與 Spring API 耦合。常見錯誤：在 new Service 上標 annotation、透過 this 呼叫而沒有經過代理、過早 catch 例外、以手動 delete 取代 rollback，或讓測試本身的 transaction 把錯誤遮住。

## 掌握程度答案

1. 例外沒有傳出 proxy，可能被當成正常完成；如果沒有 rollback-only 標記，交易可能提交。若資料庫或底層交易已被標記 rollback-only，則仍可能回滾，不能直接推定。
2. 不一定，預設規則 checked exception（IOException）不回滾，可指定 rollbackFor = IOException.class 或透過合適的 transaction 規則處理。
3. 不必然。本地 DataSourceTransactionManager 管理特定 DataSource 連線；另一資源須另外設計交易或分散式一致性方案。

## 驗證紀錄

已核對 Spring 交易 annotation/rollback 官方文件。目標 Java 17、Spring Boot 3.5.16、Maven 3.9+。此次無 Maven、Spring JDBC/H2 JAR，實際資料庫與 rollback 反證試驗 **未驗證**；上述為應觀察到的結果。
