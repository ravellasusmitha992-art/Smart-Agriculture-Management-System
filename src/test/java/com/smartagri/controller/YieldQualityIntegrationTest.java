package com.smartagri.controller;
import com.smartagri.repo.HarvestRepository;
import com.smartagri.model.Harvest;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:yieldqualitytest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default", "app.demo-data=false"})
@AutoConfigureMockMvc
class YieldQualityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired HarvestRepository harvests;
    @Test @WithMockUser(roles="VIEWER") void filtersAndAggregatesStoredHarvests() throws Exception {
        var day=LocalDate.of(2020,7,1);
        harvests.save(new Harvest("Rice","A",day,new BigDecimal("80"),new BigDecimal("8")));
        harvests.save(new Harvest("Rice","B",day,new BigDecimal("20"),new BigDecimal("2")));
        harvests.save(new Harvest("Rice","C",day.plusDays(1),new BigDecimal("100"),new BigDecimal("50")));
        mvc.perform(get("/api/yield-quality").param("from",day.toString()).param("to",day.toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].batches").value(2)).andExpect(jsonPath("$[0].marketableKg").value(90))
            .andExpect(jsonPath("$[0].rejectedPercent").value(10));
        mvc.perform(get("/yield-quality").param("from",day.toString()).param("to",day.toString())).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="VIEWER") void rejectsInvalidDateRange() throws Exception {
        mvc.perform(get("/api/yield-quality").param("from","2020-01-02").param("to","2020-01-01"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").isString());
    }
    @Test void requiresAuthentication() throws Exception {
        mvc.perform(get("/api/yield-quality")).andExpect(status().is3xxRedirection());
    }
}
