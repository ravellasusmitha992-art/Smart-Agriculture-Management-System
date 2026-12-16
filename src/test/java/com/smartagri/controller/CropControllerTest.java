package com.smartagri.controller;

import com.smartagri.model.Crop;
import com.smartagri.service.CropService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.ui.ConcurrentModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CropControllerTest {
    private final CropService service = mock(CropService.class);
    private final CropController controller = new CropController(service);

    @Test void listsCrops() {
        var crops = List.<Crop>of();
        Model model = new ConcurrentModel();
        when(service.list()).thenReturn(crops);

        assertEquals("crops", controller.list(null, model));
        assertSame(crops, model.getAttribute("items"));
        assertNull(model.getAttribute("editing"));
    }

    @Test void loadsCropForEditing() {
        Model model = new ConcurrentModel();
        Crop crop = mock(Crop.class);
        when(service.list()).thenReturn(List.<Crop>of());
        when(service.get(7L)).thenReturn(crop);

        assertEquals("crops", controller.list(7L, model));
        verify(service).get(7L);
        assertSame(crop, model.getAttribute("editing"));
    }

    @Test void savesNewCropAndRedirects() {
        assertEquals("redirect:/crops",
                controller.save(null, "Rice", "Kharif", "2026-06-15", "PLANNED", "Ravi"));
        verify(service).save(null, "Rice", "Kharif", "2026-06-15", "PLANNED", "Ravi");
    }

    @Test void updatesExistingCropAndRedirects() {
        assertEquals("redirect:/crops",
                controller.save(5L, "Rice", "Kharif", "2026-06-15", "PLANNED", "Ravi"));
        verify(service).save(5L, "Rice", "Kharif", "2026-06-15", "PLANNED", "Ravi");
    }

    @Test void deletesCropAndRedirects() {
        assertEquals("redirect:/crops", controller.delete(9L));
        verify(service).delete(9L);
    }

    @Test void propagatesSaveFailure() {
        doThrow(new IllegalArgumentException("Invalid crop"))
                .when(service).save(null, "", "Kharif", "2026-06-15", "PLANNED", "Ravi");

        assertThrows(IllegalArgumentException.class,
                () -> controller.save(null, "", "Kharif", "2026-06-15", "PLANNED", "Ravi"));
    }
}
