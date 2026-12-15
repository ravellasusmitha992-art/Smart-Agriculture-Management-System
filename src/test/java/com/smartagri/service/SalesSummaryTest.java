package com.smartagri.service;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class SalesSummaryTest {
    @Test void groupsRevenueAndReportsLoss(){
        var report=SalesSummary.calculate(List.of(new SalesSummary.Entry("Rice",new BigDecimal("10.50")),new SalesSummary.Entry("Rice",new BigDecimal("4.50"))),List.of(new BigDecimal("20.00")));
        assertEquals(new BigDecimal("15.00"),report.revenueByCrop().get("Rice"));
        assertEquals(new BigDecimal("-5.00"),report.operatingSurplus());
    }
    @Test void handlesEmptyPeriod(){
        var report=SalesSummary.calculate(List.of(),List.of());
        assertEquals(BigDecimal.ZERO,report.operatingSurplus());assertTrue(report.revenueByCrop().isEmpty());
    }
}
