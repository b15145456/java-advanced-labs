# Lab 01｜物件相等、HashMap 與 HashSet：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.util.*;
public class Main {
    static final class EquipmentKey {
        final String site, equipmentId, displayName;
        EquipmentKey(String site,String equipmentId,String displayName) {
            this.site=Objects.requireNonNull(site);this.equipmentId=Objects.requireNonNull(equipmentId);this.displayName=Objects.requireNonNull(displayName);
        }
        @Override public boolean equals(Object other){
            return other instanceof EquipmentKey k && site.equals(k.site) && equipmentId.equals(k.equipmentId);
        }
        @Override public int hashCode(){return Objects.hash(site,equipmentId);}
    }
    public static void main(String[] args) {
        var a=new EquipmentKey("S1","M1","A");
        var b=new EquipmentKey("S1","M1","B");
        var c=new EquipmentKey("S2","M1","A");
        var d=new EquipmentKey("S1","M2","A");
        if(!a.equals(b)||!b.equals(a)||a.hashCode()!=b.hashCode()||!a.equals(a)||a.equals(c)||a.equals(d)||a.equals(null)||a.equals("M1"))throw new AssertionError("equality");
        var set=new HashSet<EquipmentKey>();set.add(a);set.add(b);
        var map=new HashMap<EquipmentKey,String>();map.put(a,"RUN");
        if(set.size()!=1||!"RUN".equals(map.get(b)))throw new AssertionError("collections");
        try{new EquipmentKey(null,"M1","A");throw new AssertionError("null");}catch(NullPointerException expected){}
        try{new EquipmentKey("S1",null,"A");throw new AssertionError("null id");}catch(NullPointerException expected){}
        try{new EquipmentKey("S1","M1",null);throw new AssertionError("null name");}catch(NullPointerException expected){}
        System.out.println("PASS");
    }
}
```

## 設計理由

以 site 與 equipmentId 共同判斷；final class 避免子類別相等契約衝突。

## 替代方案與取捨

若身分可獨立建立 record，例如 SiteEquipmentId，再把 displayName 放另一物件，更能隔離展示資料。

## 常見錯誤

只覆寫 equals、誤把展示名稱參與相等、使用 == 比較字串。

## 掌握程度檢查答案

1. 可能找不到邏輯相等的 key，因雜湊縮小範圍不同；不是 Map 保證修正的情況。
2. 不一定，碰撞還會用 equals 判斷，此例應保留兩筆。
3. 更名後成為不同身分，可能製造重複紀錄，若是可變 key 甚至可能查不到。
