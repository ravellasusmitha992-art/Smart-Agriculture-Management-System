package com.smartagri.controller;

import com.smartagri.service.HarvestLoss;
import com.smartagri.service.HarvestLossService;
import com.smartagri.service.ReportPeriod;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HarvestLossControllerTest {

    private final HarvestLossService service = mock(HarvestLossService.class);
    private final HarvestLossController controller = new HarvestLossController(service);

    @Test
    void returnsHarvestLossReportForRequestedPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        ReportPeriod period = new ReportPeriod(from, to);
        HarvestLoss.Result expected = new HarvestLoss.Result(List.of(), BigDecimal.ZERO, 0);
        when(service.report(period)).thenReturn(expected);

        HarvestLoss.Result actual = controller.report(from, to);

        assertSame(expected, actual);
        verify(service).report(period);
    }

    @Test
    void returnsEmptyReportWhenNoHarvestLossExists() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 31);
        HarvestLoss.Result empty = new HarvestLoss.Result(List.of(), BigDecimal.ZERO, 0);
        when(service.report(new ReportPeriod(from, to))).thenReturn(empty);

        HarvestLoss.Result actual = controller.report(from, to);

        assertTrue(actual.fields().isEmpty());
        assertEquals(BigDecimal.ZERO, actual.rejectedKg());
        assertEquals(0, actual.invalidRecords());
    }

    @Test
    void forwardsSingleDayDateRange() {
        LocalDate date = LocalDate.of(2026, 12, 16);
        ReportPeriod period = new ReportPeriod(date, date);
        HarvestLoss.Result expected = new HarvestLoss.Result(List.of(), BigDecimal.ZERO, 0);
        when(service.report(period)).thenReturn(expected);

        assertSame(expected, controller.report(date, date));

        verify(service).report(period);
    }

    @Test
    void preservesReportRowsAndTotals() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);
        HarvestLoss.Row row = new HarvestLoss.Row(
                "North Field", new BigDecimal("100.00"),
                new BigDecimal("5.00"), new BigDecimal("5.00"));
        HarvestLoss.Result expected = new HarvestLoss.Result(
                List.of(row), new BigDecimal("5.00"), 2);
        when(service.report(new ReportPeriod(from, to))).thenReturn(expected);

        HarvestLoss.Result actual = controller.report(from, to);

        assertEquals(List.of(row), actual.fields());
        assertEquals(new BigDecimal("5.00"), actual.rejectedKg());
        assertEquals(2, actual.invalidRecords());
    }

    @Test
    void propagatesServiceFailure() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        ReportPeriod period = new ReportPeriod(from, to);
        when(service.report(period)).thenThrow(new IllegalStateException("Report unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> controller.report(from, to));

        assertEquals("Report unavailable", exception.getMessage());
        verify(service).report(period);
    }
}
