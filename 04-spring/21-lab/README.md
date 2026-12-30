# 21｜驗證 REST API 的傳輸契約

60–90 分鐘 ｜先備：[18](../18-lab/README.md)、[19](../19-lab/README.md)，了解 Java record、HTTP 與 JSON（既有能力）。

## 學習目標

能將 HTTP JSON 請求對應到具欄位限制的 Spring MVC DTO，並以 MockMvc 驗證成功及錯誤回應。

## 學習教材

你已會設計 HTTP API；本 Lab 聚焦在 Spring MVC 中的資料路徑：DispatcherServlet → 選擇 controller method → HTTP message converter → 反序列化 body → 驗證 DTO → controller → 序列化回應。

`@RestController` 宣告 controller 回傳物件應成為 HTTP body，而非 view 名稱。`@PostMapping("/...")` 對應 POST URL，`@RequestBody` 透過 message converter（套件中預設 Jackson）將 JSON 轉成 DTO。Java record 適合不可變的 transport data。

Jakarta Bean Validation 可把欄位契約附在 DTO：

- `@NotBlank`：字串不能是 null、空字串或只有空白。
- `@Min(n)`：數值下界，等於 n 也合法；nullable wrapper 的 null 不會單靠 @Min 擋掉，應搭配 @NotNull。primitive int 缺少 JSON 欄位時一般會預設為 0，視 Jackson 設定而異。規格如果要求明確拒絕缺值，優先用 Integer 加 @NotNull。
- `@Valid` 放在 controller 的 request body 參數上，才會觸發物件欄位驗證。直接 new DTO 不會自動驗證，也不會經由 HTTP request pipeline。
- 驗證不合法 / JSON 無法解析，一般透過 Spring MVC exception resolver 轉成 400。Content-Type 不支援可能是 415；不要把所有例外都轉成 400。
- `ResponseEntity` 可設定回傳 status、body 與 header。若 controller 只是回傳物件，預設成功是 200，不會因 method 是 POST 就自動改為 201。真實服務建立資源時可用 201 並提供 Location；本 Lab 僅模擬 transport contract，不接 DB。

範例是一個設定搜尋範圍的端點，和題目的設備建檔不同：

```java
record SearchRequest(@NotBlank String keyword,
                     @NotNull @Min(1) Integer page) {}

@RestController
class SearchController {
    @PostMapping("/search")
    Map<String,Object> search(@Valid @RequestBody SearchRequest request) {
        return Map.of("query", request.keyword(), "page", request.page());
    }
}

// 另一端點需要 202 Accepted 時，可回傳
// ResponseEntity.status(HttpStatus.ACCEPTED).body(payload);
```

MockMvc 不需開啟 TCP server，會經 Spring MVC 的請求分派、JSON conversion、validation 和回應流程。例如：

```java
mockMvc.perform(post("/search")
        .contentType("application/json")
        .content("{\"keyword\":\"alarm\",\"page\":1}"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.query").value("alarm"));
```

DTO 驗證是輸入結構及局部限制；如設備 ID 不可重複、是否有權操作設備仍需 service 層處理。MockMvc standalone 模式不代表完整 Spring Boot 啟動組態已驗證，也不代表網路、DB 或 security 配置已覆蓋。

## 實作任務

共用專案 `src/test/java/learn/Lab21Test.java` 已有測試架構及待完成的 DTO、controller。補完以滿足以下行為；不要改測試、不要寫 in-memory DB、不要把欄位值寫死。

`POST /equipment` 接受 JSON 並模擬建立設備。DTO 中的 id 為不空白字串且必填，priority 為 Integer 且至少 1、必填。本關限定測試標準 JSON 整數、缺欄與 null；JSON 字串數字或小數是否可轉成 Integer 取決於 Jackson coercion 設定，嚴格拒絕所有非整數 JSON 型別不在本關契約內。成功應回 201 以及 JSON 中與輸入相同的 id、priority。

| 輸入／情境 | 預期 |
|---|---|
| {"id":"EQ-1","priority":2} | 201，原值 |
| {"id":"EQ-9","priority":1} | 201，原值 |
| id 僅空白、priority 合法 | 400 |
| id 未提供 | 400 |
| priority=0 | 400 |
| priority 未提供或 null | 400 |
| JSON 缺少結尾括號 | 400 |

在共用專案目錄執行 `mvn -Dtest=Lab21Test test`，所有測試通過才完成。另挑一個失效情境，移除對應驗證條件後重跑，記錄原本 400 是否變成 201（完成觀察後還原）。

## 掌握程度檢查

1. DTO 上有 constraints，但 controller 的參數未加 @Valid，收到 id="" 的合法 JSON 是否一定回 400？
2. @Min(1) 用在 Integer 欄位，缺少欄位或 null 是否也是數值小於 1？該如何定義完整 contract？
3. 若測試直接呼叫 new EquipmentController().create(dto)，這能證明 JSON 反序列化及 HTTP 狀態正確嗎？

官方參考：[Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)、[Spring MVC Validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)、[MockMvc](https://docs.spring.io/spring-framework/reference/testing/mockmvc.html)。
