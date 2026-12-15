package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:replenishmenttest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class ReplenishmentIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void viewerCanReadPlan() throws Exception {
        mvc.perform(get("/replenishment")).andExpect(status().isOk());
        mvc.perform(get("/api/replenishment")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }
    @Test void anonymousCannotReadPlan() throws Exception {
        mvc.perform(get("/api/replenishment")).andExpect(status().is3xxRedirection());
    }
}
