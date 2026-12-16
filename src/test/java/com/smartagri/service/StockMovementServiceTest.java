package com.smartagri.service;

import com.smartagri.model.InventoryItem;
import com.smartagri.model.StockMovement;
import com.smartagri.repo.InventoryWriteLock;
import com.smartagri.repo.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockMovementServiceTest {
    private final InventoryWriteLock inventory = mock(InventoryWriteLock.class);
    private final StockMovementRepository movements = mock(StockMovementRepository.class);
    private final StockMovementService service = new StockMovementService(inventory, movements);

    @Test void recordsBeforeAndAfter() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 2);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        when(movements.save(any(StockMovement.class))).thenAnswer(call -> call.getArgument(0));
        var movement = service.record(1L, -4, "Planting");
        assertEquals(6, item.getQuantity());
        assertEquals(10, movement.getQuantityBefore());
        assertEquals(6, movement.getQuantityAfter());
        assertEquals("Planting", movement.getReason());
    }

    @Test void invalidIssueDoesNotWrite() {
        var item = new InventoryItem("Seed", "Seeds", 2, "kg", 1);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        assertThrows(IllegalArgumentException.class, () -> service.record(1L, -3, "Planting"));
        assertEquals(2, item.getQuantity());
        verifyNoInteractions(movements);
    }

    @Test void rejectsBlankReason() {
        assertThrows(IllegalArgumentException.class, () -> service.record(1L, 2, "  "));
        verifyNoInteractions(inventory, movements);
    }

    @Test void missingInventoryItemThrowsException() {
        when(inventory.lockById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.record(99L, 2, "Restock"));
        verifyNoInteractions(movements);
    }

    @Test void recordsPositiveStockAdjustment() {
        var item = new InventoryItem("Seed", "Seeds", 5, "kg", 2);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        when(movements.save(any(StockMovement.class))).thenAnswer(call -> call.getArgument(0));
        var movement = service.record(1L, 7, "Restock");
        assertEquals(12, item.getQuantity());
        assertEquals(5, movement.getQuantityBefore());
        assertEquals(12, movement.getQuantityAfter());
        assertEquals(7, movement.getDelta());
    }

    @Test void rejectsZeroDeltaMovement() {
        var item = new InventoryItem("Seed", "Seeds", 5, "kg", 2);
        when(inventory.lockById(1L)).thenReturn(Optional.of(item));
        assertThrows(IllegalArgumentException.class, () -> service.record(1L, 0, "Stock verification"));
        assertEquals(5, item.getQuantity());
        verifyNoInteractions(movements);
    }

    @Test void returnsHistoryUsingRequestedPage() {
        Page<StockMovement> expected = new PageImpl<>(List.of());
        when(movements.findByItemIdOrderByRecordedAtDescIdDesc(1L, PageRequest.of(2, 25))).thenReturn(expected);
        assertSame(expected, service.history(1L, 2));
    }

    @Test void acceptsFirstHistoryPage() {
        Page<StockMovement> expected = new PageImpl<>(List.of());
        when(movements.findByItemIdOrderByRecordedAtDescIdDesc(1L, PageRequest.of(0, 25))).thenReturn(expected);
        assertSame(expected, service.history(1L, 0));
    }

    @Test void rejectsNegativeHistoryPage() {
        assertThrows(IllegalArgumentException.class, () -> service.history(1L, -1));
        verifyNoInteractions(movements);
    }

    @Test void rejectsHistoryPageAboveLimit() {
        assertThrows(IllegalArgumentException.class, () -> service.history(1L, 100001));
        verifyNoInteractions(movements);
    }

    @Test void acceptsMaximumHistoryPage() {
        Page<StockMovement> expected = new PageImpl<>(List.of());
        when(movements.findByItemIdOrderByRecordedAtDescIdDesc(1L, PageRequest.of(100000, 25))).thenReturn(expected);
        assertSame(expected, service.history(1L, 100000));
    }
}
