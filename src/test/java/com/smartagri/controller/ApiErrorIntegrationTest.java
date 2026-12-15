package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:apierrortest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class ApiErrorIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void invalidApiInputsReturnJson() throws Exception {
        mvc.perform(get("/api/replenishment").param("buffer","201")).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith("application/json")).andExpect(jsonPath("$.error").isString());
        mvc.perform(get("/api/budget-report").param("budget","abc")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isString());
    }
    @Test @WithMockUser(roles="VIEWER") void unsafeMethodsAreForbidden() throws Exception {
        mvc.perform(put("/api/harvests").with(csrf())).andExpect(status().isForbidden());
        mvc.perform(delete("/api/harvests").with(csrf())).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="ADMIN") void unsafeRequestRequiresCsrf() throws Exception {
        mvc.perform(post("/harvests")).andExpect(status().isForbidden());
    }
}
