package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:calendartest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class FarmCalendarIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void rendersCalendarAndRejectsInvalidRange() throws Exception {
        mvc.perform(get("/calendar")).andExpect(status().isOk());
        mvc.perform(get("/api/calendar")).andExpect(status().isOk()).andExpect(jsonPath("$.events").isArray());
        mvc.perform(get("/api/calendar").param("from","2025-01-02").param("to","2025-01-01")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isString());
    }
}
