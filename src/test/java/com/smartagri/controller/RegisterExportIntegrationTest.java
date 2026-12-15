package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:exporttest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class RegisterExportIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void downloadsCsvWithoutCaching() throws Exception {
        mvc.perform(get("/api/exports/expenses").param("from","2020-01-01").param("to","2020-01-02"))
            .andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(header().string("Content-Disposition","attachment; filename=\"expenses.csv\""))
            .andExpect(header().string("Cache-Control","no-store"));
    }
    @Test void anonymousCannotDownload() throws Exception {
        mvc.perform(get("/api/exports/harvests").param("from","2020-01-01").param("to","2020-01-02")).andExpect(status().is3xxRedirection());
    }
}
