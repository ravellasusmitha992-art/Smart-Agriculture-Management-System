package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HarvestLossTest {
 @Test void aggregatesLossesAndExcludesInvalidRecords(){var r=HarvestLoss.calculate(List.of(new HarvestLoss.Entry("A",BigDecimal.TEN,BigDecimal.ONE),new HarvestLoss.Entry("a",BigDecimal.valueOf(90),BigDecimal.valueOf(9)),new HarvestLoss.Entry("B",BigDecimal.ONE,BigDecimal.TEN)));assertEquals(1,r.invalidRecords());assertEquals(new BigDecimal("10.00"),r.fields().get(0).rejectionPercent());assertEquals(BigDecimal.TEN,r.rejectedKg());}
 @Test void zeroHarvestHasUndefinedRate(){assertNull(HarvestLoss.calculate(List.of(new HarvestLoss.Entry("A",BigDecimal.ZERO,BigDecimal.ZERO))).fields().get(0).rejectionPercent());}
}
