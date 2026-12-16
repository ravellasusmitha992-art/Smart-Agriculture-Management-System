package com.smartagri.service;

import java.util.*;
import java.time.*;
import java.math.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExpenseDriversTest {

    @Test
    void splitsPeriodAndHandlesNewCategory() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var r = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Fuel", p.from(), BigDecimal.TEN),
            new ExpenseDrivers.Entry("fuel", p.to(), BigDecimal.valueOf(15)),
            new ExpenseDrivers.Entry("Seed", p.to(), BigDecimal.ONE)
        ));

        assertEquals(LocalDate.of(2025, 1, 2), r.splitDate());
        assertEquals(new BigDecimal("50.00"), r.categories().get(0).changePercent());
        assertNull(r.categories().get(1).changePercent());
    }

    @Test
    void returnsEmptyCategoriesForNoEntries() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var result = ExpenseDrivers.calculate(p, List.of());

        assertEquals(LocalDate.of(2025, 1, 2), result.splitDate());
        assertTrue(result.categories().isEmpty());
    }

    @Test
    void ignoresEntriesOutsideReportingPeriod() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 3));

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Fuel", LocalDate.of(2025, 1, 1), BigDecimal.valueOf(100)),
            new ExpenseDrivers.Entry("Fuel", p.from(), BigDecimal.TEN),
            new ExpenseDrivers.Entry("Fuel", p.to(), BigDecimal.valueOf(20)),
            new ExpenseDrivers.Entry("Fuel", LocalDate.of(2025, 1, 4), BigDecimal.valueOf(200))
        ));

        assertEquals(1, result.categories().size());
        assertEquals(new BigDecimal("10"), result.categories().get(0).firstHalf());
        assertEquals(new BigDecimal("20"), result.categories().get(0).secondHalf());
    }

    @Test
    void handlesSingleDayReportingPeriod() {
        var date = LocalDate.of(2025, 2, 10);
        var p = new ReportPeriod(date, date);

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Seeds", date, BigDecimal.valueOf(25))
        ));

        assertEquals(date, result.splitDate());
        assertEquals(new BigDecimal("25"), result.categories().get(0).firstHalf());
        assertEquals(BigDecimal.ZERO, result.categories().get(0).secondHalf());
    }

    @Test
    void groupsTrimmedCategoriesWithoutCaseSensitivity() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry(" Fuel ", p.from(), BigDecimal.TEN),
            new ExpenseDrivers.Entry("fuel", p.to(), BigDecimal.valueOf(5)),
            new ExpenseDrivers.Entry("FUEL ", p.to(), BigDecimal.valueOf(3))
        ));

        assertEquals(1, result.categories().size());
        assertEquals("Fuel", result.categories().get(0).category());
        assertEquals(new BigDecimal("10"), result.categories().get(0).firstHalf());
        assertEquals(new BigDecimal("8"), result.categories().get(0).secondHalf());
    }

    @Test
    void calculatesNegativeChangeAndRoundsPercentage() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Fuel", p.from(), BigDecimal.valueOf(3)),
            new ExpenseDrivers.Entry("Fuel", p.to(), BigDecimal.valueOf(2))
        ));

        var row = result.categories().get(0);
        assertEquals(new BigDecimal("-1"), row.change());
        assertEquals(new BigDecimal("-33.33"), row.changePercent());
    }

    @Test
    void sortsByChangeDescendingThenCategoryName() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Zinc", p.to(), BigDecimal.valueOf(10)),
            new ExpenseDrivers.Entry("Alpha", p.to(), BigDecimal.valueOf(10)),
            new ExpenseDrivers.Entry("Beta", p.to(), BigDecimal.valueOf(20))
        ));

        assertEquals(List.of("Beta", "Alpha", "Zinc"),
            result.categories().stream().map(ExpenseDrivers.Row::category).toList());
    }

    @Test
    void returnsImmutableCategoryList() {
        var p = new ReportPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4));

        var result = ExpenseDrivers.calculate(p, List.of(
            new ExpenseDrivers.Entry("Fuel", p.from(), BigDecimal.TEN)
        ));

        assertThrows(UnsupportedOperationException.class,
            () -> result.categories().add(
                new ExpenseDrivers.Row("Seed", BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, null)
            ));
    }
}
