package learn;
import javax.sql.DataSource;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.PlatformTransactionManager;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class Lab22Test {
    public static class Service {
        final JdbcTemplate jdbc;
        Service(JdbcTemplate jdbc){this.jdbc=jdbc;}
        public void savePair(boolean fail){
            throw new UnsupportedOperationException("TODO");
        }
    }
    @Configuration @EnableTransactionManagement(proxyTargetClass=true)
    static class Config {
        @Bean DataSource dataSource(){
            return new DriverManagerDataSource("jdbc:h2:mem:lab22-"+UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa","");
        }
        @Bean JdbcTemplate jdbc(DataSource ds){return new JdbcTemplate(ds);}
        @Bean PlatformTransactionManager transactionManager(DataSource ds){return new DataSourceTransactionManager(ds);}
        @Bean Service service(JdbcTemplate j){return new Service(j);}
    }
    static void setup(JdbcTemplate jdbc){
        jdbc.execute("create table logs(id int primary key)");
        jdbc.update("insert into logs values (9)");
    }
    static List<Integer> ids(JdbcTemplate jdbc){
        return jdbc.queryForList("select id from logs order by id",Integer.class);
    }
    @Test void successfulPair(){
        try(var ctx=new AnnotationConfigApplicationContext(Config.class)){
            var j=ctx.getBean(JdbcTemplate.class);setup(j);
            ctx.getBean(Service.class).savePair(false);
            assertEquals(List.of(1,2,9),ids(j));
        }
    }
    @Test void simulatedFailure(){
        try(var ctx=new AnnotationConfigApplicationContext(Config.class)){
            var j=ctx.getBean(JdbcTemplate.class);setup(j);
            assertThrows(IllegalStateException.class,()->ctx.getBean(Service.class).savePair(true));
            assertEquals(List.of(9),ids(j));
        }
    }
    @Test void constraintFailure(){
        try(var ctx=new AnnotationConfigApplicationContext(Config.class)){
            var j=ctx.getBean(JdbcTemplate.class);setup(j);
            j.update("insert into logs values (2)");
            assertThrows(DataIntegrityViolationException.class,()->ctx.getBean(Service.class).savePair(false));
            assertEquals(List.of(2,9),ids(j));
        }
    }
}
