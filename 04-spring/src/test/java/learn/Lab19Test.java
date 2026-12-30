package learn;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import static org.junit.jupiter.api.Assertions.*;

class Lab19Test {
    static class Repo {}
    static class Service {
        final Repo repo;
        Service(Repo repo){this.repo=repo;}
    }
    static class Token {}
    @Configuration static class Config {
        // 實作需求見 Lab 19 README。
    }

    @Test void sameContext() {
        try(var ctx=new AnnotationConfigApplicationContext(Config.class)){
            Service s=ctx.getBean(Service.class);
            assertSame(s,ctx.getBean(Service.class));
            assertSame(ctx.getBean(Repo.class),s.repo);
            assertNotSame(ctx.getBean(Token.class),ctx.getBean(Token.class));
        }
    }
    @Test void separateContexts() {
        try(var a=new AnnotationConfigApplicationContext(Config.class);
            var b=new AnnotationConfigApplicationContext(Config.class)) {
            assertNotSame(a.getBean(Service.class),b.getBean(Service.class));
            assertNotSame(a.getBean(Repo.class),b.getBean(Repo.class));
        }
    }
}
