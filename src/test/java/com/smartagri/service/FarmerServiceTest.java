package com.smartagri.service;

import com.smartagri.model.Farmer;
import com.smartagri.repo.FarmerRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmerServiceTest {
    private final FarmerRepository repository = mock(FarmerRepository.class);
    private final FarmerService service = new FarmerService(repository);

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null, " ", "123", "Guntur", "2 acres", "a@b.in"));
        verifyNoInteractions(repository);
    }

    @Test
    void savesValidInput() {
        when(repository.save(any(Farmer.class))).thenAnswer(call -> call.getArgument(0));
        assertNotNull(service.save(null, "Ravi", "123", "Guntur", "2 acres", "a@b.in"));
        verify(repository).save(any(Farmer.class));
    }

    @Test
    void missingEditDoesNotCreate() {
        assertThrows(java.util.NoSuchElementException.class,
                () -> service.save(99L, "Ravi", "123", "Guntur", "2 acres", "a@b.in"));
        verify(repository, never()).save(any());
    }

    @Test
    void listsAllFarmers() {
        List<Farmer> farmers = List.of(
                new Farmer("Ravi", "123", "Guntur", "2 acres", "ravi@example.com"),
                new Farmer("Sita", "456", "Tenali", "3 acres", "sita@example.com")
        );
        when(repository.findAll()).thenReturn(farmers);

        assertSame(farmers, service.list());
        verify(repository).findAll();
    }

    @Test
    void returnsFarmerById() {
        Farmer farmer = new Farmer("Ravi", "123", "Guntur", "2 acres", "ravi@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(farmer));

        assertSame(farmer, service.get(1L));
        verify(repository).findById(1L);
    }

    @Test
    void deletesExistingFarmer() {
        Farmer farmer = new Farmer("Ravi", "123", "Guntur", "2 acres", "ravi@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(farmer));

        service.delete(1L);

        verify(repository).findById(1L);
        verify(repository).delete(farmer);
    }

    @Test
    void updatesExistingFarmer() {
        Farmer existing = new Farmer("Old Name", "111", "Guntur", "1 acre", "old@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Farmer.class))).thenAnswer(call -> call.getArgument(0));

        Farmer updated = service.save(
                1L, "New Name", "222", "Tenali", "3 acres", "new@example.com"
        );

        assertSame(existing, updated);
        assertEquals("New Name", updated.getName());
        assertEquals("222", updated.getPhone());
        assertEquals("Tenali", updated.getVillage());
        assertEquals("3 acres", updated.getLandSize());
        assertEquals("new@example.com", updated.getEmail());
        verify(repository).save(existing);
    }
}
