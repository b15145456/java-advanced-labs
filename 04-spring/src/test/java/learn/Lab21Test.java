package learn;
import org.junit.jupiter.api.Test;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Lab21Test {
    public record EquipmentRequest(String id,Integer priority) {}
    @RestController public static class EquipmentController {
        // 實作需求見 Lab 21 README。
    }
    @Test void endpoint() throws Exception {
        try(var validator=new LocalValidatorFactoryBean()){
            validator.afterPropertiesSet();
            MockMvc mvc=MockMvcBuilders.standaloneSetup(new EquipmentController()).setValidator(validator).build();
            mvc.perform(post("/equipment").contentType("application/json").content("{\"id\":\"EQ-1\",\"priority\":2}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value("EQ-1")).andExpect(jsonPath("$.priority").value(2));
            mvc.perform(post("/equipment").contentType("application/json").content("{\"id\":\"EQ-9\",\"priority\":1}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value("EQ-9")).andExpect(jsonPath("$.priority").value(1));
            for (String payload : new String[]{
                "{\"id\":\" \",\"priority\":2}",
                "{\"priority\":2}",
                "{\"id\":\"EQ-1\",\"priority\":0}",
                "{\"id\":\"EQ-1\"}",
                "{\"id\":\"EQ-1\",\"priority\":null}",
                "{\"id\":\"EQ-1\",\"priority\":2"
            }) {
                mvc.perform(post("/equipment").contentType("application/json").content(payload))
                    .andExpect(status().isBadRequest());
            }
        }
    }
}
