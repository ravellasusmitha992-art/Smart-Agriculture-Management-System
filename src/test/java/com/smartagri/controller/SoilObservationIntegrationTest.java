package com.smartagri.controller;
import com.smartagri.repo.SoilObservationRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:soilobservationtest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default", "app.demo-data=false"})
@AutoConfigureMockMvc
class SoilObservationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired SoilObservationRepository soils;
    @Test @WithMockUser(roles="ADMIN") void recordsAndRemovesSoilSample() throws Exception {
        mvc.perform(post("/soil-observations").with(csrf()).param("field","North").param("date","2020-08-01").param("ph","6.75").param("organicMatter","2.50")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/soil-observations").param("from","2020-08-01").param("to","2020-08-01"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].fieldName").value("North")).andExpect(jsonPath("$[0].ph").value(6.75));
        var day=LocalDate.of(2020,8,1);
        var row=soils.findBySampleDateBetweenOrderBySampleDateDescIdDesc(day,day).get(0);
        mvc.perform(get("/soil-observations").param("from",day.toString()).param("to",day.toString())).andExpect(status().isOk());
        mvc.perform(post("/soil-observations/{id}/delete",row.getId()).with(csrf())).andExpect(status().is3xxRedirection());
        assertFalse(soils.existsById(row.getId()));
    }
    @Test @WithMockUser(roles="ADMIN") void invalidSampleIsNotStored() throws Exception {
        long before=soils.count();
        mvc.perform(post("/soil-observations").with(csrf()).param("field","South").param("date","2020-08-02").param("ph","15")).andExpect(status().isBadRequest());
        assertEquals(before,soils.count());
    }
    @Test @WithMockUser(roles="VIEWER") void viewerCannotDeleteSample() throws Exception {
        mvc.perform(post("/soil-observations/1/delete").with(csrf())).andExpect(status().isForbidden());
    }
}
