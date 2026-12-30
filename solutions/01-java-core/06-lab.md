# Lab 06｜Optional、Exception 與資源關閉：參考解答

## 驗證

原始驗收（含新增邊界）已使用 OpenJDK 21.0.13.1 的 Java source-file launcher 實際執行，輸出 PASS。2026-12-30 再以 JavaCompiler -source 17 -target 17 編譯並執行，PASS。未在完整 JDK 17 上直接執行；程式只使用 Java 17 或更早 API。

## 完整程式（含測試）

```java
import java.nio.file.*;
import java.io.*;
import java.util.*;
public class Main {
    static Optional<String> readFirstStatus(Path path) throws IOException {
        try(var reader=Files.newBufferedReader(path)){
            for(String line;(line=reader.readLine())!=null;){
                String value=line.trim();
                if(value.isEmpty())continue;
                if(!value.equals("RUN")&&!value.equals("STOP"))throw new IllegalArgumentException("invalid status");
                return Optional.of(value);
            }
            return Optional.empty();
        }
    }
    public static void main(String[] args) throws Exception {
        Path file=Files.createTempFile("status",".txt");
        try{
            Files.writeString(file,"\n RUN \nSTOP");if(!readFirstStatus(file).equals(Optional.of("RUN")))throw new AssertionError();
            Files.writeString(file," \n");if(readFirstStatus(file).isPresent())throw new AssertionError();
            Files.writeString(file,"STOP\nBROKEN");if(!readFirstStatus(file).equals(Optional.of("STOP")))throw new AssertionError();
            Files.writeString(file,"BROKEN\nRUN");try{readFirstStatus(file);throw new AssertionError("expected invalid");}catch(IllegalArgumentException expected){}
        }finally{Files.deleteIfExists(file);}
        try{readFirstStatus(file);throw new AssertionError("expected IO");}catch(IOException expected){}
        System.out.println("PASS");
    }
}
```

## 設計理由

用 EOF 表達正常無結果，格式錯與讀取錯維持不同例外；資源關閉不受 return 影響。

## 替代方案與取捨

Files.lines 同樣是一個需關閉的 stream；若檔案很小，readAllLines 可簡化但增加記憶體。

## 常見錯誤

將 IOException 吞成 empty、忘記 close、遇第一筆不合法時悄悄跳過。

## 掌握程度檢查答案

1. 不應；空是正常缺值，不存在是 I/O 錯誤。
2. 會，離開 try 區塊時仍執行 close。
3. 前者 NullPointerException，後者 Optional.empty。
