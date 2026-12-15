package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:budgetreporttest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class BudgetReportIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="VIEWER") void pageAndApiReturnBudget() throws Exception {
        mvc.perform(get("/budget-report")).andExpect(status().isOk());
        mvc.perform(get("/budget-report").param("budget","100")).andExpect(status().isOk());
        mvc.perform(get("/api/budget-report").param("budget","100")).andExpect(status().isOk()).andExpect(jsonPath("$.analysis.remaining").value(100));
    }
}
