package com.smartagri.service;
import com.smartagri.repo.FarmerRepository;
import com.smartagri.model.Farmer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class FarmerServiceTest {
 private final FarmerRepository repository = mock(FarmerRepository.class);
 private final FarmerService service = new FarmerService(repository);
 @Test void rejectsInvalidInput() { assertThrows(IllegalArgumentException.class, () -> service.save(null, " ", "123", "Guntur", "2 acres", "a@b.in")); verifyNoInteractions(repository); }
 @Test void savesValidInput() { when(repository.save(any(Farmer.class))).thenAnswer(call -> call.getArgument(0)); assertNotNull(service.save(null, "Ravi", "123", "Guntur", "2 acres", "a@b.in")); verify(repository).save(any(Farmer.class)); }
 @Test void missingEditDoesNotCreate() { assertThrows(java.util.NoSuchElementException.class, () -> service.save(99L, "Ravi", "123", "Guntur", "2 acres", "a@b.in")); verify(repository, never()).save(any()); }
}
