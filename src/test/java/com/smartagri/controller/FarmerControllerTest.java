package com.smartagri.controller;

import com.smartagri.service.FarmerService;
import com.smartagri.model.Farmer;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.ui.ConcurrentModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmerControllerTest {
    private final FarmerService service = mock(FarmerService.class);
    private final FarmerController controller = new FarmerController(service);

    @Test void listsFarmers() {
        var farmers = List.<Farmer>of();
        Model model = new ConcurrentModel();
        when(service.list()).thenReturn(farmers);

        assertEquals("farmers", controller.list(null, model));
        assertSame(farmers, model.getAttribute("items"));
        assertNull(model.getAttribute("editing"));
    }

    @Test void loadsFarmerForEditing() {
        Model model = new ConcurrentModel();
        Farmer farmer = mock(Farmer.class);
        when(service.list()).thenReturn(List.<Farmer>of());
        when(service.get(7L)).thenReturn(farmer);

        assertEquals("farmers", controller.list(7L, model));
        verify(service).get(7L);
        assertSame(farmer, model.getAttribute("editing"));
    }

    @Test void savesNewFarmerAndRedirects() {
        assertEquals("redirect:/farmers",
                controller.save(null, "Ravi", "9876543210", "Guntur", "2", "ravi@example.com"));
        verify(service).save(null, "Ravi", "9876543210", "Guntur", "2", "ravi@example.com");
    }

    @Test void updatesExistingFarmerAndRedirects() {
        assertEquals("redirect:/farmers",
                controller.save(5L, "Ravi", "9876543210", "Guntur", "2", "ravi@example.com"));
        verify(service).save(5L, "Ravi", "9876543210", "Guntur", "2", "ravi@example.com");
    }

    @Test void deletesFarmerAndRedirects() {
        assertEquals("redirect:/farmers", controller.delete(9L));
        verify(service).delete(9L);
    }

    @Test void propagatesSaveFailure() {
        doThrow(new IllegalArgumentException("Invalid farmer"))
                .when(service).save(null, "", "9876543210", "Guntur", "2", "ravi@example.com");

        assertThrows(IllegalArgumentException.class,
                () -> controller.save(null, "", "9876543210", "Guntur", "2", "ravi@example.com"));
    }
}



