package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MonthlyCashTest {
 @Test void includesEmptyMonthsAndSubtractsCosts(){
  var p=new ReportPeriod(LocalDate.of(2025,1,1),LocalDate.of(2025,3,31));
  var r=MonthlyCash.calculate(p,List.of(new MonthlyCash.Entry(p.from(),BigDecimal.TEN,true),new MonthlyCash.Entry(p.to(),BigDecimal.ONE,false)));
  assertEquals(3,r.months().size());assertEquals(BigDecimal.ZERO,r.months().get(1).net());assertEquals(BigDecimal.valueOf(9),r.netTotal());
 }
}
