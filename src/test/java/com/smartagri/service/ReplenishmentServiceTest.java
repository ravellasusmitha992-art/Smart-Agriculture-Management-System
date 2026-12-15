package com.smartagri.service;
import com.smartagri.model.InventoryItem;
import com.smartagri.repo.InventoryRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ReplenishmentServiceTest {
    @Test void excludesHealthyAndInvalidRows() {
        var repository=mock(InventoryRepository.class);
        var low=new InventoryItem("Seeds","Seeds",2,"kg",10);
        var healthy=new InventoryItem("Urea","Fertilizer",20,"kg",10);
        var invalid=new InventoryItem("Legacy","Other",null,"kg",10);
        when(repository.findAll()).thenReturn(List.of(low,healthy,invalid));
        var lines=new ReplenishmentService(repository).plan(20);
        assertEquals(1,lines.size()); assertEquals(10,lines.get(0).suggestedOrder());
    }
}
