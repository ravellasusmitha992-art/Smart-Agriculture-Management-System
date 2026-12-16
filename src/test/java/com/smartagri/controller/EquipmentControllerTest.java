package com.smartagri.controller;

import com.smartagri.model.FarmEquipment;
import com.smartagri.service.EquipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.ui.ConcurrentModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipmentControllerTest {
    private final EquipmentService equipment = mock(EquipmentService.class);
    private final EquipmentController controller = new EquipmentController(equipment);

    @Test void displaysEquipmentPage() {
        var rows = List.<FarmEquipment>of();
        when(equipment.list(null)).thenReturn(rows);
        Model model = new ConcurrentModel();

        assertEquals("equipment", controller.page(null, null, model));
        assertSame(rows, model.getAttribute("rows"));
        assertArrayEquals(FarmEquipment.Status.values(), (Object[]) model.getAttribute("statuses"));
        assertNull(model.getAttribute("selected"));
        assertNull(model.getAttribute("editing"));
    }

    @Test void filtersEquipmentByStatus() {
        var status = FarmEquipment.Status.AVAILABLE;
        var rows = List.<FarmEquipment>of();
        when(equipment.list(status)).thenReturn(rows);
        Model model = new ConcurrentModel();

        assertEquals("equipment", controller.page(status, null, model));
        assertSame(rows, model.getAttribute("rows"));
        assertEquals(status, model.getAttribute("selected"));
        verify(equipment).list(status);
    }

    @Test void loadsEquipmentForEditing() {
        var item = mock(FarmEquipment.class);
        when(equipment.list(null)).thenReturn(List.<FarmEquipment>of());
        when(equipment.find(7L)).thenReturn(item);
        Model model = new ConcurrentModel();

        assertEquals("equipment", controller.page(null, 7L, model));
        assertSame(item, model.getAttribute("editing"));
        verify(equipment).find(7L);
    }

    @Test void returnsEquipmentApiList() {
        var rows = List.<FarmEquipment>of();
        when(equipment.list(null)).thenReturn(rows);

        assertSame(rows, controller.api(null));
    }

    @Test void filtersEquipmentApiByStatus() {
        var status = FarmEquipment.Status.IN_USE;
        var rows = List.<FarmEquipment>of();
        when(equipment.list(status)).thenReturn(rows);

        assertSame(rows, controller.api(status));
        verify(equipment).list(status);
    }

    @Test void savesNewEquipmentAndRedirects() {
        assertEquals("redirect:/equipment",
                controller.save(null, "TR-01", "Tractor", "North Field", FarmEquipment.Status.AVAILABLE));
        verify(equipment).save(null, "TR-01", "Tractor", "North Field", FarmEquipment.Status.AVAILABLE);
    }

    @Test void updatesExistingEquipmentAndRedirects() {
        assertEquals("redirect:/equipment",
                controller.save(5L, "TR-01", "Tractor Updated", "South Field", FarmEquipment.Status.IN_USE));
        verify(equipment).save(5L, "TR-01", "Tractor Updated", "South Field", FarmEquipment.Status.IN_USE);
    }

    @Test void propagatesSaveFailure() {
        doThrow(new IllegalArgumentException("Invalid asset code"))
                .when(equipment).save(null, "", "Tractor", "", FarmEquipment.Status.AVAILABLE);

        assertThrows(IllegalArgumentException.class,
                () -> controller.save(null, "", "Tractor", "", FarmEquipment.Status.AVAILABLE));
    }
}
