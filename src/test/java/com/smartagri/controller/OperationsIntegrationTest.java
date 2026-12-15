package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:operationstest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class OperationsIntegrationTest {
 @Autowired MockMvc mvc;
 @Test @WithMockUser(roles="ADMIN") void rendersRegistersAndReport() throws Exception { for(String path: new String[]{"/irrigation","/expenses","/operations-report"}) mvc.perform(get(path)).andExpect(status().isOk()); }
 @Test @WithMockUser(roles="ADMIN") void rejectsReversedDates() throws Exception { mvc.perform(get("/api/operations").param("from","2026-02-01").param("to","2026-01-01")).andExpect(status().isBadRequest()); }
 @Test @WithMockUser(roles="ADMIN") void recordsExpenseAndReportsIt() throws Exception {
  mvc.perform(post("/expenses/save").with(csrf()).param("description","Seed purchase").param("expenseDate","2020-01-02").param("amount","125.50").param("category","Seeds")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/api/operations").param("from","2020-01-02").param("to","2020-01-02")).andExpect(status().isOk()).andExpect(jsonPath("$.totalExpenses").value(125.50));
 }
}
