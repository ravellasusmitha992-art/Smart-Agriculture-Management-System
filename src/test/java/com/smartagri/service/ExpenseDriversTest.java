package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ExpenseDriversTest {
 @Test void splitsPeriodAndHandlesNewCategory(){var p=new ReportPeriod(LocalDate.of(2025,1,1),LocalDate.of(2025,1,4));var r=ExpenseDrivers.calculate(p,List.of(new ExpenseDrivers.Entry("Fuel",p.from(),BigDecimal.TEN),new ExpenseDrivers.Entry("fuel",p.to(),BigDecimal.valueOf(15)),new ExpenseDrivers.Entry("Seed",p.to(),BigDecimal.ONE)));assertEquals(LocalDate.of(2025,1,2),r.splitDate());assertEquals(new BigDecimal("50.00"),r.categories().get(0).changePercent());assertNull(r.categories().get(1).changePercent());}
}
