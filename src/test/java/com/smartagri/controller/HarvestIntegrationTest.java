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
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:harvesttest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default"})
@AutoConfigureMockMvc
class HarvestIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="ADMIN") void recordsAndReadsHarvest() throws Exception {
        mvc.perform(post("/harvests").with(csrf()).param("crop","Rice").param("field","A").param("date","2020-01-02").param("total","60").param("rejected","5")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/harvests").param("from","2020-01-02").param("to","2020-01-02")).andExpect(status().isOk()).andExpect(jsonPath("$.marketableKg").value(55));
        mvc.perform(get("/harvests")).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="ADMIN") void correctsAndRemovesStoredBatch() throws Exception {
        mvc.perform(post("/harvests").with(csrf()).param("crop","Maize").param("field","B").param("date","2020-02-03").param("total","30").param("rejected","2")).andExpect(status().is3xxRedirection());
        String json=mvc.perform(get("/api/harvests").param("from","2020-02-03").param("to","2020-02-03")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(json).path("batches").get(0).path("id").asLong();
        mvc.perform(post("/harvests").with(csrf()).param("id",Long.toString(id)).param("crop","Maize").param("field","B").param("date","2020-02-03").param("total","40").param("rejected","2")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/harvests").param("from","2020-02-03").param("to","2020-02-03")).andExpect(jsonPath("$.batches.length()").value(1)).andExpect(jsonPath("$.marketableKg").value(38));
        mvc.perform(post("/harvests/delete/{id}",id).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/harvests").param("from","2020-02-03").param("to","2020-02-03")).andExpect(jsonPath("$.batches.length()").value(0));
    }
    @Test @WithMockUser(roles="VIEWER") void viewerCannotRecord() throws Exception {
        mvc.perform(post("/harvests").with(csrf())).andExpect(status().isForbidden());
    }
}
