# 23｜重現並阻止 Lost Update

60–90 分鐘 ｜先備：[22](../22-lab/README.md)、熟悉 SQL update、transaction。

## 學習目標

能用兩個獨立 JPA persistence context 重現更新衝突，並以 optimistic locking 拒絕舊版本更新。

## 學習教材

前一關確保同一交易裡的多步驟原子性。此關改問：兩個交易都讀取同筆資料再寫入，兩個各自原子化的交易仍可能彼此覆寫。想像兩位工程師一起更改同一份排程；各自從舊設定推導新設定，第二次提交可能把第一次修改覆蓋。

Entity 是由 JPA 提供者映射到資料庫的 Java 物件，`@Entity` 與 `@Id` 宣告實體及主鍵。EntityManager 定義 persistence context；在管理狀態下修改 entity 欄位，提供者可在 flush 把變化同步到 DB。find 回傳的已管理 entity 可能來自該 context 的快取而不是重新讀資料庫。兩個 EntityManager 可持有同一 DB row 在不同時刻的物件狀態。此 Lab 選擇兩個明確 transaction，不靠 Thread.sleep 製造不確定競態。

Optimistic locking 由 provider 追蹤版本，偵測「從讀取到嘗試更新，DB 版本是否已被別人改變」。JPA 使用 `jakarta.persistence.Version` 標記一個 version field/property；數值版本可用 Long 等整數型別。此值由 provider 管理，不應自行加減、映射為業務計數器。如果 @Id 位於欄位，此 entity 通常採 field access，應一致把 Version 放在欄位上。更新時可能在 SQL flush 或 commit 才偵測，資料過期時拋出 OptimisticLockException；失敗的交易應 rollback/discard，而非繼續使用原 context 重試。新版讀取之後也要重新判斷意圖，不是無條件把舊值再送一次。

獨立範例：維護設備巡檢說明文字，底層 SQL 的 compare-and-set 類似：

```sql
-- 工程師讀取 inspection_id=17, revision=5
update inspection
set note = 'checked valve', revision = revision + 1
where inspection_id = 17 and revision = 5;
```

受影響列數為 1 代表這次條件更新成功；為 0 可能代表 revision 已變更或資料不存在，不能當作寫入成功。JPA provider 會負責以類似策略實作版本檢查，實際 SQL 依 provider 而異。使用者不必手動寫 SQL。將上述 SQL 與 JPA 對應時，主鍵代表列的身分，而 revision 是 provider 維護的更新世代；兩者不可互換。版本 annotation 的完整使用規則見本節前段。

與 pessimistic locking 相比，optimistic 可以避免長時間持有讀鎖，適合低衝突場景，但是高衝突時要處理失敗與重試成本。對「多 row 必須共同一致」的規則，單一 entity 的 version 不保證所有跨表不變量；需要合適的 transaction isolation、DB constraint 或其他 concurrency control。純 bulk JPQL/SQL 更新也可能繞過 entity 版本控制，應刻意維護版本。

## 實作任務

在共用專案 `src/test/java/learn/Lab23Test.java` 完成 Item 的 metadata/欄位宣告。不要改 entity id、status 或既有測試、不要寫手動 SQL。先**不修改任何程式**執行現有測試並保存未阻止衝突的失敗結果，再滿足以下契約：

1. 兩個 context 先讀取 id=1、status=IDLE。
2. 第一個 context 先更新為 RUN 並成功提交。
3. 第二個持有初始資料的 context 嘗試更新為 STOP，必須在 flush 時拋 OptimisticLockException，且該交易 rollback。
4. 新的 context 再讀 id=1，status 必須是 RUN。
5. 使用新的 context 取得當前資料後可執行新的更新；讀取 status=RUN 並更新為 READY，重新取得後必須是 READY。

從本 Lab 目錄執行 `cd ..`、`mvn -Dtest=Lab23Test test`。測試用 Hibernate + H2，開啟 SQL log；保留失敗與修正後結果，並比較更新 SQL 的 where 條件。結果應是 Hibernate entity version 過期造成衝突，而非碰巧發生 lock timeout 或其他例外。

## 掌握程度檢查

1. 若第一、第二個 context 使用相同的 entity 版本，但第一個 commit 已使版本增加，第二個 flush 為何不能當作成功？
2. 讀取後使用者離開頁面數分鐘才送出更新，靠本地 JVM 的 synchronized 是否足以防止不同服務節點的舊資料覆蓋？
3. 如果第二個失敗後要自動重試，為什麼要建立新交易並重新讀取資料，而不是在舊 EntityManager 原樣再次 flush？

官方參考：[Jakarta Persistence 3.1 Version](https://jakarta.ee/specifications/persistence/3.1/apidocs/jakarta.persistence/jakarta/persistence/version)、[Jakarta EE – Controlling Concurrent Access to Entity Data](https://jakarta.ee/learn/docs/jakartaee-tutorial/current/persist/persistence-locking/persistence-locking.html)。
