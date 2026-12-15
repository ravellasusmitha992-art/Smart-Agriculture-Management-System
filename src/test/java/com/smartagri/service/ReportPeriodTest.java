package com.smartagri.service;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReportPeriodTest {
    private final LocalDate start = LocalDate.of(2024, 1, 1);
    @Test void includesEndpoints() {
        var period = new ReportPeriod(start, start.plusDays(366));
        assertTrue(period.contains(start));
        assertTrue(period.contains(start.plusDays(366)));
        assertFalse(period.contains(start.minusDays(1)));
        assertFalse(period.contains(null));
    }
    @Test void rejectsInvalidPeriods() {
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(start, start.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(start, start.plusDays(367)));
        assertThrows(IllegalArgumentException.class, () -> new ReportPeriod(null, start));
    }
}
