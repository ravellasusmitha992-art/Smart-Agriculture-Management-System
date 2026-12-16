package com.smartagri.service;

import com.smartagri.model.Crop;
import com.smartagri.repo.CropRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CropPipelineServiceTest {

    @Mock
    private CropRepository repository;

    @InjectMocks
    private CropPipelineService service;

    @Test
    void reportMapsCropRecordsAndGroupsBySeason() {
        when(repository.findAll()).thenReturn(List.of(
            new Crop("Rice", "Rabi", "2025-01-01", "Growing", "Ravi"),
            new Crop("Wheat", "Rabi", "2025-01-10", "Harvested", "Ravi"),
            new Crop("Cotton", "Kharif", "2025-06-01", "Planned", "Raju"),
            new Crop("Maize", "Kharif", "", "Unknown", "Raju")
        ));

        CropPipeline.Result result = service.report();

        assertEquals(4, result.total());
        assertEquals(2, result.seasons().size());

        CropPipeline.Row kharif = result.seasons().get(0);
        assertEquals("Kharif", kharif.season());
        assertEquals(1, kharif.planned());
        assertEquals(1, kharif.other());
        assertEquals(1, kharif.missingDate());

        CropPipeline.Row rabi = result.seasons().get(1);
        assertEquals("Rabi", rabi.season());
        assertEquals(1, rabi.growing());
        assertEquals(1, rabi.harvested());

        verify(repository).findAll();
    }

    @Test
    void reportReturnsEmptyResultWhenNoCropsExist() {
        when(repository.findAll()).thenReturn(List.of());

        CropPipeline.Result result = service.report();

        assertEquals(0, result.total());
        assertTrue(result.seasons().isEmpty());
        verify(repository).findAll();
    }
}
