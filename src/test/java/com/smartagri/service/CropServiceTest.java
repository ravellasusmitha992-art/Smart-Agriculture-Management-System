package com.smartagri.service;
import com.smartagri.repo.CropRepository;
import com.smartagri.model.Crop;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CropServiceTest {
 private final CropRepository repository = mock(CropRepository.class);
 private final CropService service = new CropService(repository);
 @Test void rejectsInvalidInput() { assertThrows(IllegalArgumentException.class, () -> service.save(null, "Rice", "Invalid", "2026-01-01", "Growing", "Ravi")); verifyNoInteractions(repository); }
 @Test void savesValidInput() { when(repository.save(any(Crop.class))).thenAnswer(call -> call.getArgument(0)); assertNotNull(service.save(null, "Rice", "Rabi", "2026-01-01", "Growing", "Ravi")); verify(repository).save(any(Crop.class)); }
 @Test void missingEditDoesNotCreate() { assertThrows(java.util.NoSuchElementException.class, () -> service.save(99L, "Rice", "Rabi", "2026-01-01", "Growing", "Ravi")); verify(repository, never()).save(any()); }
}
