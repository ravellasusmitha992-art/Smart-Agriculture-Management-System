package com.smartagri.controller;

import com.smartagri.model.FarmSale;
import com.smartagri.service.FarmSaleService;
import com.smartagri.service.ReportPeriod;
import com.smartagri.service.SaleInput;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmSaleControllerTest {

    private final FarmSaleService service = mock(FarmSaleService.class);
    private final FarmSaleController controller = new FarmSaleController(service);

    @Test
    void displaysSalesPageWithDefaultPeriod() {
        LocalDate today = LocalDate.now();
        ReportPeriod expected = new ReportPeriod(today.withDayOfMonth(1), today);
        List<FarmSale> records = List.of(mock(FarmSale.class));
        when(service.list(expected)).thenReturn(records);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(null, null, model);

        assertEquals("sales", result);
        assertEquals(expected, model.getAttribute("period"));
        assertSame(records, model.getAttribute("rows"));
        verify(service).list(expected);
    }

    @Test
    void displaysSalesPageWithCustomPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        ReportPeriod expected = new ReportPeriod(from, to);
        when(service.list(expected)).thenReturn(List.of());
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(from, to, model);

        assertEquals("sales", result);
        assertEquals(expected, model.getAttribute("period"));
        verify(service).list(expected);
    }

    @Test
    void returnsSalesFromApi() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 10);
        ReportPeriod expected = new ReportPeriod(from, to);
        List<FarmSale> records = List.of(mock(FarmSale.class));
        when(service.list(expected)).thenReturn(records);

        List<FarmSale> result = controller.api(from, to);

        assertSame(records, result);
        verify(service).list(expected);
    }

    @Test
    void returnsApiResultsForDefaultPeriod() {
        LocalDate today = LocalDate.now();
        ReportPeriod expected = new ReportPeriod(today.withDayOfMonth(1), today);
        when(service.list(expected)).thenReturn(List.of());

        List<FarmSale> result = controller.api(null, null);

        assertTrue(result.isEmpty());
        verify(service).list(expected);
    }

    @Test
    void recordsSaleAndRedirectsToSelectedDate() {
        LocalDate date = LocalDate.of(2026, 12, 12);

        String result = controller.save(
                "Rice", "Local Buyer", date,
                new BigDecimal("250.00"), new BigDecimal("32.50")
        );

        assertEquals("redirect:/sales?from=2026-12-12&to=2026-12-12", result);
        verify(service).record(any(SaleInput.class));
    }

    @Test
    void propagatesSaleRecordingFailure() {
        LocalDate date = LocalDate.of(2026, 12, 12);
        doThrow(new IllegalArgumentException("Invalid sale"))
                .when(service).record(any(SaleInput.class));

        assertThrows(IllegalArgumentException.class, () ->
                controller.save("Rice", "Buyer", date,
                        BigDecimal.ONE, BigDecimal.TEN));
    }

    @Test
    void deletesSaleAndRedirects() {
        String result = controller.delete(15L);

        assertEquals("redirect:/sales", result);
        verify(service).delete(15L);
    }

    @Test
    void propagatesDeleteFailure() {
        doThrow(new IllegalArgumentException("Sale not found"))
                .when(service).delete(99L);

        assertThrows(IllegalArgumentException.class,
                () -> controller.delete(99L));
    }
}
