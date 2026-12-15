package com.smartagri.controller;
import com.smartagri.model.InventoryItem;
import com.smartagri.repo.InventoryRepository;
import com.smartagri.repo.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.domain.PageRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:stockmovementtest", "spring.jpa.hibernate.ddl-auto=create-drop", "spring.profiles.active=default", "app.demo-data=false"})
@AutoConfigureMockMvc
class StockMovementIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired InventoryRepository inventory;
    @Autowired StockMovementRepository movements;
    @Test @WithMockUser(roles="ADMIN") void updatesQuantityAndPersistsHistory() throws Exception {
        long id=inventory.save(new InventoryItem("Wheat seed","Seeds",20,"kg",5)).getId();
        mvc.perform(post("/inventory/{id}/movements",id).with(csrf()).param("delta","-7").param("reason","Sowing")).andExpect(status().is3xxRedirection());
        assertEquals(13,inventory.findById(id).orElseThrow().getQuantity());
        var entries=movements.findByItemIdOrderByRecordedAtDescIdDesc(id,PageRequest.of(0,25));
        assertEquals(1,entries.getTotalElements());assertEquals(20,entries.getContent().get(0).getQuantityBefore());
        mvc.perform(post("/inventory/{id}/movements",id).with(csrf()).param("delta","-14").param("reason","Excess issue")).andExpect(status().isBadRequest());
        assertEquals(13,inventory.findById(id).orElseThrow().getQuantity());
        assertEquals(1,movements.findByItemIdOrderByRecordedAtDescIdDesc(id,PageRequest.of(0,25)).getTotalElements());
        mvc.perform(get("/inventory/{id}/movements",id)).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="VIEWER") void viewerCannotAdjustStock() throws Exception {
        mvc.perform(post("/inventory/1/movements").with(csrf()).param("delta","1").param("reason","Receipt")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="ADMIN") void csrfRequired() throws Exception {
        mvc.perform(post("/inventory/1/movements").param("delta","1").param("reason","Receipt")).andExpect(status().isForbidden());
    }
}
