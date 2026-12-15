package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SalePriceTrendTest {
 @Test void weightsPricesByQuantityRatherThanTransactionCount(){var d=LocalDate.of(2025,1,1);var r=SalePriceTrend.calculate(List.of(new SalePriceTrend.Entry("Rice",d,BigDecimal.ONE,BigDecimal.TEN),new SalePriceTrend.Entry("rice",d,BigDecimal.valueOf(3),BigDecimal.valueOf(30))));assertEquals(new BigDecimal("25.00"),r.rows().get(0).weightedPrice());assertEquals(BigDecimal.TEN,r.rows().get(0).minimum());}
 @Test void omitsZeroQuantity(){assertTrue(SalePriceTrend.calculate(List.of(new SalePriceTrend.Entry("Rice",LocalDate.now(),BigDecimal.ZERO,BigDecimal.TEN))).rows().isEmpty());}
}
