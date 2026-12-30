# Java Advanced Micro Labs

**課程規範：LEARNING_SPEC v1.0**

## 目標

本課程適合具備基本 Java 語法與後端開發概念的學習者，聚焦 Java 特有的物件及型別語意、併發、JVM 診斷與 Spring 框架及交易機制。熟悉的主題可先進行掌握程度檢查；能獨立解釋及實作就略過。

完成後應能獨立閱讀、設計、驗證及診斷企業 Java 後端；具體證據是下面各關的行為驗收、推理/診斷題、工程取捨說明及隔日重做。沒有大型專案或強制整合 Lab。

## 怎麼學

1. 只開啟本 README 和當前 Lab 的 README；按下表的先備關係進行。
2. 先做 2–3 題掌握程度檢查，預測現象並說出理由。若都會，且已具備驗收能力，直接跳過；有知識缺口才閱讀。
3. 讀獨立範例（不是任務答案），自己實作；使用提供的驗收程式或自行依行為契約測試，補一個邊界案例，不修改期待值。
4. 完成後才看根目錄 solutions/ 對應解答；比較設計、解釋常見錯誤，更新狀態與重做日期。3–7 天後不看教材重新作答/實作。
5. 卡住時辨識原因：教材缺漏、先備不足、正常的獨立思考難度；回報題號、期待值、實際值與嘗試方式。若兩個 Lab 都出現相同問題，再檢討規範。

## 環境需求

- 完整 JDK 17 為建議基線；JDK 21 也可用。確認 java -version、javac -version；純 Java 關卡不用容器或資料庫。有 IDE 可自行選擇。
- Spring 關卡使用 Maven 3.9.x、Spring Boot 3.5.16（見 04-spring/pom.xml）、H2。首次下載依賴需網路。每關可獨立驗收，不用建立完整 Web 專案。進入 04-spring 後使用 `mvn -Dtest=LabXXTest test`，將 XX 替換為關卡編號。
- JDK 診斷工具（jcmd、jfr）必須安裝完整 JDK，使用本機程序及測試資料。不要在正式環境製造故障或上傳含敏感資料的記憶體 dump。
- 課程參考解答的實際驗證環境與任何未驗證項目逐關記載於 solutions/。原始 starter 有 TODO，初始不能通過驗收是正常的。

## 進度表

「未開始」是學習者進度，不代表程式驗證狀態。依照先備關係安排學習順序。預估每關約 45–90 分鐘；以獨立完成及遷移能力優先，不追求關數。

| Lab | 完成後能做到什麼 | 先備 Lab | 狀態 | 重做日期 |
|---|---|---|---|---|
| [01 相等與 HashMap](01-java-core/01-lab/README.md) | 依業務身分正確定義 key | — | 未開始 | — |
| [02 Collections 與排序](01-java-core/02-lab/README.md) | 選資料結構並正確定義多欄位排序 | 01 | 未開始 | — |
| [03 Generics](01-java-core/03-lab/README.md) | 設計型別安全、可組合的 API | — | 未開始 | — |
| [04 Stream](01-java-core/04-lab/README.md) | 用純函式 pipeline 篩選與轉換 | 01、03 | 未開始 | — |
| [06 Optional 與 Exception](01-java-core/06-lab/README.md) | 區分缺值、無效資料及 I/O 失敗 | — | 未開始 | — |
| [05 聚合與統計](01-java-core/05-lab/README.md) | 聚合資料並處理排名與平手 | 02、04、06 | 未開始 | — |
| [07 Immutable Object](01-java-core/07-lab/README.md) | 建立不受外部修改影響的物件 | 01 | 未開始 | — |
| [08 Strategy 與 DI](01-java-core/08-lab/README.md) | 把業務規則與依賴抽離 | 01、04 | 未開始 | — |
| [09 Race Condition](02-concurrency/09-lab/README.md) | 辨識競爭條件並保護共享狀態 | 07、08 | 未開始 | — |
| [10 Executor 與 Future](02-concurrency/10-lab/README.md) | 管理非同步任務與逾時取消 | 06、09 | 未開始 | — |
| [11 Queue 與 Thread Pool](02-concurrency/11-lab/README.md) | 設計有界執行器、觀察拒絕與背壓 | 10 | 未開始 | — |
| [12 ConcurrentHashMap](02-concurrency/12-lab/README.md) | 正確執行同 key 原子更新 | 01、09 | 未開始 | — |
| [13 CompletableFuture](02-concurrency/13-lab/README.md) | 組合非同步工作與處理錯誤 | 04、10 | 未開始 | — |
| [14 Annotation 與 Proxy](03-jvm-internals/14-lab/README.md) | 解釋反射代理的控制流程 | 06、08 | 未開始 | — |
| [15 JVM Memory](03-jvm-internals/15-lab/README.md) | 重現並排除保留參考造成的記憶體問題 | 01、07 | 未開始 | — |
| [16 Deadlock](03-jvm-internals/16-lab/README.md) | 蒐集鎖互等證據並修復 | 09 | 未開始 | — |
| [17 JFR](03-jvm-internals/17-lab/README.md) | 以取樣和 CPU 證據定位熱點 | 10、16 | 未開始 | — |
| [18 Maven 與 JUnit](04-spring/18-lab/README.md) | 建立測試並用紅綠結果驗證修正 | 06 | 未開始 | — |
| [19 Spring DI](04-spring/19-lab/README.md) | 理解容器注入、scope、生命週期 | 08、18 | 未開始 | — |
| [20 Spring AOP](04-spring/20-lab/README.md) | 辨識代理與 self-invocation 限制 | 14、19 | 未開始 | — |
| [21 REST 與 Validation](04-spring/21-lab/README.md) | 驗證 API 輸入與 HTTP 回應 | 06、18、19 | 未開始 | — |
| [22 Spring Transaction](04-spring/22-lab/README.md) | 驗證交易一致性及 rollback 邊界 | 20、21 | 未開始 | — |
| [23 JPA Optimistic Lock](04-spring/23-lab/README.md) | 診斷 stale update 並驗證樂觀鎖 | 22 | 未開始 | — |

## 解答與驗證

完成一個 Lab 後才閱讀同名 solutions 文件。程式碼、設計理由、替代方案、常見錯誤、檢查題答案都集中在這裡。進度狀態可填「未開始 / 進行中 / 已驗收 / 已重做 / 已掌握略過」。不要把未執行的測試視為已通過。

### 本版驗證狀態（2026-12-30）

| 範圍 | 實際驗證 | 尚未驗證 |
|---|---|---|
| 01–14 | 完整參考解答與行為驗收在 OpenJDK 21.0.13.1 實際執行通過 | 獨立 JDK 17 runtime / --release 17 |
| 15–17 | 實際 OOM 重現/修復、deadlock dump/修復、JFR 錄製與比較 | jcmd 外部 attach 因隔離環境失敗；獨立 JDK 17 runtime |
| 18 | clamp 純 Java 7/7 契約通過 | Maven / JUnit 執行 |
| 19–23 | 查核官方文件、完成參考實作與測試規格 | Maven / Spring / H2 / Hibernate 實際執行（環境沒有 Maven 與依賴） |

因此「教材完成」不等於「23 關全數框架測試已通過」。若學習者環境允許，先逐關補驗 Maven 及 JDK 17，再更新對應解答的證據。
