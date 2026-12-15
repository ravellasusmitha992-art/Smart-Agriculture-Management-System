package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:waterreporttest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class WaterReportIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void reportRenders() throws Exception {
        mvc.perform(get("/water-report")).andExpect(status().isOk());
        mvc.perform(get("/api/water-report")).andExpect(status().isOk()).andExpect(jsonPath("$.fields").isArray());
    }
}
