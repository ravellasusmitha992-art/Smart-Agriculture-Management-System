package com.smartagri.controller;

import com.smartagri.service.ReportPeriod;
import com.smartagri.service.WaterReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WaterReportControllerTest {

    @Mock
    private WaterReportService service;

    @InjectMocks
    private WaterReportController controller;

    @Test
    void apiUsesCurrentMonthWhenDatesAreMissing() {
        LocalDate today = LocalDate.now();

        controller.api(null, null);

        ArgumentCaptor<ReportPeriod> captor =
                ArgumentCaptor.forClass(ReportPeriod.class);
        verify(service).report(captor.capture());

        assertEquals(today.withDayOfMonth(1), captor.getValue().from());
        assertEquals(today, captor.getValue().to());
    }

    @Test
    void apiUsesProvidedDateRange() {
        LocalDate from = LocalDate.of(2026, 1, 10);
        LocalDate to = LocalDate.of(2026, 1, 20);

        controller.api(from, to);

        ArgumentCaptor<ReportPeriod> captor =
                ArgumentCaptor.forClass(ReportPeriod.class);
        verify(service).report(captor.capture());

        assertEquals(from, captor.getValue().from());
        assertEquals(to, captor.getValue().to());
    }

    @Test
    void pageReturnsWaterReportViewAndAddsReportToModel() {
        LocalDate from = LocalDate.of(2026, 2, 1);
        LocalDate to = LocalDate.of(2026, 2, 15);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.page(from, to, model);

        assertEquals("water-report", view);
        assertTrue(model.containsAttribute("report"));
        verify(service).report(new ReportPeriod(from, to));
    }

    @Test
    void pageUsesDefaultDatesWhenDatesAreMissing() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.page(null, null, model);

        assertEquals("water-report", view);
        assertTrue(model.containsAttribute("report"));

        LocalDate today = LocalDate.now();
        verify(service).report(
                new ReportPeriod(today.withDayOfMonth(1), today)
        );
    }
}
