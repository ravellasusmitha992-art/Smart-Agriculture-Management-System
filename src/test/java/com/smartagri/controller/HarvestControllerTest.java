package com.smartagri.controller;

import com.smartagri.model.Harvest;
import com.smartagri.service.HarvestService;
import com.smartagri.service.ReportPeriod;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HarvestControllerTest {

    private final HarvestService service = mock(HarvestService.class);
    private final HarvestController controller = new HarvestController(service);

    private HarvestService.Register emptyRegister() {
        return new HarvestService.Register(List.of(), BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Test
    void displaysHarvestPageWithDefaultPeriod() {
        LocalDate today = LocalDate.now();
        ReportPeriod period = new ReportPeriod(today.withDayOfMonth(1), today);
        HarvestService.Register register = emptyRegister();
        when(service.register(period)).thenReturn(register);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(null, null, null, model);

        assertEquals("harvests", result);
        assertEquals(period, model.getAttribute("period"));
        assertSame(register, model.getAttribute("register"));
        verify(service).register(period);
    }

    @Test
    void displaysHarvestPageWithCustomPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        ReportPeriod period = new ReportPeriod(from, to);
        when(service.register(period)).thenReturn(emptyRegister());
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(from, to, null, model);

        assertEquals("harvests", result);
        assertEquals(period, model.getAttribute("period"));
        verify(service).register(period);
    }

    @Test
    void loadsHarvestForEditing() {
        LocalDate today = LocalDate.now();
        ReportPeriod period = new ReportPeriod(today.withDayOfMonth(1), today);
        Harvest harvest = mock(Harvest.class);
        when(service.register(period)).thenReturn(emptyRegister());
        when(service.get(12L)).thenReturn(harvest);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(null, null, 12L, model);

        assertEquals("harvests", result);
        assertSame(harvest, model.getAttribute("editing"));
        verify(service).get(12L);
    }

    @Test
    void returnsHarvestRegisterFromApi() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 10);
        ReportPeriod period = new ReportPeriod(from, to);
        HarvestService.Register register = emptyRegister();
        when(service.register(period)).thenReturn(register);

        HarvestService.Register result = controller.api(from, to);

        assertSame(register, result);
        verify(service).register(period);
    }

    @Test
    void recordsNewHarvestAndRedirectsToDate() {
        LocalDate date = LocalDate.of(2026, 12, 10);

        String result = controller.record(
                null, "Rice", "North Field", date,
                new BigDecimal("500.00"), new BigDecimal("20.00")
        );

        assertEquals("redirect:/harvests?from=2026-12-10&to=2026-12-10", result);
        verify(service).save(null, "Rice", "North Field", date,
                new BigDecimal("500.00"), new BigDecimal("20.00"));
    }

    @Test
    void updatesExistingHarvestAndRedirectsToDate() {
        LocalDate date = LocalDate.of(2026, 12, 11);

        String result = controller.record(
                8L, "Wheat", "South Field", date,
                new BigDecimal("350.00"), new BigDecimal("15.00")
        );

        assertEquals("redirect:/harvests?from=2026-12-11&to=2026-12-11", result);
        verify(service).save(8L, "Wheat", "South Field", date,
                new BigDecimal("350.00"), new BigDecimal("15.00"));
    }

    @Test
    void deletesHarvestAndRedirectsToDeletedHarvestDate() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        when(service.delete(15L)).thenReturn(date);

        String result = controller.delete(15L);

        assertEquals("redirect:/harvests?from=2026-12-09&to=2026-12-09", result);
        verify(service).delete(15L);
    }

    @Test
    void propagatesHarvestSaveFailure() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        doThrow(new IllegalArgumentException("Invalid harvest"))
                .when(service).save(eq(null), eq("Rice"), eq("Field"), eq(date),
                        any(BigDecimal.class), any(BigDecimal.class));

        assertThrows(IllegalArgumentException.class, () ->
                controller.record(null, "Rice", "Field", date,
                        BigDecimal.TEN, BigDecimal.ONE));
    }
}
