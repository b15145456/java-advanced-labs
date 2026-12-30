# 21｜參考解答

替換 `Lab21Test.java` 的 record 與 controller：

```java
public record EquipmentRequest(@NotBlank String id,
                               @NotNull @Min(1) Integer priority) {}

@RestController
public static class EquipmentController {
    @PostMapping("/equipment")
    public ResponseEntity<EquipmentRequest> create(
            @Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.status(201).body(request);
    }
}
```

原始測試碼不修改。執行 `mvn -Dtest=Lab21Test test`，預期 2 次有效請求回 201，6 次無效請求回 400，單一 JUnit 測試通過。

## 設計理由、替代方案與常見錯誤

record 讓 transport DTO 保持不可變；使用 Integer 與 @NotNull 將缺少欄位或 null 納入契約，而 @Min 處理數值。另一種設計是 primitive int 加 @Min(1)；當缺欄位預設為 0 時也能拒絕，但易受反序列化設定影響，且 DTO 無法區分 missing 與 0。只做手動 if 也可達到局部行為，但容易重複 / 忘記錯誤回應。這個答案不配置 Jackson 的嚴格 JSON 型別轉換，因此不宣稱會拒絕所有字串數字或小數，該限制在 Lab 契約中已排除。真正建立設備應由 service 負責 DB、唯一性與授權，成功可提供 Location header；本關不假裝持久化設備。常見錯誤為遺漏 @Valid、缺少 @NotNull、錯把 null 當 0、直接 return record 導致 200。

## 掌握程度答案

1. 不一定。JSON 可正常轉成 DTO，但 Bean Validation 不會因 constraints 存在就自動觸發；本題透過 @Valid 觸發。
2. null 不代表數字 0；@Min 對 null 視為有效，配合 @NotNull 對「必填」另做驗證。
3. 不能。直接 Java 呼叫不會經 Spring MVC argument resolver、conversion 與 exception resolver。MockMvc 才能觀察這條管線；完整 Boot app 的其他配置需另外整合測試。

## 驗證紀錄

已核對 Spring 官方 REST/MVC validation 文件。目標 Java 17、Spring Boot 3.5.16、Maven 3.9+。本次缺 Maven 與本地 Spring/Validation/JUnit 依賴，HTTP 行為測試 **未驗證**。
