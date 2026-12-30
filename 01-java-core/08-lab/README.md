# Lab 08｜Interface、Strategy 與 Dependency Injection

**學習目標：** 將通知決策與傳送動作拆分為可替換、可獨立驗證的依賴。

**先備知識：** 物件與集合基礎（[Lab 01](../01-lab/README.md)）、lambda（[Lab 04](../04-lab/README.md)）。預估 45–75 分鐘。

## 先做掌握程度檢查

1. 改為永遠允許的政策時，原本拒絕的輸入會如何？要改服務本身嗎？
2. 為何能驗證通知次數卻不必部署外部系統？哪一項行為仍需要整合測試？
3. 若服務內部自己 new SMTP 實作，測試和可替換性會發生什麼？

先預測、說明理由；若全會，可直接做實作驗收。解答置於 [solutions/01-java-core/08-lab.md](../../solutions/01-java-core/08-lab.md)，不要先看。

## 學習教材

介面描述可依賴的行為契約，讓呼叫者不需要知道具體類別或外部系統。Strategy 是把可變的演算法放在可替換物件內，原模組保留穩定的流程。依賴注入（DI）不等於 Spring：透過 constructor injection 即可讓組裝者提供實作。以 final 欄位保存參考，表示建立後不更換依賴。

例如匯率來源可能是在測試中使用固定值、在運行時使用外部服務。用組合明確表示依賴：

```java
interface RateProvider { double lookup(String currency); }
class Invoice {
    private final RateProvider provider;
    Invoice(RateProvider provider){ this.provider = provider; }
    double amountTwd(double amount){ return amount * provider.lookup("USD"); }
}
// 測試：new Invoice(currency -> 30.0).amountTwd(10) == 300.0
```

固定實作（fake）不需要網路，是可控制的替身；功能介面（只有一個抽象方法）可直接以 lambda 或方法參考實作。呼叫者仍應確定介面完整描述錯誤行為。依賴預先建立較容易驗證；若需求是執行期動態更換，也可用工廠／setter，但會引入額外狀態與同步考量。不要為所有類別強加介面，只有預期需替換、測試副作用、分離責任時才有價值。

## 實作任務

建立 `Main.AlarmService`，constructor 接受 `Main.AlarmPolicy` 與 `Main.Notifier`（介面與方法簽名見骨架）。`handle(id,severity)` 依已注入策略決定是否通知；通過時傳送一次並回傳 true，否則 false。不可硬編碼 severity，不可自行 new 傳送器。輸入 id 與依賴皆為非 null；策略或傳送器的 unchecked 例外保持原樣，不吞掉，不重試。

預期：>=3 策略下 A/2 不通知、B/3 通知；always false 策略下 C/5 不通知；always true 策略下 D/0 通知。通知動作拋例外時，呼叫者收到原例外。

骨架已提供：先將 starter/Main.java 複製到本目錄再自行完成。

**驗收方式：** 在本目錄使用完整 JDK 17+ 執行：

```sh
cp starter/Main.java Main.java
javac --release 17 -encoding UTF-8 -d out Main.java tests/Test.java
java -cp out Test
```

通過顯示 PASS，測試不得修改。追加至少一個邊界測試並解釋原理。建議隔 3–7 天不看教材重做。

## 官方參考

- [Java Tutorial：Interface](https://docs.oracle.com/javase/tutorial/java/IandI/createinterface.html)
