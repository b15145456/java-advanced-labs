package learn;
import jakarta.persistence.*;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;

class Lab23Test {
    @Entity(name="Item")
    public static class Item {
        @Id Long id;
        String status;
        // 實作需求見 Lab 23 README。
        protected Item(){}
        Item(long id,String status){this.id=id;this.status=status;}
    }
    @Test void staleUpdate(){
        var config=new Configuration().addAnnotatedClass(Item.class)
            .setProperty("hibernate.connection.driver_class","org.h2.Driver")
            .setProperty("hibernate.connection.url","jdbc:h2:mem:lab23-"+UUID.randomUUID()+";DB_CLOSE_DELAY=-1")
            .setProperty("hibernate.connection.username","sa")
            .setProperty("hibernate.hbm2ddl.auto","create-drop")
            .setProperty("hibernate.show_sql","true");
        try(var factory=config.buildSessionFactory()){
            try(var init=factory.createEntityManager()){
                init.getTransaction().begin();init.persist(new Item(1,"IDLE"));init.getTransaction().commit();
            }
            try(var first=factory.createEntityManager();var second=factory.createEntityManager()){
                first.getTransaction().begin();
                second.getTransaction().begin();
                Item a=first.find(Item.class,1L), b=second.find(Item.class,1L);
                assertEquals("IDLE",a.status);assertEquals("IDLE",b.status);
                a.status="RUN";first.getTransaction().commit();
                b.status="STOP";
                try{assertThrows(OptimisticLockException.class,second::flush);}
                finally{if(second.getTransaction().isActive())second.getTransaction().rollback();}
            }
            try(var verify=factory.createEntityManager()){
                verify.getTransaction().begin();
                Item current=verify.find(Item.class,1L);
                assertEquals("RUN",current.status);
                current.status="READY";verify.getTransaction().commit();
            }
            try(var finalRead=factory.createEntityManager()){
                assertEquals("READY",finalRead.find(Item.class,1L).status);
            }
        }
    }
}
