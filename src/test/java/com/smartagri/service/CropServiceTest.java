package com.smartagri.service;

import com.smartagri.repo.CropRepository;
import com.smartagri.model.Crop;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CropServiceTest {
    private final CropRepository repository = mock(CropRepository.class);
    private final CropService service = new CropService(repository);

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null, "Rice", "Invalid", "2026-01-01", "Growing", "Ravi"));
        verifyNoInteractions(repository);
    }

    @Test
    void savesValidInput() {
        when(repository.save(any(Crop.class))).thenAnswer(call -> call.getArgument(0));
        assertNotNull(service.save(null, "Rice", "Rabi", "2026-01-01", "Growing", "Ravi"));
        verify(repository).save(any(Crop.class));
    }

    @Test
    void missingEditDoesNotCreate() {
        assertThrows(java.util.NoSuchElementException.class,
                () -> service.save(99L, "Rice", "Rabi", "2026-01-01", "Growing", "Ravi"));
        verify(repository, never()).save(any());
    }

    @Test
    void listsAllCrops() {
        List<Crop> crops = List.of(
                new Crop("Rice", "Rabi", "2026-01-01", "Growing", "Ravi"),
                new Crop("Wheat", "Kharif", "2026-02-01", "Planned", "Sita")
        );
        when(repository.findAll()).thenReturn(crops);

        assertSame(crops, service.list());
        verify(repository).findAll();
    }

    @Test
    void getsCropById() {
        Crop crop = new Crop("Rice", "Rabi", "2026-01-01", "Growing", "Ravi");
        when(repository.findById(1L)).thenReturn(Optional.of(crop));

        assertSame(crop, service.get(1L));
        verify(repository).findById(1L);
    }

    @Test
    void deletesExistingCrop() {
        Crop crop = new Crop("Rice", "Rabi", "2026-01-01", "Growing", "Ravi");
        when(repository.findById(1L)).thenReturn(Optional.of(crop));

        service.delete(1L);

        verify(repository).delete(crop);
    }

    @Test
    void updatesExistingCrop() {
        Crop existing = new Crop("Old Crop", "Kharif", "2026-01-01", "Planned", "Ravi");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Crop.class))).thenAnswer(call -> call.getArgument(0));

        Crop updated = service.save(
                1L, "Rice", "Rabi", "2026-02-01", "Growing", "Sita"
        );

        assertSame(existing, updated);
        assertEquals("Rice", updated.getName());
        assertEquals("Rabi", updated.getSeason());
        assertEquals("2026-02-01", updated.getSowingDate());
        assertEquals("Growing", updated.getStatus());
        assertEquals("Sita", updated.getFarmerName());
        verify(repository).save(existing);
    }
}
