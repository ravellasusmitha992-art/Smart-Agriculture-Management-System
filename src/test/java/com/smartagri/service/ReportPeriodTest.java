package com.smartagri.service;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportPeriodTest {

    private final LocalDate start = LocalDate.of(2024, 1, 1);

    @Test
    void includesEndpoints() {
        var period = new ReportPeriod(start, start.plusDays(366));

        assertTrue(period.contains(start));
        assertTrue(period.contains(start.plusDays(366)));
        assertFalse(period.contains(start.minusDays(1)));
        assertFalse(period.contains(start.plusDays(367)));
        assertFalse(period.contains(null));
    }

    @Test
    void rejectsInvalidPeriods() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReportPeriod(start, start.minusDays(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new ReportPeriod(start, start.plusDays(367)));
        assertThrows(IllegalArgumentException.class,
                () -> new ReportPeriod(null, start));
        assertThrows(IllegalArgumentException.class,
                () -> new ReportPeriod(start, null));
    }

    @Test
    void acceptsSameDayPeriod() {
        var period = new ReportPeriod(start, start);

        assertEquals(start, period.from());
        assertEquals(start, period.to());
        assertTrue(period.contains(start));
    }

    @Test
    void acceptsMaximumAllowedPeriod() {
        var end = start.plusDays(366);
        var period = new ReportPeriod(start, end);

        assertEquals(366, java.time.temporal.ChronoUnit.DAYS.between(
                period.from(), period.to()));
        assertTrue(period.contains(end));
    }

    @Test
    void rejectsPeriodOneDayBeyondMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReportPeriod(start, start.plusDays(367)));
    }

    @Test
    void containsOnlyDatesWithinInclusiveRange() {
        var period = new ReportPeriod(start, start.plusDays(10));

        assertFalse(period.contains(start.minusDays(1)));
        assertTrue(period.contains(start.plusDays(5)));
        assertTrue(period.contains(start.plusDays(10)));
        assertFalse(period.contains(start.plusDays(11)));
    }
}
