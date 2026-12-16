package com.smartagri.service;

import com.smartagri.model.Irrigation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WaterReportServiceTest {

    @Test
    void readsOnlySelectedPeriod() {
        var service = mock(IrrigationService.class);
        var day = LocalDate.of(2024, 1, 1);
        var row = reading("A", "20", 10);

        when(service.between(day, day)).thenReturn(List.of(row));

        var report = new WaterReportService(service)
                .report(new ReportPeriod(day, day));

        assertEquals(new BigDecimal("20"), report.totalLitres());
        assertEquals(new BigDecimal("2.00"),
                report.fields().get(0).litresPerMinute());
        verify(service).between(day, day);
    }

    @Test
    void returnsZeroTotalWhenNoReadingsExist() {
        var service = mock(IrrigationService.class);
        var day = LocalDate.of(2024, 1, 1);

        when(service.between(day, day)).thenReturn(List.of());

        var report = new WaterReportService(service)
                .report(new ReportPeriod(day, day));

        assertTrue(report.fields().isEmpty());
        assertEquals(BigDecimal.ZERO, report.totalLitres());
    }

    @Test
    void aggregatesReadingsForSameField() {
        var service = mock(IrrigationService.class);
        var day = LocalDate.of(2024, 2, 1);

        when(service.between(day, day)).thenReturn(List.of(
                reading("North", "10", 5),
                reading("North", "20", 10)
        ));

        var report = new WaterReportService(service)
                .report(new ReportPeriod(day, day));

        assertEquals(1, report.fields().size());
        assertEquals(2, report.fields().get(0).events());
        assertEquals(new BigDecimal("30"), report.fields().get(0).litres());
        assertEquals(15, report.fields().get(0).minutes());
        assertEquals(new BigDecimal("2.00"),
                report.fields().get(0).litresPerMinute());
        assertEquals(new BigDecimal("30"), report.totalLitres());
    }

    @Test
    void calculatesGrandTotalAcrossMultipleFields() {
        var service = mock(IrrigationService.class);
        var day = LocalDate.of(2024, 3, 1);

        when(service.between(day, day)).thenReturn(List.of(
                reading("North", "25", 5),
                reading("South", "40", 10),
                reading("East", "15", 5)
        ));

        var report = new WaterReportService(service)
                .report(new ReportPeriod(day, day));

        assertEquals(3, report.fields().size());
        assertEquals(new BigDecimal("80"), report.totalLitres());
        assertEquals("South", report.fields().get(0).field());
    }

    @Test
    void preservesRequestedReportingPeriod() {
        var service = mock(IrrigationService.class);
        var from = LocalDate.of(2024, 4, 1);
        var to = LocalDate.of(2024, 4, 30);

        when(service.between(from, to)).thenReturn(List.of());

        var report = new WaterReportService(service)
                .report(new ReportPeriod(from, to));

        assertEquals(from, report.period().from());
        assertEquals(to, report.period().to());
        verify(service).between(from, to);
    }

    @Test
    void rejectsInvalidWaterReadingDuringReportGeneration() {
        var service = mock(IrrigationService.class);
        var day = LocalDate.of(2024, 5, 1);

        when(service.between(day, day)).thenReturn(
                List.of(reading("North", "0", 10))
        );

        assertThrows(IllegalArgumentException.class,
                () -> new WaterReportService(service)
                        .report(new ReportPeriod(day, day)));
    }

    private Irrigation reading(String field, String litres, int minutes) {
        var row = new Irrigation();
        row.setFieldName(field);
        row.setLitres(new BigDecimal(litres));
        row.setDurationMinutes(minutes);
        return row;
    }
}
