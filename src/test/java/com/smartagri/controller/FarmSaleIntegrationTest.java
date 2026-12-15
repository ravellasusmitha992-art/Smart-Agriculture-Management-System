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
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:sales_test","spring.jpa.hibernate.ddl-auto=create-drop","spring.profiles.active=default","app.demo-data=false"})
@AutoConfigureMockMvc
class FarmSaleIntegrationTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles="ADMIN") void storesAndReadsSale() throws Exception {
        mvc.perform(post("/sales").with(csrf()).param("crop","Rice").param("buyer","Mill").param("date","2020-01-10").param("quantityKg","10").param("pricePerKg","25"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/sales").param("from","2020-01-10").param("to","2020-01-10"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].revenue").value(250));
        mvc.perform(get("/sales").param("from","2020-01-10").param("to","2020-01-10")).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="VIEWER") void viewerCannotWrite() throws Exception {
        mvc.perform(post("/sales/1/delete").with(csrf())).andExpect(status().isForbidden());
    }
}
