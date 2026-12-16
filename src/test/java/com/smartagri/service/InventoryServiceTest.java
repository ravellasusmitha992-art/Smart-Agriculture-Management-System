package com.smartagri.service;

import com.smartagri.model.InventoryItem;
import com.smartagri.model.StockMovement;
import com.smartagri.repo.InventoryRepository;
import com.smartagri.repo.InventoryWriteLock;
import com.smartagri.repo.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryServiceTest {
    private final InventoryRepository repository = mock(InventoryRepository.class);
    private final InventoryWriteLock lock = mock(InventoryWriteLock.class);
    private final StockMovementRepository movements = mock(StockMovementRepository.class);
    private final InventoryService service = new InventoryService(repository, lock, movements);

    @Test void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> service.save(null, "Seed", "Seeds", -1, "kg", 5));
        verifyNoInteractions(repository);
    }

    @Test void savesValidInput() {
        when(repository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0));
        assertNotNull(service.save(null, "Seed", "Seeds", 10, "kg", 5));
        verify(repository).save(any(InventoryItem.class));
    }

    @Test void correctionRecordsDifference() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 5);
        when(lock.lockById(7L)).thenReturn(Optional.of(item));
        service.save(7L, "Seed", "Seeds", 8, "kg", 5);
        var capture = ArgumentCaptor.forClass(StockMovement.class);
        verify(movements).save(capture.capture());
        assertEquals(-2, capture.getValue().getDelta());
        assertEquals(10, capture.getValue().getQuantityBefore());
        assertEquals(8, item.getQuantity());
    }

    @Test void preventsUnitChangeWithStock() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 5);
        when(lock.lockById(7L)).thenReturn(Optional.of(item));
        assertThrows(IllegalArgumentException.class, () -> service.save(7L, "Seed", "Seeds", 10, "bags", 5));
        verifyNoInteractions(movements);
        assertEquals("kg", item.getUnit());
    }

    @Test void missingEditDoesNotCreate() {
        assertThrows(java.util.NoSuchElementException.class, () -> service.save(99L, "Seed", "Seeds", 10, "kg", 5));
        verify(repository, never()).save(any());
    }

    @Test void listsInventoryItems() {
        var items = List.of(new InventoryItem("Seed", "Seeds", 10, "kg", 5));
        when(repository.findAll()).thenReturn(items);
        assertEquals(items, service.list());
    }

    @Test void getsInventoryItem() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 5);
        when(repository.findById(1L)).thenReturn(Optional.of(item));
        assertSame(item, service.get(1L));
    }

    @Test void missingGetThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.get(99L));
    }

    @Test void deletesInventoryItem() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 5);
        when(lock.lockById(1L)).thenReturn(Optional.of(item));
        service.delete(1L);
        verify(repository).delete(item);
    }

    @Test void missingDeleteThrowsException() {
        when(lock.lockById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.delete(99L));
        verify(repository, never()).delete(any());
    }

    @Test void sameQuantityDoesNotRecordMovement() {
        var item = new InventoryItem("Seed", "Seeds", 10, "kg", 5);
        when(lock.lockById(1L)).thenReturn(Optional.of(item));
        service.save(1L, "Seed", "Seeds", 10, "kg", 5);
        verifyNoInteractions(movements);
    }

    @Test void allowsUnitChangeWhenStockIsZero() {
        var item = new InventoryItem("Seed", "Seeds", 0, "kg", 5);
        when(lock.lockById(1L)).thenReturn(Optional.of(item));
        when(repository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0));
        service.save(1L, "Seed", "Seeds", 0, "bags", 5);
        assertEquals("bags", item.getUnit());
        verifyNoInteractions(movements);
    }
}
