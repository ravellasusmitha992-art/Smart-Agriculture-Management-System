package com.smartagri.controller;

import com.smartagri.model.Irrigation;
import com.smartagri.service.IrrigationService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IrrigationControllerTest {

    private final IrrigationService service = mock(IrrigationService.class);
    private final IrrigationController controller = new IrrigationController(service);

    @Test
    void listsIrrigationRecordsAndTotal() {
        List<Irrigation> records = List.of(mock(Irrigation.class));
        BigDecimal total = new BigDecimal("125.50");
        when(service.list()).thenReturn(records);
        when(service.total(records)).thenReturn(total);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.list(null, model);

        assertEquals("irrigation", result);
        assertSame(records, model.getAttribute("items"));
        assertEquals(total, model.getAttribute("total"));
        verify(service).list();
        verify(service).total(records);
    }

    @Test
    void loadsRecordForEditing() {
        Long id = 10L;
        Irrigation record = mock(Irrigation.class);
        List<Irrigation> records = List.of(record);
        when(service.list()).thenReturn(records);
        when(service.total(records)).thenReturn(BigDecimal.ZERO);
        when(service.get(id)).thenReturn(record);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.list(id, model);

        assertEquals("irrigation", result);
        assertSame(record, model.getAttribute("editing"));
        verify(service).get(id);
    }

    @Test
    void listsRecordsWithoutEditingWhenIdIsMissing() {
        when(service.list()).thenReturn(List.of());
        when(service.total(List.of())).thenReturn(BigDecimal.ZERO);
        ConcurrentModel model = new ConcurrentModel();

        controller.list(null, model);

        assertNull(model.getAttribute("editing"));
        assertEquals(List.of(), model.getAttribute("items"));
        verify(service, never()).get(anyLong());
    }

    @Test
    void savesNewIrrigationRecord() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        BigDecimal litres = new BigDecimal("80.50");

        String result = controller.save(null, "North Field", date, litres, 30);

        assertEquals("redirect:/irrigation", result);
        verify(service).save(null, "North Field", date, litres, 30);
    }

    @Test
    void updatesExistingIrrigationRecord() {
        Long id = 15L;
        LocalDate date = LocalDate.of(2026, 12, 12);
        BigDecimal litres = new BigDecimal("120.00");

        String result = controller.save(id, "South Field", date, litres, 45);

        assertEquals("redirect:/irrigation", result);
        verify(service).save(id, "South Field", date, litres, 45);
    }

    @Test
    void deletesIrrigationRecord() {
        Long id = 20L;

        String result = controller.delete(id);

        assertEquals("redirect:/irrigation", result);
        verify(service).delete(id);
    }

    @Test
    void propagatesSaveFailure() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        BigDecimal litres = new BigDecimal("50.00");
        when(service.save(null, "North Field", date, litres, 30))
                .thenThrow(new IllegalArgumentException("Invalid irrigation data"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.save(null, "North Field", date, litres, 30));

        assertEquals("Invalid irrigation data", exception.getMessage());
    }
}
