package com.smartagri.service;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BudgetAnalysisTest {
    @Test void reportsOverspendingAndGroupsCategories() {
        var result=BudgetAnalysis.analyze(new BigDecimal("100"),List.of(new BudgetAnalysis.Cost("Seed",new BigDecimal("80")),new BudgetAnalysis.Cost("seed",new BigDecimal("30"))));
        assertEquals(new BigDecimal("-10"),result.remaining()); assertEquals(new BigDecimal("110.00"),result.utilizationPercent()); assertEquals(1,result.categories().size());
    }
    @Test void emptyCostsLeaveBudgetIntact() { assertEquals(BigDecimal.TEN,BudgetAnalysis.analyze(BigDecimal.TEN,List.of()).remaining()); }
    @Test void zeroBudgetIsInvalid() { assertThrows(IllegalArgumentException.class,()->BudgetAnalysis.analyze(BigDecimal.ZERO,List.of())); }
}
