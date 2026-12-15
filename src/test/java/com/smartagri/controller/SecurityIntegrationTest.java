package com.smartagri.controller;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:securitytest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class SecurityIntegrationTest {
 @Autowired MockMvc mvc;
 @Test void anonymousCannotRead() throws Exception { mvc.perform(get("/farmers")).andExpect(status().is3xxRedirection()); }
 @Test void anonymousCannotReadApi() throws Exception { mvc.perform(get("/api/summary")).andExpect(status().is3xxRedirection()); }
 @Test @WithMockUser(roles="VIEWER") void viewerCannotWrite() throws Exception { mvc.perform(post("/farmers/delete/1").with(csrf())).andExpect(status().isForbidden()); }
 @Test @WithMockUser(roles="ADMIN") void csrfRequired() throws Exception { mvc.perform(post("/farmers/delete/1")).andExpect(status().isForbidden()); }
 @Test @WithMockUser(roles="ADMIN") void getCannotDelete() throws Exception { mvc.perform(get("/farmers/delete/1")).andExpect(status().isMethodNotAllowed()); }
 @Test @WithMockUser(roles="ADMIN") void apiReturnsSummary() throws Exception { mvc.perform(get("/api/summary")).andExpect(status().isOk()).andExpect(jsonPath("$.farmers").isNumber()); }
 @Test @WithMockUser(roles="ADMIN") void pagesRender() throws Exception { for (String path : new String[]{"/dashboard","/farmers","/crops","/inventory","/tasks","/reports"}) mvc.perform(get(path)).andExpect(status().isOk()); }
}
