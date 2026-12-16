package com.smartagri.service;

import com.smartagri.model.InventoryItem;
import com.smartagri.repo.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryExposureServiceTest {

    @Mock
    private InventoryRepository repository;

    @InjectMocks
    private InventoryExposureService service;

    @Test
    void reportMapsInventoryAndAggregatesShortagesByUnit() {
        when(repository.findAll()).thenReturn(List.of(
            new InventoryItem("Seeds", "Agriculture", 2, "kg", 10),
            new InventoryItem("Fertilizer", "Agriculture", 5, "KG", 12),
            new InventoryItem("Oil", "Supplies", 1, "L", 3),
            new InventoryItem("Tools", "Equipment", 4, "pcs", 4)
        ));

        InventoryExposure.Result result = service.report();

        assertEquals(3, result.shortages().size());
        assertEquals(0, result.invalidRecords());

        InventoryExposure.UnitTotal kg = result.units().stream()
            .filter(unit -> unit.unit().equalsIgnoreCase("kg"))
            .findFirst().orElseThrow();

        assertEquals(15L, kg.deficit());
        assertEquals(2, kg.items());

        assertTrue(result.shortages().stream()
            .anyMatch(shortage -> shortage.item().equals("Seeds")
                && shortage.deficit() == 8));

        verify(repository).findAll();
    }

    @Test
    void reportCountsInvalidRecordsAndHandlesEmptyInventory() {
        when(repository.findAll()).thenReturn(List.of(
            new InventoryItem("Missing quantity", "Seeds", null, "kg", 5),
            new InventoryItem("Missing unit", "Tools", 2, " ", 5),
            new InventoryItem("Negative stock", "Fertilizer", -1, "kg", 5)
        ));

        InventoryExposure.Result result = service.report();

        assertTrue(result.shortages().isEmpty());
        assertTrue(result.units().isEmpty());
        assertEquals(3, result.invalidRecords());

        verify(repository).findAll();
    }

    @Test
    void reportReturnsEmptyResultWhenRepositoryHasNoItems() {
        when(repository.findAll()).thenReturn(List.of());

        InventoryExposure.Result result = service.report();

        assertTrue(result.shortages().isEmpty());
        assertTrue(result.units().isEmpty());
        assertEquals(0, result.invalidRecords());
    }
}
