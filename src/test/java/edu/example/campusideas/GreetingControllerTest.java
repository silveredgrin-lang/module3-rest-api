package edu.example.campusideas;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class GreetingControllerTest {
    @org.junit.jupiter.api.io.TempDir
    static java.nio.file.Path tempDir;

    @org.springframework.test.context.DynamicPropertySource
    static void configureDatabase(
            org.springframework.test.context.DynamicPropertyRegistry registry) {
        registry.add("app.db.path", () -> tempDir.resolve("ideas.db").toString());
    }
    @Autowired private MockMvc mvc;
    @Test void greetingReturnsJson() throws Exception {
        mvc.perform(get("/api/hello"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith("application/json"))
            .andExpect(jsonPath("$.message").isString());
    }
}
