package com.smartagri.service;
import com.smartagri.repo.InventoryRepository;
import com.smartagri.repo.InventoryWriteLock;
import com.smartagri.repo.StockMovementRepository;
import com.smartagri.model.StockMovement;
import org.mockito.ArgumentCaptor;
import java.util.Optional;
import com.smartagri.model.InventoryItem;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class InventoryServiceTest {
 private final InventoryRepository repository = mock(InventoryRepository.class);
 private final InventoryWriteLock lock = mock(InventoryWriteLock.class);
 private final StockMovementRepository movements = mock(StockMovementRepository.class);
 private final InventoryService service = new InventoryService(repository, lock, movements);
 @Test void rejectsInvalidInput() { assertThrows(IllegalArgumentException.class, () -> service.save(null, "Seed", "Seeds", -1, "kg", 5)); verifyNoInteractions(repository); }
 @Test void savesValidInput() { when(repository.save(any(InventoryItem.class))).thenAnswer(call -> call.getArgument(0)); assertNotNull(service.save(null, "Seed", "Seeds", 10, "kg", 5)); verify(repository).save(any(InventoryItem.class)); }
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
  assertThrows(IllegalArgumentException.class, () -> service.save(7L,"Seed","Seeds",10,"bags",5));
  verifyNoInteractions(movements);
  assertEquals("kg", item.getUnit());
 }
 @Test void missingEditDoesNotCreate() { assertThrows(java.util.NoSuchElementException.class, () -> service.save(99L, "Seed", "Seeds", 10, "kg", 5)); verify(repository, never()).save(any()); }
}
