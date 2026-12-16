package com.smartagri.service;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BudgetAnalysisTest {

    @Test void reportsOverspendingAndGroupsCategories() {
        var result = BudgetAnalysis.analyze(new BigDecimal("100"), List.of(
            new BudgetAnalysis.Cost("Seed", new BigDecimal("80")),
            new BudgetAnalysis.Cost("seed", new BigDecimal("30"))
        ));
        assertEquals(new BigDecimal("-10"), result.remaining());
        assertEquals(new BigDecimal("110.00"), result.utilizationPercent());
        assertEquals(1, result.categories().size());
    }

    @Test void emptyCostsLeaveBudgetIntact() {
        assertEquals(BigDecimal.TEN,
            BudgetAnalysis.analyze(BigDecimal.TEN, List.of()).remaining());
    }

    @Test void zeroBudgetIsInvalid() {
        assertThrows(IllegalArgumentException.class,
            () -> BudgetAnalysis.analyze(BigDecimal.ZERO, List.of()));
    }

    @Test void rejectsNullAndNegativeBudgets() {
        assertThrows(IllegalArgumentException.class,
            () -> BudgetAnalysis.analyze(null, List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> BudgetAnalysis.analyze(new BigDecimal("-10"), List.of()));
    }

    @Test void rejectsBudgetWithMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class,
            () -> BudgetAnalysis.analyze(new BigDecimal("10.123"), List.of()));
    }

    @Test void rejectsBudgetAboveMaximumLimit() {
        assertThrows(IllegalArgumentException.class,
            () -> BudgetAnalysis.analyze(new BigDecimal("1000000000000.00"), List.of()));
    }

    @Test void rejectsInvalidCostCategoriesAndAmounts() {
        assertThrows(IllegalArgumentException.class,
            () -> new BudgetAnalysis.Cost(null, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
            () -> new BudgetAnalysis.Cost(" ", BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
            () -> new BudgetAnalysis.Cost("Seed", null));
        assertThrows(IllegalArgumentException.class,
            () -> new BudgetAnalysis.Cost("Seed", new BigDecimal("-1")));
    }

    @Test void trimsCategoryNamesAndGroupsIgnoringCase() {
        var result = BudgetAnalysis.analyze(new BigDecimal("100"), List.of(
            new BudgetAnalysis.Cost(" Fuel ", new BigDecimal("10")),
            new BudgetAnalysis.Cost("fuel", new BigDecimal("20"))
        ));
        assertEquals(1, result.categories().size());
        assertEquals("Fuel", result.categories().get(0).name());
        assertEquals(new BigDecimal("30"), result.categories().get(0).spent());
    }

    @Test void sortsCategoriesBySpentAmountDescending() {
        var result = BudgetAnalysis.analyze(new BigDecimal("200"), List.of(
            new BudgetAnalysis.Cost("Seeds", new BigDecimal("20")),
            new BudgetAnalysis.Cost("Fuel", new BigDecimal("60")),
            new BudgetAnalysis.Cost("Water", new BigDecimal("40"))
        ));
        assertEquals(List.of("Fuel", "Water", "Seeds"),
            result.categories().stream().map(BudgetAnalysis.Category::name).toList());
    }

    @Test void sortsEqualAmountsByCategoryName() {
        var result = BudgetAnalysis.analyze(new BigDecimal("100"), List.of(
            new BudgetAnalysis.Cost("Water", new BigDecimal("20")),
            new BudgetAnalysis.Cost("Fuel", new BigDecimal("20"))
        ));
        assertEquals(List.of("Fuel", "Water"),
            result.categories().stream().map(BudgetAnalysis.Category::name).toList());
    }

    @Test void roundsUtilizationPercentageToTwoDecimals() {
        var result = BudgetAnalysis.analyze(new BigDecimal("3"), List.of(
            new BudgetAnalysis.Cost("Seed", BigDecimal.ONE)
        ));
        assertEquals(new BigDecimal("33.33"), result.utilizationPercent());
    }
}
