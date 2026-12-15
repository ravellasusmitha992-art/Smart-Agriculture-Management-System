package com.smartagri.service;
import com.smartagri.repo.FarmTaskRepository;
import com.smartagri.model.FarmTask;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TaskServiceTest {
 private final FarmTaskRepository repository = mock(FarmTaskRepository.class);
 private final TaskService service = new TaskService(repository);
 @Test void rejectsInvalidInput() { assertThrows(IllegalArgumentException.class, () -> service.save(null, "Inspect", "Ravi", "2026-02-30", "High", "Pending")); verifyNoInteractions(repository); }
 @Test void savesValidInput() { when(repository.save(any(FarmTask.class))).thenAnswer(call -> call.getArgument(0)); assertNotNull(service.save(null, "Inspect", "Ravi", "2026-12-01", "High", "Pending")); verify(repository).save(any(FarmTask.class)); }
 @Test void missingEditDoesNotCreate() { assertThrows(java.util.NoSuchElementException.class, () -> service.save(99L, "Inspect", "Ravi", "2026-12-01", "High", "Pending")); verify(repository, never()).save(any()); }
}
