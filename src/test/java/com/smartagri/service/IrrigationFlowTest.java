package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IrrigationFlowTest {
 @Test void weightsFlowByDuration(){var r=IrrigationFlow.calculate(List.of(new IrrigationFlow.Entry("A",BigDecimal.valueOf(100),10),new IrrigationFlow.Entry("a",BigDecimal.valueOf(100),30),new IrrigationFlow.Entry("B",BigDecimal.ONE,0)));assertEquals(new BigDecimal("5.00"),r.fields().get(0).litresPerMinute());assertEquals(1,r.excludedEvents());assertEquals(40L,r.fields().get(0).minutes());}
}
