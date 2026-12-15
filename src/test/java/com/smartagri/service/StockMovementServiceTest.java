package com.smartagri.service;
import com.smartagri.model.InventoryItem;
import com.smartagri.model.StockMovement;
import com.smartagri.repo.InventoryWriteLock;
import com.smartagri.repo.StockMovementRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class StockMovementServiceTest {
    private final InventoryWriteLock inventory=mock(InventoryWriteLock.class);
    private final StockMovementRepository movements=mock(StockMovementRepository.class);
    private final StockMovementService service=new StockMovementService(inventory,movements);
    @Test void recordsBeforeAndAfter(){
        var item=new InventoryItem("Seed","Seeds",10,"kg",2);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        when(movements.save(any(StockMovement.class))).thenAnswer(call->call.getArgument(0));
        var movement=service.record(1L,-4,"Planting");
        assertEquals(6,item.getQuantity());assertEquals(10,movement.getQuantityBefore());assertEquals(6,movement.getQuantityAfter());
        assertEquals("Planting",movement.getReason());
    }
    @Test void invalidIssueDoesNotWrite(){
        var item=new InventoryItem("Seed","Seeds",2,"kg",1);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        assertThrows(IllegalArgumentException.class,()->service.record(1L,-3,"Planting"));
        assertEquals(2,item.getQuantity());verifyNoInteractions(movements);
    }
}
