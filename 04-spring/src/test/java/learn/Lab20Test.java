package learn;
import org.aspectj.lang.annotation.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import static org.junit.jupiter.api.Assertions.*;

class Lab20Test {
    public static class Worker {
        @Tracked public String direct(){return "done";}
        public String outer(){return this.direct();}
        public String plain(){return "plain";}
        @Tracked public String fail(){throw new IllegalStateException("boom");}
    }
    @Aspect public static class Trace {
        int count;
        // 實作需求見 Lab 20 README。
    }
    @Configuration @EnableAspectJAutoProxy(proxyTargetClass=true)
    static class Config {
        @Bean Worker worker(){return new Worker();}
        @Bean Trace trace(){return new Trace();}
    }
    @Test void callResultsAndCount(){
        try(var ctx=new AnnotationConfigApplicationContext(Config.class)){
            var w=ctx.getBean(Worker.class);var t=ctx.getBean(Trace.class);
            assertEquals("done",w.direct());assertEquals(1,t.count);
            assertEquals("done",w.outer());assertEquals(1,t.count);
            assertEquals("plain",w.plain());assertEquals(1,t.count);
            var error=assertThrows(IllegalStateException.class,w::fail);
            assertEquals("boom",error.getMessage());
            assertEquals(2,t.count);
        }
    }
}
