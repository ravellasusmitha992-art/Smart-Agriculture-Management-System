package com.smartagri.controller;
import com.smartagri.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:salecorrection","spring.jpa.hibernate.ddl-auto=create-drop","app.demo-data=false"})
@AutoConfigureMockMvc
class SaleCorrectionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired FarmSaleService sales;
    @Test @WithMockUser(roles="ADMIN") void correctionPersists() throws Exception {
        var sale=sales.record(new SaleInput("Rice","Mill",LocalDate.of(2020,1,1),BigDecimal.ONE,BigDecimal.TEN));
        mvc.perform(get("/sales/{id}/edit",sale.getId())).andExpect(status().isOk());
        mvc.perform(post("/sales/{id}/edit",sale.getId()).with(csrf()).param("crop","Rice").param("buyer","Mill").param("date","2020-01-01").param("quantityKg","2").param("pricePerKg","10")).andExpect(status().is3xxRedirection());
        assertEquals(new BigDecimal("20.00"),sales.find(sale.getId()).getRevenue());
    }
    @Test @WithMockUser(roles="VIEWER") void viewerCannotCorrect() throws Exception {
        mvc.perform(get("/sales/1/edit")).andExpect(status().isForbidden());
        mvc.perform(post("/sales/1/edit").with(csrf())).andExpect(status().isForbidden());
    }
}
