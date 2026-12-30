package learn;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class Lab18Test {
    // 故意有缺陷；先寫會失敗的測試，再修正。
    static int clamp(int value,int min,int max){return value;}
    @Test void inside(){assertEquals(7,clamp(7,0,10));}
    // TODO: 加入 lower, upper, invalid 等獨立測試，再修 clamp。
}
